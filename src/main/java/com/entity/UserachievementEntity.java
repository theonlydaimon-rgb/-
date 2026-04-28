package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * 用户成就表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
@TableName("userachievement")
public class UserachievementEntity {

	/**
	 * 主键
	 */
	@TableId
	private Long id;
	/**
	 * 创建时间
	 */
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date addtime;
	/**
	 * 用户id
	 */
	private Long userid;
	/**
	 * 成就id
	 */
	private Long achievementid;
	/**
	 * 获得时间
	 */
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date obtaintime;

	/**
	 * 设置：主键
	 */
	public void setId(Long id) {
		this.id = id;
	}
	/**
	 * 获取：主键
	 */
	public Long getId() {
		return id;
	}
	/**
	 * 设置：创建时间
	 */
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	/**
	 * 获取：创建时间
	 */
	public Date getAddtime() {
		return addtime;
	}
	/**
	 * 设置：用户id
	 */
	public void setUserid(Long userid) {
		this.userid = userid;
	}
	/**
	 * 获取：用户id
	 */
	public Long getUserid() {
		return userid;
	}
	/**
	 * 设置：成就id
	 */
	public void setAchievementid(Long achievementid) {
		this.achievementid = achievementid;
	}
	/**
	 * 获取：成就id
	 */
	public Long getAchievementid() {
		return achievementid;
	}
	/**
	 * 设置：获得时间
	 */
	public void setObtaintime(Date obtaintime) {
		this.obtaintime = obtaintime;
	}
	/**
	 * 获取：获得时间
	 */
	public Date getObtaintime() {
		return obtaintime;
	}

}