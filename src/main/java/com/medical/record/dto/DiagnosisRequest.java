package com.medical.record.dto;

import java.io.Serializable;

public class DiagnosisRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
}