package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * 用户经验表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
@TableName("userexp")
public class UserexpEntity {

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
	 * 经验值
	 */
	private Integer exp;
	/**
	 * 等级id
	 */
	private Long levelid;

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
	 * 设置：经验值
	 */
	public void setExp(Integer exp) {
		this.exp = exp;
	}
	/**
	 * 获取：经验值
	 */
	public Integer getExp() {
		return exp;
	}
	/**
	 * 设置：等级id
	 */
	public void setLevelid(Long levelid) {
		this.levelid = levelid;
	}
	/**
	 * 获取：等级id
	 */
	public Long getLevelid() {
		return levelid;
	}

}