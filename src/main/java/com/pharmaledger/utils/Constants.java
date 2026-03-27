/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.pharmaledger.utils;

/**
 * Application constants
 */
public class Constants {

    // ==================== ROLE CODES ====================
    public static final String ROLE_ADMIN = "AD";
    public static final String ROLE_PHARMACIST = "PH";
    public static final String ROLE_AUDITOR = "AU";

    // ==================== ACTION NAMES ====================
    public static final String ACTION_LOGIN = "Login";
    public static final String ACTION_LOGOUT = "Logout";
    public static final String ACTION_LIST = "List";
    public static final String ACTION_CREATE = "Create";
    public static final String ACTION_UPDATE = "Update";
    public static final String ACTION_DELETE = "Delete";
    public static final String ACTION_SEARCH = "Search";
    public static final String ACTION_DETAIL = "Detail";
    public static final String ACTION_APPROVE = "Approve";
    public static final String ACTION_ASSIGN = "Assign";
    public static final String ACTION_CLOSE = "Close";

    // ==================== CONTROLLER MAPPINGS ====================
    public static final String CONTROLLER_LOGIN = "AuthController";
    public static final String CONTROLLER_DRUG = "DrugController";
    public static final String CONTROLLER_BATCH = "BatchController";
    public static final String CONTROLLER_SUPPLIER = "SupplierController";
    public static final String CONTROLLER_LOCATION = "LocationController";
    public static final String CONTROLLER_INVENTORY = "InventoryController";
    public static final String CONTROLLER_INBOUND = "InboundController";
    public static final String CONTROLLER_OUTBOUND = "OutboundController";
    public static final String CONTROLLER_LEDGER = "LedgerController";
    public static final String CONTROLLER_ALERT = "AlertController";
    public static final String CONTROLLER_CASE = "CaseController";
    public static final String CONTROLLER_FORECAST = "ForecastController";
    public static final String CONTROLLER_REPORT = "ReportController";
    public static final String CONTROLLER_USER = "UserController";
    public static final String CONTROLLER_NOTIFICATION_CHANNEL = "NotificationChannelController";
    public static final String CONTROLLER_ROLE = "RoleController";
    public static final String CONTROLLER_AUDIT_LOG = "AuditLogController";

    // ==================== PAGE PATHS (absolute from context root) ====================
    // Auth pages
    public static final String PAGE_LOGIN = "/auth/login.jsp";
    public static final String PAGE_USER_LIST = "/admin/userList.jsp";
    public static final String PAGE_ROLE_LIST = "/admin/roleList.jsp";
    public static final String PAGE_AUDIT_LOG = "/admin/auditLog.jsp";
    public static final String PAGE_CHANNEL_LIST = "/admin/channelList.jsp";
    public static final String PAGE_CHANNEL_FORM = "/admin/channelForm.jsp";

    // Drug pages
    public static final String PAGE_DRUG_LIST = "/catalog/drugList.jsp";
    public static final String PAGE_DRUG_FORM = "/catalog/drugForm.jsp";
    public static final String PAGE_DRUG_DETAIL = "/catalog/drugDetail.jsp";

    // Supplier pages
    public static final String PAGE_SUPPLIER_LIST = "/catalog/supplierList.jsp";
    public static final String PAGE_SUPPLIER_FORM = "/catalog/supplierForm.jsp";

    // Batch pages
    public static final String PAGE_BATCH_LIST = "/catalog/batchList.jsp";
    public static final String PAGE_BATCH_FORM = "/catalog/batchForm.jsp";

    // Location pages
    public static final String PAGE_LOCATION_LIST = "/catalog/locationList.jsp";
    public static final String PAGE_LOCATION_FORM = "/catalog/locationForm.jsp";

    // Inventory pages
    public static final String PAGE_INVENTORY_DASHBOARD = "/inventory/inventoryDashboard.jsp";
    public static final String PAGE_STOCK_SEARCH = "/inventory/stockSearch.jsp";
    public static final String PAGE_NEAR_EXPIRY_SEARCH = "/inventory/nearExpirySearch.jsp";
    public static final String PAGE_LOW_STOCK_SEARCH = "/inventory/lowStockSearch.jsp";
    public static final String PAGE_TRANSFER_FORM = "/inventory/transferForm.jsp";

    // Inbound/Outbound pages
    public static final String PAGE_INBOUND_LIST = "/order/inboundList.jsp";
    public static final String PAGE_INBOUND_FORM = "/order/inboundForm.jsp";
    public static final String PAGE_OUTBOUND_LIST = "/order/outboundList.jsp";
    public static final String PAGE_OUTBOUND_FORM = "/order/outboundForm.jsp";

    // Ledger pages
    public static final String PAGE_LEDGER_LIST = "/order/ledgerList.jsp";
    public static final String PAGE_LEDGER_DETAIL = "/order/ledgerDetail.jsp";

    // Alert pages
    public static final String PAGE_RULE_LIST = "/alert/ruleList.jsp";
    public static final String PAGE_RULE_FORM = "/alert/ruleForm.jsp";
    public static final String PAGE_ALERTS_LIST = "/alert/alertsList.jsp";
    public static final String PAGE_ALERT_DETAIL = "/alert/alertDetail.jsp";
    public static final String PAGE_ALERT_EXPLAIN = "/alert/alertExplain.jsp";

    // Case pages
    public static final String PAGE_CASE_LIST = "/alert/caseList.jsp";
    public static final String PAGE_CASE_DETAIL = "/alert/caseDetail.jsp";
    public static final String PAGE_CASE_ASSIGN = "/alert/caseAssign.jsp";
    public static final String PAGE_CASE_CLOSE = "/alert/caseClose.jsp";

    // Forecast pages
    public static final String PAGE_FORECAST_DASHBOARD = "/ai/forecastDashboard.jsp";
    public static final String PAGE_FORECAST_DETAIL = "/ai/forecastDetail.jsp";
    public static final String PAGE_REORDER_SUGGEST = "/ai/reorderSuggest.jsp";
    public static final String PAGE_REORDER_EXPLAIN = "/ai/reorderExplain.jsp";

    // Report pages
    public static final String PAGE_REPORT_STOCKOUT = "/report/reportStockout.jsp";
    public static final String PAGE_REPORT_EXPIRY_WASTE = "/report/reportExpiryWaste.jsp";
    public static final String PAGE_REPORT_FORECAST_QUALITY = "/report/reportForecastQuality.jsp";
    public static final String PAGE_REPORT_ALERT_QUALITY = "/report/reportAlertQuality.jsp";
    public static final String PAGE_REPORT_OPS_LATENCY = "/report/reportOpsLatency.jsp";

    // ==================== ORDER STATUS ====================
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_RECEIVED = "RECEIVED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    // ==================== ALERT STATUS ====================
    public static final String ALERT_OPEN = "OPEN";
    public static final String ALERT_ACKNOWLEDGED = "ACKNOWLEDGED";
    public static final String ALERT_RESOLVED = "RESOLVED";
    public static final String ALERT_CLOSED = "CLOSED";

    // ==================== TRANSACTION TYPES ====================
    public static final String TXN_INBOUND = "INBOUND";
    public static final String TXN_OUTBOUND = "OUTBOUND";
    public static final String TXN_ADJUSTMENT = "ADJUSTMENT";
    public static final String TXN_TRANSFER = "TRANSFER";
    public static final String TXN_EXPIRED = "EXPIRED";

    // ==================== SESSION ATTRIBUTES ====================
    public static final String SESSION_USER = "LOGIN_USER";
    public static final String SESSION_ROLE = "USER_ROLE";

    // ==================== REQUEST ATTRIBUTES ====================
    public static final String ATTR_ERROR = "ERROR_MESSAGE";
    public static final String ATTR_SUCCESS = "SUCCESS_MESSAGE";
    public static final String ATTR_LIST = "LIST_DATA";
    public static final String ATTR_ITEM = "ITEM_DATA";
}
