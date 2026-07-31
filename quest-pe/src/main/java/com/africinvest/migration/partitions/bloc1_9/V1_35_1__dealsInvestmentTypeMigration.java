package com.africinvest.migration.partitions.bloc1_9;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentTypeParameter;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.InvestmentTypeParameterRepository;
import com.africinvest.migration.SpringUtility;
import java.util.HashMap;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_35_1__dealsInvestmentTypeMigration extends BaseJavaMigration {

  private final InvestmentTypeParameterRepository investmentTypeParameterRepository = SpringUtility.getBean(
      InvestmentTypeParameterRepository.class);
  private final DealRepository dealRepository = SpringUtility.getBean(DealRepository.class);


  @Override
  public void migrate(Context context) throws Exception {
    HashMap<DealTypeEnum, InvestmentTypeParameter> investmentTypeParameterMap = new HashMap<>();

    if (investmentTypeParameterRepository.findAll().isEmpty()) {
      InvestmentTypeParameter investmentTypeParameter = new InvestmentTypeParameter();
      investmentTypeParameter.setType(ParameterTypeEnum.SUPER_INVESTMENT_TYPE);
      investmentTypeParameter.setValue("Initial Investement");
      investmentTypeParameter.setActive(true);
      investmentTypeParameter.setSortRank(1);
      investmentTypeParameter.setInvestmentType(DealTypeEnum.INITIALINV);
      investmentTypeParameter = investmentTypeParameterRepository.save(investmentTypeParameter);
      investmentTypeParameterMap.put(DealTypeEnum.INITIALINV, investmentTypeParameter);

      investmentTypeParameter = new InvestmentTypeParameter();
      investmentTypeParameter.setType(ParameterTypeEnum.SUPER_INVESTMENT_TYPE);
      investmentTypeParameter.setValue("Co-Investment");
      investmentTypeParameter.setActive(true);
      investmentTypeParameter.setSortRank(2);
      investmentTypeParameter.setInvestmentType(DealTypeEnum.COINV);
      investmentTypeParameter = investmentTypeParameterRepository.save(investmentTypeParameter);
      investmentTypeParameterMap.put(DealTypeEnum.COINV, investmentTypeParameter);

      investmentTypeParameter = new InvestmentTypeParameter();
      investmentTypeParameter.setType(ParameterTypeEnum.SUPER_INVESTMENT_TYPE);
      investmentTypeParameter.setValue("Follow-on Investment");
      investmentTypeParameter.setActive(true);
      investmentTypeParameter.setSortRank(3);
      investmentTypeParameter.setInvestmentType(DealTypeEnum.FOLLOWONINV);
      investmentTypeParameter = investmentTypeParameterRepository.save(investmentTypeParameter);
      investmentTypeParameterMap.put(DealTypeEnum.FOLLOWONINV, investmentTypeParameter);

      investmentTypeParameter = new InvestmentTypeParameter();
      investmentTypeParameter.setType(ParameterTypeEnum.SUPER_INVESTMENT_TYPE);
      investmentTypeParameter.setValue("Cross-Investment");
      investmentTypeParameter.setActive(true);
      investmentTypeParameter.setSortRank(4);
      investmentTypeParameter.setInvestmentType(DealTypeEnum.CROSSINV);
      investmentTypeParameter = investmentTypeParameterRepository.save(investmentTypeParameter);
      investmentTypeParameterMap.put(DealTypeEnum.CROSSINV, investmentTypeParameter);

      List<Deal> deals = dealRepository.findAll();
      deals.forEach(deal -> deal.setInvestmentTypeParameter(
          investmentTypeParameterMap.get(deal.getInvestmentType())));
      dealRepository.saveAll(deals);
    }

  }
}
