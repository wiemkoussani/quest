package com.africinvest.migration.partitions.bloc86;

import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.position.Position;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.position.PositionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_408_0__insertMissingPositionForFundCashflows extends BaseJavaMigration {


  private final FundCashflowRepository fundCashflowRepository = SpringUtility.getBean(
      FundCashflowRepository.class);
  private final PositionRepository positionRepository = SpringUtility.getBean(
      PositionRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<FundCashflow> fundCashflows = fundCashflowRepository.findAll();
    fundCashflows.forEach(fundCashflow -> {
      boolean positionExists = positionRepository.existsById(fundCashflow.getId());
      if (!positionExists) {
        Position position = new Position();
        position.setFundCashflow(fundCashflow);
        position.setId(fundCashflow.getId());
        positionRepository.save(position);
      }
    });
  }
}
