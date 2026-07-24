package com.medical.record.entity;

import java.io.Serializable;

public class AiCoding implements Serializable {

    private static final long serialVersionUID = 1L;

    private String syxh;
    private String bah;
    private String outdate;
    private Integer codeType;
    private String typeName;
    private String codeName;
    private Integer flag;
    private Integer ord;
    private String code;
    private String name;

    public String getSyxh() { return syxh; }
    public void setSyxh(String syxh) { this.syxh = syxh; }
    public String getBah() { return bah; }
    public void setBah(String bah) { this.bah = bah; }
    public String getOutdate() { return outdate; }
    public void setOutdate(String outdate) { this.outdate = outdate; }
    public Integer getCodeType() { return codeType; }
    public void setCodeType(Integer codeType) { this.codeType = codeType; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    public String getCodeName() { return codeName; }
    public void setCodeName(String codeName) { this.codeName = codeName; }
    public Integer getFlag() { return flag; }
    public void setFlag(Integer flag) { this.flag = flag; }
    public Integer getOrd() { return ord; }
    public void setOrd(Integer ord) { this.ord = ord; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}