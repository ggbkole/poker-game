package org.jeecg.modules.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.thirdparty.util.AutoPullTz;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
public class AutoPullTzJob implements Job {

    @Autowired
    private AutoPullTz autoPullTz;

    /**
     * 自动拉取图纸
     * @param jobExecutionContext
     * @throws JobExecutionException
     */
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        // 当前时间
        LocalDateTime currentTime = LocalDateTime.now();
        // 格式化输出
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        log.info("【{}】每隔1小时自动拉取图纸开始...",currentTime.format(formatter));
        autoPullTz.pullTz();
        // 当前时间
        LocalDateTime endTime = LocalDateTime.now();
        log.info("【{}】每隔1小时自动拉取图纸结束...", endTime.format(formatter));
    }
}
