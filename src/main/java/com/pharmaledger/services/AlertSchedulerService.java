package com.pharmaledger.services;

import com.pharmaledger.dao.AlertDAO;
import com.pharmaledger.dao.BlockchainAnchorDAO;
import com.pharmaledger.dao.InventoryDAO;
import com.pharmaledger.dao.LedgerDAO;
import com.pharmaledger.dao.NotificationChannelDAO;
import com.pharmaledger.dao.NotificationDAO;
import com.pharmaledger.dto.AlertEventDTO;
import com.pharmaledger.dto.AlertRuleDTO;
import com.pharmaledger.dto.InventoryBalanceDTO;
import com.pharmaledger.dto.NotificationChannelDTO;
import com.pharmaledger.utils.HashUtils;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Auto alert service: evaluates LOW_STOCK and NEAR_EXPIRY rules,
 * creates AlertEvents for drugs/batches that match.
 */
public class AlertSchedulerService {

    private static final Logger LOG = Logger.getLogger(AlertSchedulerService.class.getName());
    private final AlertDAO alertDAO = new AlertDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final LedgerDAO ledgerDAO = new LedgerDAO();
    private final BlockchainAnchorDAO blockchainAnchorDAO = new BlockchainAnchorDAO();
    private final NotificationChannelDAO channelDAO = new NotificationChannelDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final NotificationSendService notificationSendService = new NotificationSendService();

    public void run() {
        try {
            List<AlertRuleDTO> rules = alertDAO.findAllRules();
            for (AlertRuleDTO rule : rules) {
                if (!rule.isActive()) continue;
                switch (rule.getRuleType()) {
                    case "LOW_STOCK":
                        runLowStockRule(rule);
                        break;
                    case "NEAR_EXPIRY":
                        runNearExpiryRule(rule);
                        break;
                    case "ANOMALY_CONSUMPTION":
                        runAnomalyConsumptionRule(rule);
                        break;
                    default:
                        break;
                }
            }
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Alert scheduler error", e);
        }
    }

    private void runLowStockRule(AlertRuleDTO rule) throws SQLException, ClassNotFoundException {
        List<InventoryBalanceDTO> lowStock = inventoryDAO.findLowStock();
        int threshold = rule.getThreshold() != null ? rule.getThreshold() : 10;
        for (InventoryBalanceDTO ib : lowStock) {
            if (ib.getQuantity() >= threshold && threshold > 0) continue;
            if (alertDAO.hasRecentOpenEvent(rule.getRuleId(), ib.getDrugId(), ib.getBatchId())) continue;
            AlertEventDTO ev = new AlertEventDTO();
            ev.setRuleId(rule.getRuleId());
            ev.setDrugId(ib.getDrugId());
            ev.setBatchId(ib.getBatchId());
            ev.setAlertType("LOW_STOCK");
            ev.setSeverity(rule.getSeverity());
            ev.setTitle("Tồn thấp: " + ib.getDrugName() + " (lô " + ib.getBatchNumber() + ")");
            ev.setDescription("Số lượng hiện tại: " + ib.getQuantity() + " tại " + ib.getLocationName());
            int eventId = alertDAO.insertEvent(ev);
            if (eventId > 0) {
                String payload = "AlertEvent|" + eventId + "|" + rule.getRuleId() + "|" + ib.getDrugId() + "|" + ib.getBatchId() + "|LOW_STOCK|" + ev.getTitle();
                blockchainAnchorDAO.insert("AlertEvent", eventId, HashUtils.sha256(payload), null);
                sendAlertNotifications(eventId, ev.getTitle(), ev.getDescription());
            }
        }
    }

    private void runNearExpiryRule(AlertRuleDTO rule) throws SQLException, ClassNotFoundException {
        int days = rule.getThreshold() != null ? rule.getThreshold() : 30;
        List<InventoryBalanceDTO> nearExpiry = inventoryDAO.findNearExpiry(days);
        for (InventoryBalanceDTO ib : nearExpiry) {
            if (alertDAO.hasRecentOpenEvent(rule.getRuleId(), ib.getDrugId(), ib.getBatchId())) continue;
            AlertEventDTO ev = new AlertEventDTO();
            ev.setRuleId(rule.getRuleId());
            ev.setDrugId(ib.getDrugId());
            ev.setBatchId(ib.getBatchId());
            ev.setAlertType("NEAR_EXPIRY");
            ev.setSeverity(rule.getSeverity());
            int daysLeft = ib.getDaysToExpiry() != null ? ib.getDaysToExpiry() : 0;
            ev.setTitle("Cận hạn: " + ib.getDrugName() + " (lô " + ib.getBatchNumber() + ")");
            ev.setDescription("Còn " + daysLeft + " ngày hết hạn. Số lượng: " + ib.getQuantity() + " tại " + ib.getLocationName());
            int eventId = alertDAO.insertEvent(ev);
            if (eventId > 0) {
                String payload = "AlertEvent|" + eventId + "|" + rule.getRuleId() + "|" + ib.getDrugId() + "|" + ib.getBatchId() + "|NEAR_EXPIRY|" + ev.getTitle();
                blockchainAnchorDAO.insert("AlertEvent", eventId, HashUtils.sha256(payload), null);
                sendAlertNotifications(eventId, ev.getTitle(), ev.getDescription());
            }
        }
    }

    private void runAnomalyConsumptionRule(AlertRuleDTO rule) throws SQLException, ClassNotFoundException {
        int recentDays = 7;
        int baselineDays = 30;
        double zThreshold = rule.getThreshold() != null ? rule.getThreshold().doubleValue() : 2.0;

        List<Map<String, Object>> anomalies = ledgerDAO.findAnomalousConsumption(recentDays, baselineDays, zThreshold);
        for (Map<String, Object> row : anomalies) {
            Integer drugId = (Integer) row.get("drugId");
            if (drugId == null) continue;
            if (alertDAO.hasRecentOpenEvent(rule.getRuleId(), drugId, null)) continue;

            int recentQty = ((Number) row.get("recentQty")).intValue();
            double baselineAvg = ((Number) row.get("baselineAvg")).doubleValue();
            double baselineStd = ((Number) row.get("baselineStd")).doubleValue();
            double z = ((Number) row.get("zScore")).doubleValue();

            AlertEventDTO ev = new AlertEventDTO();
            ev.setRuleId(rule.getRuleId());
            ev.setDrugId(drugId);
            ev.setBatchId(null);
            ev.setAlertType("ANOMALY_CONSUMPTION");
            ev.setSeverity(rule.getSeverity());
            ev.setTitle("Bất thường tiêu thụ: drugId=" + drugId);
            ev.setDescription("Recent " + recentDays + "d: " + recentQty
                    + ", baseline avg/day: " + String.format("%.2f", baselineAvg)
                    + ", std: " + String.format("%.2f", baselineStd)
                    + ", z=" + String.format("%.2f", z));

            int eventId = alertDAO.insertEvent(ev);
            if (eventId > 0) {
                String payload = "AlertEvent|" + eventId + "|" + rule.getRuleId() + "|" + drugId + "|ANOMALY_CONSUMPTION|" + ev.getTitle();
                blockchainAnchorDAO.insert("AlertEvent", eventId, HashUtils.sha256(payload), null);
                sendAlertNotifications(eventId, ev.getTitle(), ev.getDescription());
            }
        }
    }

    private void sendAlertNotifications(int eventId, String title, String description) {
        try {
            List<NotificationChannelDTO> channels = channelDAO.findAllActive();
            String message = title + (description != null && !description.isEmpty() ? "\n" + description : "");
            String subject = "[PharmaLedger] " + title;
            Date now = new Date();
            for (NotificationChannelDTO ch : channels) {
                String status = "FAILED";
                String errorMsg = null;
                try {
                    if ("EMAIL".equalsIgnoreCase(ch.getChannelType())) {
                        if (notificationSendService.sendEmail(ch.getChannelAddress(), subject, message)) {
                            status = "SENT";
                        } else {
                            errorMsg = "Email config missing or send failed";
                        }
                    } else if ("TELEGRAM".equalsIgnoreCase(ch.getChannelType())) {
                        String telegramText = "<b>" + title + "</b>\n" + (description != null ? description : "");
                        if (notificationSendService.sendTelegram(ch.getChannelAddress(), telegramText)) {
                            status = "SENT";
                        } else {
                            errorMsg = "Telegram token missing or send failed";
                        }
                    }
                } catch (Exception e) {
                    errorMsg = e.getMessage();
                    LOG.log(Level.WARNING, "Notify channel " + ch.getChannelId(), e);
                }
                try {
                    notificationDAO.insert(eventId, ch.getChannelId(), message, status,
                            "SENT".equals(status) ? now : null, errorMsg);
                } catch (Exception e) {
                    LOG.log(Level.WARNING, "Could not log notification", e);
                }
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Send alert notifications failed for event " + eventId, e);
        }
    }
}
