package com.africinvest.erp.service.impl.questConfig;

import com.africinvest.erp.service.questConfig.IQuestConfigService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;

public class QuartzQuestConfigJob implements Job {

  @Autowired
  private IQuestConfigService questConfigService;

  @Override
  public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
    questConfigService.updateJsonVisibilityData();
    questConfigService.updateJsonModesData();
  }
}