package com.pharmaledger.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Inbound Line Data Transfer Object
 */
public class InboundLineDTO implements Serializable {

    private int lineId;
    private int orderId;
    private Integer batchId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;

    // Draft drug+batch (when batchId is null)
    private String draftDrugCode;
    private String draftDrugName;
    private String draftActiveIngredient;
    private String draftDosageForm;
    private String draftStrength;
    private String draftUnit;
    private Integer draftMinStock;
    private String draftDescription;
    private String draftBatchNumber;
    private Date draftManufactureDate;
    private Date draftExpiryDate;

    // Joined fields
    private String batchNumber;
    private String drugName;
    private String drugCode;

    public InboundLineDTO() {
    }

    // Getters and Setters
    public int getLineId() {
        return lineId;
    }

    public void setLineId(int lineId) {
        this.lineId = lineId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public Integer getBatchId() {
        return batchId;
    }

    public void setBatchId(Integer batchId) {
        this.batchId = batchId;
    }

    public String getDraftDrugCode() { return draftDrugCode; }
    public void setDraftDrugCode(String draftDrugCode) { this.draftDrugCode = draftDrugCode; }
    public String getDraftDrugName() { return draftDrugName; }
    public void setDraftDrugName(String draftDrugName) { this.draftDrugName = draftDrugName; }
    public String getDraftActiveIngredient() { return draftActiveIngredient; }
    public void setDraftActiveIngredient(String draftActiveIngredient) { this.draftActiveIngredient = draftActiveIngredient; }
    public String getDraftDosageForm() { return draftDosageForm; }
    public void setDraftDosageForm(String draftDosageForm) { this.draftDosageForm = draftDosageForm; }
    public String getDraftStrength() { return draftStrength; }
    public void setDraftStrength(String draftStrength) { this.draftStrength = draftStrength; }
    public String getDraftUnit() { return draftUnit; }
    public void setDraftUnit(String draftUnit) { this.draftUnit = draftUnit; }
    public Integer getDraftMinStock() { return draftMinStock; }
    public void setDraftMinStock(Integer draftMinStock) { this.draftMinStock = draftMinStock; }
    public String getDraftDescription() { return draftDescription; }
    public void setDraftDescription(String draftDescription) { this.draftDescription = draftDescription; }
    public String getDraftBatchNumber() { return draftBatchNumber; }
    public void setDraftBatchNumber(String draftBatchNumber) { this.draftBatchNumber = draftBatchNumber; }
    public Date getDraftManufactureDate() { return draftManufactureDate; }
    public void setDraftManufactureDate(Date draftManufactureDate) { this.draftManufactureDate = draftManufactureDate; }
    public Date getDraftExpiryDate() { return draftExpiryDate; }
    public void setDraftExpiryDate(Date draftExpiryDate) { this.draftExpiryDate = draftExpiryDate; }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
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
}
