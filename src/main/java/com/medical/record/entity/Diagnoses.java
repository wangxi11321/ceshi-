package com.medical.record.entity;

import java.io.Serializable;
import java.util.List;

public class Diagnoses implements Serializable {

    private static final long serialVersionUID = 1L;

    private MainCode main;
    private List<MainCode> others;
    private List<MainCode> pathologys;

    public MainCode getMain() { return main; }
    public void setMain(MainCode main) { this.main = main; }
    public List<MainCode> getOthers() { return others; }
    public void setOthers(List<MainCode> others) { this.others = others; }
    public List<MainCode> getPathologys() { return pathologys; }
    public void setPathologys(List<MainCode> pathologys) { this.pathologys = pathologys; }
}