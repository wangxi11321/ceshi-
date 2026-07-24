package com.medical.record.entity;

import java.io.Serializable;

public class BaId implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;

    private String blh;

    public String getSyxh() {
        return syxh;
    }

    public void setSyxh(String syxh) {
        this.syxh = syxh;
    }

    public String getBlh() {
        return blh;
    }

    public void setBlh(String blh) {
        this.blh = blh;
    }
}