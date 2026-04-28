package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 游戏评分表
 *
 * @author
 * @email
 * @date 2026-04-20 12:00:00
 */
@TableName("youxipf")
public class YouxipfEntity {

	@TableId
	private Long id;

	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date addtime;

	private Long userid;

	private Long gameid;

	private Double score;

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

	public void setUserid(Long userid) {
		this.userid = userid;
	}

	public Long getUserid() {
		return userid;
	}

	public void setGameid(Long gameid) {
		this.gameid = gameid;
	}

	public Long getGameid() {
		return gameid;
	}

	public void setScore(Double score) {
		this.score = score;
	}

	public Double getScore() {
		return score;
	}

	public void setRefid(Long refid) {
		this.gameid = refid;
	}

	public Long getRefid() {
		return gameid;
	}
}
