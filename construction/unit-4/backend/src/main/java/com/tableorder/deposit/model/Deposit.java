package com.tableorder.deposit.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class Deposit {

    private String storeIdDate; // "store-001#2026-03-31"
    private Integer tableNumber;
    private Integer amount;
    private String status; // NOT_COLLECTED, COLLECTED, REFUNDED, FORFEITED
    private String sessionId;
    private String createdAt;
    private String updatedAt;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("storeIdDate")
    public String getStoreIdDate() { return storeIdDate; }
    public void setStoreIdDate(String storeIdDate) { this.storeIdDate = storeIdDate; }

    @DynamoDbSortKey
    public Integer getTableNumber() { return tableNumber; }
    public void setTableNumber(Integer tableNumber) { this.tableNumber = tableNumber; }

    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
