package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * 成就称号表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
@TableName("achievement")
public class AchievementEntity {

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
	 * 成就名称
	 */
	private String name;
	/**
	 * 成就描述
	 */
	private String description;
	/**
	 * 达成条件
	 */
	private String condition;
	/**
	 * 状态(1:启用,0:禁用)
	 */
	private String status;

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
	 * 设置：成就名称
	 */
	public void setName(String name) {
		this.name = name;
	}
	/**
	 * 获取：成就名称
	 */
	public String getName() {
		return name;
	}
	/**
	 * 设置：成就描述
	 */
	public void setDescription(String description) {
		this.description = description;
	}
	/**
	 * 获取：成就描述
	 */
	public String getDescription() {
		return description;
	}
	/**
	 * 设置：达成条件
	 */
	public void setCondition(String condition) {
		this.condition = condition;
	}
	/**
	 * 获取：达成条件
	 */
	public String getCondition() {
		return condition;
	}
	/**
	 * 设置：状态(1:启用,0:禁用)
	 */
	public void setStatus(String status) {
		this.status = status;
	}
	/**
	 * 获取：状态(1:启用,0:禁用)
	 */
	public String getStatus() {
		return status;
	}

}