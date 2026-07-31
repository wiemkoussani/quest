package com.africinvest.migration.partitions.bloc7_1;

import com.africinvest.erp.domain.parameter.FundStatusParameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.parameter.FundStatusParameterRepository;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_69_0__migrateFundStatusParameter extends BaseJavaMigration {

  private final ParameterRepository parameterRepository = SpringUtility.getBean(
      ParameterRepository.class);
  private final FundStatusParameterRepository fundStatusParameterRepository = SpringUtility.getBean(
      FundStatusParameterRepository.class);

  private final FundRepository fundRepository = SpringUtility.getBean(
      FundRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    List<FundStatusParameter> fundStatusToBeSaved = new ArrayList<>();
    if (fundStatusParameterRepository.findAll().isEmpty()) {
      parameterRepository.findByType(ParameterTypeEnum.FUND_STATUS).stream()
          .forEach(status -> {
            FundStatusParameter statusParam = new FundStatusParameter();
            statusParam.setValue(status.getValue());
            statusParam.setSortRank(status.getSortRank());
            statusParam.setActive(status.isActive());
            statusParam.setDisplayedInDealSnapshot(
                status.getValue().toLowerCase().equals("investing") ? true : false);
            fundStatusToBeSaved.add(statusParam);
          });
      fundStatusParameterRepository.saveAll(fundStatusToBeSaved);
    }


  }
}
