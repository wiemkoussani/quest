package com.africinvest.erp.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.RequestContextListener;

@Configuration
@EnableAsync
public class AsyncConfig implements AsyncConfigurer {

  @Override
  @Bean(name = "fundPerformanceExecutor")
  public Executor getAsyncExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(5);
    executor.setMaxPoolSize(10);
    executor.setQueueCapacity(25);
    executor.setThreadNamePrefix("FundPerf-");
    executor.initialize();
    return executor;
  }
  @Bean("agentTaskExecutor")
  public Executor agentTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(10);
    executor.setMaxPoolSize(20);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("agent-worker-");
    executor.setTaskDecorator(runnable -> {
      RequestAttributes context = RequestContextHolder.currentRequestAttributes();
      SecurityContext copiedContext = SecurityContextHolder.createEmptyContext();
      copiedContext.setAuthentication(
              SecurityContextHolder.getContext().getAuthentication()
      );
      return () -> {
        try {
          RequestContextHolder.setRequestAttributes(context, true);
          SecurityContextHolder.setContext(copiedContext);
          runnable.run();
        } finally {
          RequestContextHolder.resetRequestAttributes();
          SecurityContextHolder.clearContext();
        }
      };
    });
    executor.initialize();
    return executor;
  }
  @Bean
  public RequestContextListener requestContextListener() {
    return new RequestContextListener();
  }
}