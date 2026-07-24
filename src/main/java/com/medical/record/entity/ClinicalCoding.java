package com.medical.record.entity;

import java.io.Serializable;

public class ClinicalCoding implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String blh;
    private String hzxm;
    private String zdlx;
    private String zddm;
    private String zdmc;
    private String ryrq;
    private String cyrq;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBlh() { return blh; }
    public void setBlh(String blh) { this.blh = blh; }
    public String getHzxm() { return hzxm; }
    public void setHzxm(String hzxm) { this.hzxm = hzxm; }
    public String getZdlx() { return zdlx; }
    public void setZdlx(String zdlx) { this.zdlx = zdlx; }
    public String getZddm() { return zddm; }
    public void setZddm(String zddm) { this.zddm = zddm; }
    public String getZdmc() { return zdmc; }
    public void setZdmc(String zdmc) { this.zdmc = zdmc; }
    public String getRyrq() { return ryrq; }
    public void setRyrq(String ryrq) { this.ryrq = ryrq; }
    public String getCyrq() { return cyrq; }
    public void setCyrq(String cyrq) { this.cyrq = cyrq; }
}