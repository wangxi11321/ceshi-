package com.medical.record.entity;

import java.io.Serializable;

public class UncategorizedSurgeries implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String blh;
    private String ssdm;
    private String ssmc;
    private String memo;
    private String djrq;
    private String mzmc;
    private String djmc;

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

    public String getSsdm() {
        return ssdm;
    }

    public void setSsdm(String ssdm) {
        this.ssdm = ssdm;
    }

    public String getSsmc() {
        return ssmc;
    }

    public void setSsmc(String ssmc) {
        this.ssmc = ssmc;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getDjrq() {
        return djrq;
    }

    public void setDjrq(String djrq) {
        this.djrq = djrq;
    }

    public String getMzmc() {
        return mzmc;
    }

    public void setMzmc(String mzmc) {
        this.mzmc = mzmc;
    }

    public String getDjmc() {
        return djmc;
    }

    public void setDjmc(String djmc) {
        this.djmc = djmc;
    }
}