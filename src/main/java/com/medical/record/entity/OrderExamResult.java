package com.medical.record.entity;

import java.io.Serializable;

public class OrderExamResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String repno;
    private String replbmc;
    private String reprq;
    private String xmdm;
    private String xmmc;
    private String xmjg;
    private String xmdw;
    private String jgckz;
    private String gdbz;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getRepno() { return repno; }
    public void setRepno(String repno) { this.repno = repno; }
    public String getReplbmc() { return replbmc; }
    public void setReplbmc(String replbmc) { this.replbmc = replbmc; }
    public String getReprq() { return reprq; }
    public void setReprq(String reprq) { this.reprq = reprq; }
    public String getXmdm() { return xmdm; }
    public void setXmdm(String xmdm) { this.xmdm = xmdm; }
    public String getXmmc() { return xmmc; }
    public void setXmmc(String xmmc) { this.xmmc = xmmc; }
    public String getXmjg() { return xmjg; }
    public void setXmjg(String xmjg) { this.xmjg = xmjg; }
    public String getXmdw() { return xmdw; }
    public void setXmdw(String xmdw) { this.xmdw = xmdw; }
    public String getJgckz() { return jgckz; }
    public void setJgckz(String jgckz) { this.jgckz = jgckz; }
    public String getGdbz() { return gdbz; }
    public void setGdbz(String gdbz) { this.gdbz = gdbz; }
}