package com.config;

import com.service.RemenbangdanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HotRankingScheduler {

	private static final Logger log = LoggerFactory.getLogger(HotRankingScheduler.class);

	private final RemenbangdanService remenbangdanService;

	public HotRankingScheduler(RemenbangdanService remenbangdanService) {
		this.remenbangdanService = remenbangdanService;
	}

	@Scheduled(cron = "0 */5 * * * ?")
	public void refreshHotRanking() {
		try {
			remenbangdanService.updateHotRanking();
		} catch (Exception e) {
			log.warn("Scheduled hot ranking refresh failed", e);
		}
	}
}
