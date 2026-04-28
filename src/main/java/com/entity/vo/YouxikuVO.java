package com.entity.vo;

import java.io.Serializable;

public class YouxikuVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String youximingcheng;
    private String youxileixing;
    private String pingtai;
    private String changshang;
    private String fengmian;
    private String jianjie;
    private String sourceSite;
    private String sourceUrl;

    public String getYouximingcheng() {
        return youximingcheng;
    }

    public void setYouximingcheng(String youximingcheng) {
        this.youximingcheng = youximingcheng;
    }

    public String getYouxileixing() {
        return youxileixing;
    }

    public void setYouxileixing(String youxileixing) {
        this.youxileixing = youxileixing;
    }

    public String getPingtai() {
        return pingtai;
    }

    public void setPingtai(String pingtai) {
        this.pingtai = pingtai;
    }

    public String getChangshang() {
        return changshang;
    }

    public void setChangshang(String changshang) {
        this.changshang = changshang;
    }

    public String getFengmian() {
        return fengmian;
    }

    public void setFengmian(String fengmian) {
        this.fengmian = fengmian;
    }

    public String getJianjie() {
        return jianjie;
    }

    public void setJianjie(String jianjie) {
        this.jianjie = jianjie;
    }

    public String getSourceSite() {
        return sourceSite;
    }

    public void setSourceSite(String sourceSite) {
        this.sourceSite = sourceSite;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }
}

