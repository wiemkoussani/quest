package com.africinvest.migration.partitions.bloc47;


import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.migration.SpringUtility;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_263_0__SetInvestorEntityOfInvestorVehicleItsSelf extends BaseJavaMigration {

  private final InvestorVehicleRepository investorVehicleRepository = SpringUtility.getBean(
      InvestorVehicleRepository.class);


  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<InvestorVehicle> investorVehicles = (List<InvestorVehicle>) investorVehicleRepository.findAll();
    investorVehicles.forEach(investorVehicle -> investorVehicle.setInvestorEntity(investorVehicle.getSummary()));
    investorVehicleRepository.saveAll(investorVehicles);
  }
}