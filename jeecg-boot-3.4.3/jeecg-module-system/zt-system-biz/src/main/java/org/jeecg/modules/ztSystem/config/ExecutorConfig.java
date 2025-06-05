package org.jeecg.modules.ztSystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * @author 13603
 */
@Configuration
public class ExecutorConfig {
    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService scheduledExecutorService() {
        return Executors.newScheduledThreadPool(
                Runtime.getRuntime().availableProcessors(),
                r -> {
                    Thread t = new Thread(r, "DebounceThrottle-" + r.hashCode());
                    t.setDaemon(true);
                    return t;
                }
        );
    }
}
