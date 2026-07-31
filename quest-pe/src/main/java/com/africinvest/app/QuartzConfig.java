package com.africinvest.app;

import static com.africinvest.erp.config.QuartzConstants.repatIntervalWithMilliSeconds;

import com.africinvest.erp.service.impl.document.DocumentClearJob;
import com.africinvest.erp.service.impl.quartzMail.QuartzEmailResendJob;
import com.africinvest.erp.service.impl.questConfig.QuartzQuestConfigJob;
import com.africinvest.utils.constants.TimeConstants;
import javax.sql.DataSource;
import lombok.AllArgsConstructor;
import org.quartz.JobDetail;
import org.quartz.Trigger;
import org.quartz.spi.TriggerFiredBundle;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SimpleTriggerFactoryBean;
import org.springframework.scheduling.quartz.SpringBeanJobFactory;

@Configuration
@EnableAutoConfiguration
@AllArgsConstructor
public class QuartzConfig {

  private final ApplicationContext applicationContext;

  @Bean
  SpringBeanJobFactory createSpringBeanJobFactory() {

    return new SpringBeanJobFactory() {

      @Override
      protected Object createJobInstance(final TriggerFiredBundle bundle) throws Exception {

        final Object job = super.createJobInstance(bundle);

        applicationContext.getAutowireCapableBeanFactory().autowireBean(job);

        return job;
      }
    };
  }

  @Bean
  @DependsOnDatabaseInitialization
  public SchedulerFactoryBean createSchedulerFactory(
      SpringBeanJobFactory springBeanJobFactory, @Qualifier("mailTrigger") Trigger mailTrigger,
      @Qualifier("documentClearTrigger") Trigger documentClearTrigger, @Qualifier("questConfigTrigger") Trigger questConfigTrigger,
      DataSource quartzDataSource) {

    SchedulerFactoryBean schedulerFactory = new SchedulerFactoryBean();
    schedulerFactory.setConfigLocation(new ClassPathResource("quartz.properties"));
    schedulerFactory.setAutoStartup(true);
    schedulerFactory.setWaitForJobsToCompleteOnShutdown(true);
    schedulerFactory.setTriggers(mailTrigger, documentClearTrigger, questConfigTrigger);
    schedulerFactory.setJobFactory(springBeanJobFactory);
    schedulerFactory.setDataSource(quartzDataSource);
    return schedulerFactory;
  }

  /**
   * config for job trigger
   */
  @Bean("mailTrigger")
  public SimpleTriggerFactoryBean createMailTriggerFactoryBean(JobDetail mailJobDetail) {
    SimpleTriggerFactoryBean simpleTriggerFactory = new SimpleTriggerFactoryBean();
    simpleTriggerFactory.setJobDetail(mailJobDetail);
    simpleTriggerFactory.setStartDelay(0);
    simpleTriggerFactory.setRepeatInterval(repatIntervalWithMilliSeconds);
    return simpleTriggerFactory;
  }

  @Bean(name = "mailJobDetail")
  public JobDetailFactoryBean createMailJobDetailFactoryBean() {
    JobDetailFactoryBean jobDetailFactory = new JobDetailFactoryBean();
    jobDetailFactory.setJobClass(QuartzEmailResendJob.class);
    return jobDetailFactory;
  }

  @Bean("documentClearTrigger")
  public SimpleTriggerFactoryBean createDocumentClearTriggerFactoryBean(JobDetail documentClearJobDetail) {
    SimpleTriggerFactoryBean simpleTriggerFactory = new SimpleTriggerFactoryBean();
    simpleTriggerFactory.setJobDetail(documentClearJobDetail);
    simpleTriggerFactory.setStartDelay(0);
    simpleTriggerFactory.setRepeatInterval(TimeConstants.WEEK);
    return simpleTriggerFactory;
  }

  @Bean(name = "documentClearJobDetail")
  public JobDetailFactoryBean createDocumentClearJobDetailFactoryBean() {
    JobDetailFactoryBean jobDetailFactory = new JobDetailFactoryBean();
    jobDetailFactory.setJobClass(DocumentClearJob.class);
    return jobDetailFactory;
  }

  @Bean("questConfigTrigger")
  public SimpleTriggerFactoryBean createQuestConfigTriggerFactoryBean(JobDetail questConfigJobDetail) {
    SimpleTriggerFactoryBean simpleTriggerFactory = new SimpleTriggerFactoryBean();
    simpleTriggerFactory.setJobDetail(questConfigJobDetail);
    simpleTriggerFactory.setStartDelay(0);
    simpleTriggerFactory.setRepeatInterval(24 * 60 * 60 * 1000);
    return simpleTriggerFactory;
  }

  @Bean(name = "questConfigJobDetail")
  public JobDetailFactoryBean createQuestConfigJobDetailFactoryBean() {
    JobDetailFactoryBean jobDetailFactory = new JobDetailFactoryBean();
    jobDetailFactory.setJobClass(QuartzQuestConfigJob.class);
    return jobDetailFactory;
  }
}