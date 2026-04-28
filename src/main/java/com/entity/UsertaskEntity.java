package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * 用户任务完成表
 * 
 * @author 
 * @email 
 * @date 2026-04-20 12:00:00
 */
@TableName("usertask")
public class UsertaskEntity {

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
	 * 任务id
	 */
	private Long taskid;
	/**
	 * 状态(0:未完成,1:已完成)
	 */
	private String status;
	/**
	 * 完成时间
	 */
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date completetime;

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
	 * 设置：任务id
	 */
	public void setTaskid(Long taskid) {
		this.taskid = taskid;
	}
	/**
	 * 获取：任务id
	 */
	public Long getTaskid() {
		return taskid;
	}
	/**
	 * 设置：状态(0:未完成,1:已完成)
	 */
	public void setStatus(String status) {
		this.status = status;
	}
	/**
	 * 获取：状态(0:未完成,1:已完成)
	 */
	public String getStatus() {
		return status;
	}
	/**
	 * 设置：完成时间
	 */
	public void setCompletetime(Date completetime) {
		this.completetime = completetime;
	}
	/**
	 * 获取：完成时间
	 */
	public Date getCompletetime() {
		return completetime;
	}

}