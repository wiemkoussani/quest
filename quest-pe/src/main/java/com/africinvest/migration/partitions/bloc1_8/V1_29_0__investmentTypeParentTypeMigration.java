package com.africinvest.migration.partitions.bloc1_8;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_29_0__investmentTypeParentTypeMigration extends BaseJavaMigration {


  @Override
  //
  public void migrate(Context context) throws Exception {
//        List<InvestmentTypeParameter> investmentTypeParameters=investmentTypeParameterRepository.findAll();
//        for (InvestmentTypeParameter investmentTypeParameter:investmentTypeParameters){
//            if (investmentTypeParameter.getParentType().getValue().equals("Initial Investement")){
//                investmentTypeParameter.setInvestmentType(DealTypeEnum.INITIALINV);
//            } else if (investmentTypeParameter.getParentType().getValue().equals("Follow-on Investment")) {
//                investmentTypeParameter.setInvestmentType(DealTypeEnum.FOLLOWONINV);
//            }else if (investmentTypeParameter.getParentType().getValue().equals("Co-Investment")){
//                 investmentTypeParameter.setInvestmentType(DealTypeEnum.COINV);
//            }
//            else
//                investmentTypeParameter.setInvestmentType(DealTypeEnum.CROSSINV);
//            investmentTypeParameterRepository.save(investmentTypeParameter);
//        }
//

  }
}
