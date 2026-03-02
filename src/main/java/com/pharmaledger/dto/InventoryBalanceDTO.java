package com.pharmaledger.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Inventory Balance Data Transfer Object
 * Represents stock quantity by batch and location
 */
public class InventoryBalanceDTO implements Serializable {

    private int balanceId;
    private int batchId;
    private int locationId;
    private int quantity;
    private Date updatedAt;

    // Joined fields for display
    private String batchNumber;
    private String drugName;
    private String drugCode;
    private String locationName;
    private Date expiryDate;
    /** Số ngày còn lại đến hết hạn (chỉ có khi query near-expiry). */
    private Integer daysRemaining;
    /** Mức tồn tối thiểu (chỉ có khi query low-stock). */
    private Integer minStock;
    /** drugId (cho gợi ý nhập hàng). */
    private Integer drugId;
    /** Đơn vị (từ Drugs.unit). */
    private String unit;
    /** Số lượng gợi ý nhập (minStock - quantity, >= 0). */
    private Integer suggestedQty;
    /** Lý do gợi ý (vd: Tồn dưới mức tối thiểu). */
    private String reason;
    /** Độ ưu tiên: CRITICAL, HIGH, MEDIUM. */
    private String priority;
    /** Đơn giá trung bình (từ Batches) cho ước tính chi phí. */
    private BigDecimal unitPrice;
    /** Ước tính chi phí = suggestedQty * unitPrice. */
    private BigDecimal estimatedCost;

    public InventoryBalanceDTO() {
    }

    // Getters and Setters
    public int getBalanceId() {
        return balanceId;
    }

    public void setBalanceId(int balanceId) {
        this.balanceId = balanceId;
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public int getLocationId() {
        return locationId;
    }

    public void setLocationId(int locationId) {
        this.locationId = locationId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getDrugName() {
        return drugName;
    }

    public void setDrugName(String drugName) {
        this.drugName = drugName;
    }

    public String getDrugCode() {
        return drugCode;
    }

    public void setDrugCode(String drugCode) {
        this.drugCode = drugCode;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getDaysRemaining() {
        return daysRemaining;
    }

    public void setDaysRemaining(Integer daysRemaining) {
        this.daysRemaining = daysRemaining;
    }

    public Integer getMinStock() {
        return minStock;
    }

    public void setMinStock(Integer minStock) {
        this.minStock = minStock;
    }

    public Integer getDrugId() {
        return drugId;
    }

    public void setDrugId(Integer drugId) {
        this.drugId = drugId;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Integer getSuggestedQty() {
        return suggestedQty;
    }

    public void setSuggestedQty(Integer suggestedQty) {
        this.suggestedQty = suggestedQty;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }
}
