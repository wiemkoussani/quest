package com.africinvest.erp.config;

import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.service.mailing.BatchProcessor;
import com.africinvest.erp.service.mailing.OrderWriter;
import java.util.Random;
import javax.sql.DataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.launch.support.TaskExecutorJobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@RequiredArgsConstructor
public class BatchConfig {

  private static final String JOB_NAME = "emailSenderJob";
  private static final String STEP_NAME = "emailSenderStep";
  private static final int CHUNK_SIZE = 100;
  @Lazy
  private final ItemReader<MassMailInfo> itemReader;
  @Lazy
  private final ItemWriter<MassMailInfo> itemWriter;
  @Lazy
  private final ItemProcessor<MassMailInfo, MassMailInfo> itemProcessor;
  @Lazy
  private final JobRepository jobRepository;
  @Lazy
  private final DataSource dataSource;
  Random random = new Random();
  int randomWithNextInt = random.nextInt();

  @Bean
  public JobLauncher jobLauncher(JobRepository jobRepository) throws Exception {
    TaskExecutorJobLauncher jobLauncher = new TaskExecutorJobLauncher();
    jobLauncher.setJobRepository(jobRepository);
    jobLauncher.afterPropertiesSet();
    return jobLauncher;
  }

  @Bean(name = "emailSenderJob")
  public Job emailSenderJob(JobRepository jobRepository, Step emailSenderStep) {
    return new JobBuilder(JOB_NAME + randomWithNextInt, jobRepository)
        .start(emailSenderStep)
        .build();
  }

  @Bean
  public Step emailSenderStep(JobRepository jobRepository,
      PlatformTransactionManager transactionManager) {
    return new StepBuilder(STEP_NAME, jobRepository)
        .<MassMailInfo, MassMailInfo>chunk(CHUNK_SIZE, transactionManager)
        .reader(itemReader())
        .processor(itemProcessor())
        .writer(itemWriter())
        .build();
  }

  @Bean
  public ItemWriter<MassMailInfo> itemWriter() {
    return new OrderWriter();
  }

  @Bean
  public ItemProcessor<MassMailInfo, MassMailInfo> itemProcessor() {
    return new BatchProcessor();
  }

  @Bean
  public JdbcCursorItemReader<MassMailInfo> itemReader() {
    JdbcCursorItemReader<MassMailInfo> reader = new JdbcCursorItemReader<>();
    reader.setDataSource(dataSource);
    reader.setSql("SELECT * FROM MassMailInfo");
    reader.setRowMapper(new BeanPropertyRowMapper<>(MassMailInfo.class));
    return reader;
  }
}
