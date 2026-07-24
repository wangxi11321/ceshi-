package com.medical.record.entity;

import java.io.Serializable;

public class Procedures implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String blh;
    private String date;
    private String code;
    private String name;
    private String level;
    private String djdm;
    private String ord;
    private String typeord;
    private String memo;
    private String operType;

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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getDjdm() {
        return djdm;
    }

    public void setDjdm(String djdm) {
        this.djdm = djdm;
    }

    public String getOrd() {
        return ord;
    }

    public void setOrd(String ord) {
        this.ord = ord;
    }

    public String getTypeord() {
        return typeord;
    }

    public void setTypeord(String typeord) {
        this.typeord = typeord;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getOperType() {
        return operType;
    }

    public void setOperType(String operType) {
        this.operType = operType;
    }
}