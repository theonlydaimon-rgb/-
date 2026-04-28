package com.service.impl;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.DiscussyouxiwenzhangDao;
import com.dao.RemenbangdanDao;
import com.entity.DiscussyouxiwenzhangEntity;
import com.entity.RemenbangdanEntity;
import com.entity.YouxiwenzhangEntity;
import com.service.RemenbangdanService;
import com.service.YouxiwenzhangService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Service("remenbangdanService")
public class RemenbangdanServiceImpl extends ServiceImpl<RemenbangdanDao, RemenbangdanEntity> implements RemenbangdanService {

	@Autowired
	private YouxiwenzhangService youxiwenzhangService;
	@Autowired
	private DiscussyouxiwenzhangDao discussyouxiwenzhangDao;

	@Override
	public void updateHotRanking() {
		baseMapper.delete(new EntityWrapper<RemenbangdanEntity>().eq("leixing", "1"));
		List<YouxiwenzhangEntity> games = youxiwenzhangService.selectList(new EntityWrapper<YouxiwenzhangEntity>());
		List<RemenbangdanEntity> rankings = new ArrayList<RemenbangdanEntity>();
		for (YouxiwenzhangEntity game : games) {
			int commentCount = discussyouxiwenzhangDao
				.selectCount(new EntityWrapper<DiscussyouxiwenzhangEntity>().eq("refid", game.getId()));
			int recentClickNum = game.getRecentclicknum() == null ? 0 : game.getRecentclicknum();
			double score = game.getScore() == null ? 0D : game.getScore();
			// Score changed to 1-10; normalize to 1-5 equivalent to keep hot-score balance stable.
			double normalizedScore = score / 2D;
			double hotScore = normalizedScore * 50D + recentClickNum * 5D + commentCount * 8D;

			RemenbangdanEntity entity = new RemenbangdanEntity();
			entity.setYouxiid(game.getId());
			entity.setLeixing("1");
			entity.setBeizhu("综合热门榜");
			entity.setHotscore(Math.round(hotScore * 10D) / 10D);
			entity.setScore(score);
			entity.setCommentnum(commentCount);
			entity.setRecentclicknum(recentClickNum);
			rankings.add(entity);
		}
		rankings.sort(Comparator.comparing(RemenbangdanEntity::getHotscore, Comparator.nullsLast(Double::compareTo)).reversed());
		int limit = Math.min(rankings.size(), 10);
		for (int i = 0; i < limit; i++) {
			RemenbangdanEntity entity = rankings.get(i);
			entity.setId(new Date().getTime() + i);
			entity.setAddtime(new Date());
			entity.setPaiming(i + 1);
			baseMapper.insert(entity);
		}
	}
}
