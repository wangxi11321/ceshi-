package com.medical.record.entity;

import java.io.Serializable;

public class EmrRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String hzxm;
    private String ksmc;
    private String wjjgmc;
    private String wbnr;
    private String mbkmc;

    public String getSyxh() {
        return syxh;
    }

    public void setSyxh(String syxh) {
        this.syxh = syxh;
    }

    public String getHzxm() {
        return hzxm;
    }

    public void setHzxm(String hzxm) {
        this.hzxm = hzxm;
    }

    public String getKsmc() {
        return ksmc;
    }

    public void setKsmc(String ksmc) {
        this.ksmc = ksmc;
    }

    public String getWjjgmc() {
        return wjjgmc;
    }

    public void setWjjgmc(String wjjgmc) {
        this.wjjgmc = wjjgmc;
    }

    public String getWbnr() {
        return wbnr;
    }

    public void setWbnr(String wbnr) {
        this.wbnr = wbnr;
    }

    public String getMbkmc() {
        return mbkmc;
    }

    public void setMbkmc(String mbkmc) {
        this.mbkmc = mbkmc;
    }
}