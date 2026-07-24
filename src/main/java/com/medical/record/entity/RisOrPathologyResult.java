package com.medical.record.entity;

import java.io.Serializable;

public class RisOrPathologyResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String itemName;
    private String itemResult;

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getItemResult() { return itemResult; }
    public void setItemResult(String itemResult) { this.itemResult = itemResult; }
}