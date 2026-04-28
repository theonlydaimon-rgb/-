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
 * 用户
 * 数据库通用操作实体类（普通增删改查）
 */
@TableName("yonghu")
public class YonghuEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	public YonghuEntity() {
	}

	public YonghuEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}

	@TableId
	private Long id;

	private String yonghuming;

	private String mima;

	private String nicheng;

	private String xingming;

	private String xingbie;

	private String touxiang;

	private String youxiang;

	private String shouji;

	private String sfsh;

	private String shhf;

	private Long currentachievementid;

	private String currentachievementname;

	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat
	private Date addtime;

	public Date getAddtime() {
		return addtime;
	}

	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setYonghuming(String yonghuming) {
		this.yonghuming = yonghuming;
	}

	public String getYonghuming() {
		return yonghuming;
	}

	public void setMima(String mima) {
		this.mima = mima;
	}

	public String getMima() {
		return mima;
	}

	public void setNicheng(String nicheng) {
		this.nicheng = nicheng;
	}

	public String getNicheng() {
		return nicheng;
	}

	public void setXingming(String xingming) {
		this.xingming = xingming;
	}

	public String getXingming() {
		return xingming;
	}

	public void setXingbie(String xingbie) {
		this.xingbie = xingbie;
	}

	public String getXingbie() {
		return xingbie;
	}

	public void setTouxiang(String touxiang) {
		this.touxiang = touxiang;
	}

	public String getTouxiang() {
		return touxiang;
	}

	public void setYouxiang(String youxiang) {
		this.youxiang = youxiang;
	}

	public String getYouxiang() {
		return youxiang;
	}

	public void setShouji(String shouji) {
		this.shouji = shouji;
	}

	public String getShouji() {
		return shouji;
	}

	public void setSfsh(String sfsh) {
		this.sfsh = sfsh;
	}

	public String getSfsh() {
		return sfsh;
	}

	public void setShhf(String shhf) {
		this.shhf = shhf;
	}

	public String getShhf() {
		return shhf;
	}

	public void setCurrentachievementid(Long currentachievementid) {
		this.currentachievementid = currentachievementid;
	}

	public Long getCurrentachievementid() {
		return currentachievementid;
	}

	public void setCurrentachievementname(String currentachievementname) {
		this.currentachievementname = currentachievementname;
	}

	public String getCurrentachievementname() {
		return currentachievementname;
	}
}
