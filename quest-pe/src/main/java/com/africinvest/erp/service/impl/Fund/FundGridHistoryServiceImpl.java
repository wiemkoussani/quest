package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.service.Fund.IFundGridHistoryCalculationService;
import com.africinvest.erp.service.Fund.IFundGridHistoryService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FundGridHistoryServiceImpl implements IFundGridHistoryService {


  public static final int HISTORY_UPDATE_INTERVAL = 5;
  private final IFundGridHistoryCalculationService fundGridHistoryCalculationService;
  private final boolean generateTableNamingFiles = Boolean.parseBoolean(
      System.getProperty("database.generateTableNamingFiles.enabled", String.valueOf(false)));
  private boolean UPDATE_FUNDS = true;

  @PostConstruct
  void startFundGridHistoryUpdateTask() {
    if (generateTableNamingFiles) {
      return;
    }
    if (UPDATE_FUNDS) {
      ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
//    @Scheduled
      executor.scheduleAtFixedRate(new FundGridHistoryUpdateTask(this), 0, HISTORY_UPDATE_INTERVAL, TimeUnit.MINUTES);
    }
  }

  @Override
  public void generateAndSaveAllFundGridHistories() {
    fundGridHistoryCalculationService.generateAndSaveAllFundGridHistories();
  }
}
