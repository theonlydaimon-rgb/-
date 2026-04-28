package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.lang.reflect.InvocationTargetException;
import java.util.Date;

/**
 * 游戏库（按类型归档的具体游戏）
 */
@TableName("youxiku")
public class YouxikuEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    public YouxikuEntity() {
    }

    public YouxikuEntity(T t) {
        try {
            BeanUtils.copyProperties(this, t);
        } catch (IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    @TableId
    private Long id;
    private String youximingcheng;
    private String youxileixing;
    private String pingtai;
    private String changshang;
    private String fengmian;
    private String jianjie;
    private String sourceSite;
    private String sourceUrl;
    private String sfsh;
    private String shhf;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addtime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getSfsh() {
        return sfsh;
    }

    public void setSfsh(String sfsh) {
        this.sfsh = sfsh;
    }

    public String getShhf() {
        return shhf;
    }

    public void setShhf(String shhf) {
        this.shhf = shhf;
    }

    public Date getAddtime() {
        return addtime;
    }

    public void setAddtime(Date addtime) {
        this.addtime = addtime;
    }
}

