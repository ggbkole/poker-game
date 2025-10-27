package org.jeecg.modules.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.layerManage.service.IZtUserLayerService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author 13603
 */
@Slf4j
public class ResetResidueNumJob implements Job {

    @Autowired
    private IZtUserLayerService ztUserLayerService;

    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info("每天重置剩余图层请求数量的任务开始执行...");
        //ztUserLayerService.resetResidueNum();
    }
}
