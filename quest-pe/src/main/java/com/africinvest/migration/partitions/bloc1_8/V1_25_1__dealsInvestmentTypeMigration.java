package com.africinvest.migration.partitions.bloc1_8;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_25_1__dealsInvestmentTypeMigration extends BaseJavaMigration {

  @Override
  //
  public void migrate(Context context) throws Exception {
//        List<Parameter> parentTypes= parameterRepository.findByTypeAndActiveTrue(ParameterTypeEnum.INVESTMENT_TYPE);
//        List<InvestmentTypeParameter> investmentTypeParameters=new ArrayList<>();
//        List<Integer> indexs=new ArrayList<>();
//        for (Parameter parentType:parentTypes){
//            InvestmentTypeParameter investmentTypeParameter=new InvestmentTypeParameter();
//            investmentTypeParameter.setParentType(parentType);
//            investmentTypeParameter.setType(ParameterTypeEnum.SUPER_INVESTMENT_TYPE);
//            investmentTypeParameter.setValue(parentType.getValue());
//            investmentTypeParameter.setActive(true);
//            investmentTypeParameter.setSortRank(parentType.getSortRank());
//            investmentTypeParameter= investmentTypeParameterRepository.save(investmentTypeParameter);
//            investmentTypeParameters.add(investmentTypeParameter);
////            if (parentType.getValue().equals("Initial Investement"))
////               .add(0,investmentTypeParameter);
////            else if (parentType.getValue().equals("Co-Investment")) {
////                investmentTypeParameters.add(1,investmentTypeParameter);
////            }
////            else if (parentType.getValue().equals("Follow-on Investment")){
////                investmentTypeParameters.add(2,investmentTypeParameter);
////
////            }
////            else
////                investmentTypeParameters.add(3,investmentTypeParameter);
//
//        }
//        List<Deal> deals=dealRepository.findAll();
//
//        for (Deal deal:deals){
//            if (deal.getInvestmentType().equals(DealTypeEnum.INITIALINV)){
//                deal.setInvestmentTypeParameter( investmentTypeParameters.stream().filter(investmentTypeParameter -> investmentTypeParameter.getParentType().getValue().equals("Initial Investement")).findFirst().orElse(null));
//            } else if (deal.getInvestmentType().equals(DealTypeEnum.COINV)) {
//                deal.setInvestmentTypeParameter( investmentTypeParameters.stream().filter(investmentTypeParameter -> investmentTypeParameter.getParentType().getValue().equals("Co-Investment")).findFirst().orElse(null));
//            } else if (deal.getInvestmentType().equals(DealTypeEnum.FOLLOWONINV)) {
//                deal.setInvestmentTypeParameter( investmentTypeParameters.stream().filter(investmentTypeParameter -> investmentTypeParameter.getParentType().getValue().equals("Follow-on Investment")).findFirst().orElse(null));
//            }
//            else
//                deal.setInvestmentTypeParameter( investmentTypeParameters.stream().filter(investmentTypeParameter -> investmentTypeParameter.getParentType().getValue().equals("Cross-Investment")).findFirst().orElse(null));
//
//            dealRepository.save(deal);
//        }

  }
}
