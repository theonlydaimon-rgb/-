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
 * 游戏文章评论
 * 数据库通用操作实体类（普通增删改查）
 */
@TableName("discussyouxiwenzhang")
public class DiscussyouxiwenzhangEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;

	public DiscussyouxiwenzhangEntity() {
	}

	public DiscussyouxiwenzhangEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			e.printStackTrace();
		}
	}

	@TableId
	private Long id;

	private Long refid;

	private Long userid;

	private String nickname;

	private Long parentid;

	private Long replyuserid;

	private String replynickname;

	private String content;

	private Double score;

	private String reply;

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

	public void setRefid(Long refid) {
		this.refid = refid;
	}

	public Long getRefid() {
		return refid;
	}

	public void setUserid(Long userid) {
		this.userid = userid;
	}

	public Long getUserid() {
		return userid;
	}

	public void setNickname(String nickname) {
		this.nickname = nickname;
	}

	public String getNickname() {
		return nickname;
	}

	public void setParentid(Long parentid) {
		this.parentid = parentid;
	}

	public Long getParentid() {
		return parentid;
	}

	public void setReplyuserid(Long replyuserid) {
		this.replyuserid = replyuserid;
	}

	public Long getReplyuserid() {
		return replyuserid;
	}

	public void setReplynickname(String replynickname) {
		this.replynickname = replynickname;
	}

	public String getReplynickname() {
		return replynickname;
	}

	public void setContent(String content) {
		this.content = content;
	}

	public String getContent() {
		return content;
	}

	public void setScore(Double score) {
		this.score = score;
	}

	public Double getScore() {
		return score;
	}

	public void setReply(String reply) {
		this.reply = reply;
	}

	public String getReply() {
		return reply;
	}
}
