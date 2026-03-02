package com.pharmaledger.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * Inbound Order Data Transfer Object
 */
public class InboundOrderDTO implements Serializable {

    private int orderId;
    private String orderCode;
    private Integer supplierId;
    private Date orderDate;
    private Date receivedDate;
    private String status;
    private BigDecimal totalAmount;
    private String notes;
    private int createdBy;
    private Integer approvedBy;
    private Date createdAt;
    private Date updatedAt;

    // Draft supplier (when supplierId is null)
    private String draftSupplierCode;
    private String draftSupplierName;
    private String draftContactPerson;
    private String draftPhone;
    private String draftEmail;
    private String draftAddress;
    private String draftTaxCode;
    private BigDecimal draftContractPrice;

    // Joined fields
    private String supplierName;
    private String createdByName;
    private String approvedByName;

    // Order lines
    private List<InboundLineDTO> lines;

    public InboundOrderDTO() {
    }

    // Getters and Setters
    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public Integer getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Integer supplierId) {
        this.supplierId = supplierId;
    }

    public String getDraftSupplierCode() { return draftSupplierCode; }
    public void setDraftSupplierCode(String draftSupplierCode) { this.draftSupplierCode = draftSupplierCode; }
    public String getDraftSupplierName() { return draftSupplierName; }
    public void setDraftSupplierName(String draftSupplierName) { this.draftSupplierName = draftSupplierName; }
    public String getDraftContactPerson() { return draftContactPerson; }
    public void setDraftContactPerson(String draftContactPerson) { this.draftContactPerson = draftContactPerson; }
    public String getDraftPhone() { return draftPhone; }
    public void setDraftPhone(String draftPhone) { this.draftPhone = draftPhone; }
    public String getDraftEmail() { return draftEmail; }
    public void setDraftEmail(String draftEmail) { this.draftEmail = draftEmail; }
    public String getDraftAddress() { return draftAddress; }
    public void setDraftAddress(String draftAddress) { this.draftAddress = draftAddress; }
    public String getDraftTaxCode() { return draftTaxCode; }
    public void setDraftTaxCode(String draftTaxCode) { this.draftTaxCode = draftTaxCode; }
    public BigDecimal getDraftContractPrice() { return draftContractPrice; }
    public void setDraftContractPrice(BigDecimal draftContractPrice) { this.draftContractPrice = draftContractPrice; }

    public Date getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public Date getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(Date receivedDate) {
        this.receivedDate = receivedDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public Integer getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(Integer approvedBy) {
        this.approvedBy = approvedBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public void setCreatedByName(String createdByName) {
        this.createdByName = createdByName;
    }

    public String getApprovedByName() {
        return approvedByName;
    }

    public void setApprovedByName(String approvedByName) {
        this.approvedByName = approvedByName;
    }

    public List<InboundLineDTO> getLines() {
        return lines;
    }

    public void setLines(List<InboundLineDTO> lines) {
        this.lines = lines;
    }
}
