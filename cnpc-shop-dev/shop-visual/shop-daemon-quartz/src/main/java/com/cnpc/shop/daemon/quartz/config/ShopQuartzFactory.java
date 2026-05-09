package com.cnpc.shop.daemon.quartz.config;

import com.cnpc.shop.daemon.quartz.entity.SysJob;
import com.cnpc.shop.daemon.quartz.constants.ShopQuartzEnum;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author 郑健楠
 *
 * <p>
 * 动态任务工厂
 */
@Slf4j
@DisallowConcurrentExecution
public class ShopQuartzFactory implements Job {

	@Autowired
	private ShopQuartzInvokeFactory shopQuartzInvokeFactory;

	@Override
	@SneakyThrows
	public void execute(JobExecutionContext jobExecutionContext) {
		SysJob sysJob = (SysJob) jobExecutionContext.getMergedJobDataMap()
				.get(ShopQuartzEnum.SCHEDULE_JOB_KEY.getType());
		shopQuartzInvokeFactory.init(sysJob, jobExecutionContext.getTrigger());
	}

}
