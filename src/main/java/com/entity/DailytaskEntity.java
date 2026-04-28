package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * 每日任务表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
@TableName("dailytask")
public class DailytaskEntity {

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
	 * 任务名称
	 */
	private String taskname;
	/**
	 * 经验值
	 */
	private Integer exp;
	/**
	 * 任务描述
	 */
	private String description;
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
	 * 设置：任务名称
	 */
	public void setTaskname(String taskname) {
		this.taskname = taskname;
	}
	/**
	 * 获取：任务名称
	 */
	public String getTaskname() {
		return taskname;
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
	 * 设置：任务描述
	 */
	public void setDescription(String description) {
		this.description = description;
	}
	/**
	 * 获取：任务描述
	 */
	public String getDescription() {
		return description;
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