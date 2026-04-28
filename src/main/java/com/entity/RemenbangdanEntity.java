package com.entity;

import com.baomidou.mybatisplus.annotations.TableField;
import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 鐑棬姒滃崟
 */
@TableName("remenbangdan")
public class RemenbangdanEntity {

	@TableId
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date addtime;

	@JsonSerialize(using = ToStringSerializer.class)
	private Long youxiid;

	@TableField(exist = false)
	private Long gameid;

	private Integer paiming;

	private String leixing;

	private String beizhu;

	private Double hotscore;

	@TableField(exist = false)
	private String youximingcheng;

	@TableField(exist = false)
	private String youxifengmian;

	@TableField(exist = false)
	private Double score;

	@TableField(exist = false)
	private Integer thumbsupnum;

	@TableField(exist = false)
	private Integer commentnum;

	@TableField(exist = false)
	private Integer recentclicknum;

	@TableField(exist = false)
	private String youxileixing;

	@TableField(exist = false)
	private String pingtai;

	@TableField(exist = false)
	private String changshang;

	@TableField(exist = false)
	private String jianjie;

	public void setId(Long id) {
		this.id = id;
	}

	public Long getId() {
		return id;
	}

	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}

	public Date getAddtime() {
		return addtime;
	}

	public void setYouxiid(Long youxiid) {
		this.youxiid = youxiid;
	}

	public Long getYouxiid() {
		return youxiid;
	}

	public void setGameid(Long gameid) {
		this.gameid = gameid;
	}

	public Long getGameid() {
		return gameid;
	}

	public void setPaiming(Integer paiming) {
		this.paiming = paiming;
	}

	public Integer getPaiming() {
		return paiming;
	}

	public void setLeixing(String leixing) {
		this.leixing = leixing;
	}

	public String getLeixing() {
		return leixing;
	}

	public void setBeizhu(String beizhu) {
		this.beizhu = beizhu;
	}

	public String getBeizhu() {
		return beizhu;
	}

	public void setHotscore(Double hotscore) {
		this.hotscore = hotscore;
	}

	public Double getHotscore() {
		return hotscore;
	}

	public void setYouximingcheng(String youximingcheng) {
		this.youximingcheng = youximingcheng;
	}

	public String getYouximingcheng() {
		return youximingcheng;
	}

	public void setYouxifengmian(String youxifengmian) {
		this.youxifengmian = youxifengmian;
	}

	public String getYouxifengmian() {
		return youxifengmian;
	}

	public void setScore(Double score) {
		this.score = score;
	}

	public Double getScore() {
		return score;
	}

	public void setThumbsupnum(Integer thumbsupnum) {
		this.thumbsupnum = thumbsupnum;
	}

	public Integer getThumbsupnum() {
		return thumbsupnum;
	}

	public void setCommentnum(Integer commentnum) {
		this.commentnum = commentnum;
	}

	public Integer getCommentnum() {
		return commentnum;
	}

	public void setRecentclicknum(Integer recentclicknum) {
		this.recentclicknum = recentclicknum;
	}

	public Integer getRecentclicknum() {
		return recentclicknum;
	}

	public void setYouxileixing(String youxileixing) {
		this.youxileixing = youxileixing;
	}

	public String getYouxileixing() {
		return youxileixing;
	}

	public void setPingtai(String pingtai) {
		this.pingtai = pingtai;
	}

	public String getPingtai() {
		return pingtai;
	}

	public void setChangshang(String changshang) {
		this.changshang = changshang;
	}

	public String getChangshang() {
		return changshang;
	}

	public void setJianjie(String jianjie) {
		this.jianjie = jianjie;
	}

	public String getJianjie() {
		return jianjie;
	}
}
