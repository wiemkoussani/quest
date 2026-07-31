package com.africinvest.erp.service.impl.grantmanagement.imports;

import com.africinvest.erp.domain.grantManagement.InvestmentPlan;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.grantmanagement.GrantRelatedEntities;
import com.africinvest.erp.enumerations.GrantSubCategoryEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.parameter.ParameterRepository;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@SuppressWarnings("unused")
@Service
@AllArgsConstructor
public class GrantCalculationsUtils {

  public static final int AGRICULTURE_INVESTMENT_THRESHOLD = 200000;
  public static final int FISHING_INVESTMENT_THRESHOLD = 300000;
  public static final int AQUACULTURE_INVESTMENT_THRESHOLD = 500000;
  private final ParameterRepository parameterRepository;
  private List<String> agriculturalActivities;

  private void populateAgriculturalActivities(List<String> agriculturalActivities) {
    agriculturalActivities.add("Culture de céréales (à l'exception du riz)");
    agriculturalActivities.add("Culture du riz");
    agriculturalActivities.add("Culture de légumes, de melons, de racines et de tubercules");
    agriculturalActivities.add("Culture de la canne à sucre");
    agriculturalActivities.add("Production de tabac");
    agriculturalActivities.add("Culture de plantes à fibres");
    agriculturalActivities.add("Culture de légumineuses et de graines oléagineuses");
    agriculturalActivities.add("Culture de fourrages");
    agriculturalActivities.add("Horticulture et autres cultures non permanentes");
    agriculturalActivities.add("Culture de la vigne");
    agriculturalActivities.add("Culture de palmiers-dattiers");
    agriculturalActivities.add("Culture d'agrumes");
    agriculturalActivities.add("Culture de fruits à pépins et à noyau");
    agriculturalActivities.add("Culture d'autres fruits d'arbres ou d'arbustes et de fruits à coque");
    agriculturalActivities.add("Culture d'oliviers");
    agriculturalActivities.add("Culture de plantes à boissons");
    agriculturalActivities.add("Culture de plantes à épices, aromatiques, médicinales et pharmaceutiques");
    agriculturalActivities.add("Autres cultures permanentes");
    agriculturalActivities.add("Pépinières");
    agriculturalActivities.add("Elevage de vaches laitières");
    agriculturalActivities.add("Elevage d'autres bovins à viande");
    agriculturalActivities.add("Elevage de chevaux et d'autres équidés");
    agriculturalActivities.add("Elevage de chameaux et d'autres camélidés");
    agriculturalActivities.add("Elevage d'ovins et de caprins");
    agriculturalActivities.add("Elevage de porcins");
    agriculturalActivities.add("Elevage de volailles");
    agriculturalActivities.add("Elevage d'autres animaux");
    agriculturalActivities.add("Culture et élevage associés");
    agriculturalActivities.add("Activités de soutien aux cultures");
    agriculturalActivities.add("Activités de soutien à la production animale");
    agriculturalActivities.add("Traitement primaire des récoltes");
    agriculturalActivities.add("Traitement des semences");
    agriculturalActivities.add("Chasse, piégeage et services annexes");
    agriculturalActivities.add("Sylviculture et autres activités forestières");
    agriculturalActivities.add("Exploitation forestière");
    agriculturalActivities.add("Récolte de l'alfa");
    agriculturalActivities.add("Récolte du liège");
    agriculturalActivities.add("Récolte d'autres produits forestiers non ligneux poussant à l'état sauvage");
    agriculturalActivities.add("Services de soutien à l'exploitation forestière");
  }

  public Parameter getGrantCategory(Parameter sector, Parameter activity) {
    Parameter performanceGrantCategory = parameterRepository.findByTypeAndValue(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY,
        "Autres");
    if (sector != null && activity != null) {
      if (sector.getType() != null && sector.getType().equals(ParameterTypeEnum.PROJECT_SECTOR) && sector.getValue() != null
          && sector.getValue().trim().equals("Agriculture, exploitation des forets et peche")) {
        if (activity.getType() != null && activity.getType().equals(ParameterTypeEnum.PROJECT_ACTIVITY)) {
          this.populateAgriculturalActivities(agriculturalActivities);
          if (activity.getValue() != null && agriculturalActivities.contains(activity.getValue().trim())) {
            return parameterRepository.findByTypeAndValue(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY, "Agriculture");
          } else if (activity.getValue() != null) {
            return switch (activity.getValue().trim()) {
              case "Pêche en mer", "Pêche en eau douce" ->
                  parameterRepository.findByTypeAndValue(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY, "Pêche");
              case "Aquaculture en mer", "Aquaculture en eau douce" ->
                  parameterRepository.findByTypeAndValue(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY, "Aquaculture");
              default -> parameterRepository.findByTypeAndValue(ParameterTypeEnum.ECONOMIC_PERFORMANCE_GRANT_CATEGORY, "Autres");
            };
          }
        }
      }
    } else {
      return null;
    }
    return performanceGrantCategory;
  }

  public GrantSubCategoryEnum getGrantSubCategory(Parameter category, Double investmentAmount) {
    GrantSubCategoryEnum subCategoryEnum = GrantSubCategoryEnum.NO_CATEGORY;
    if (category != null && category.getValue() != null && investmentAmount != null) {
      String categoryValue = category.getValue().trim();
      if (categoryValue.equals("Agriculture") && investmentAmount < AGRICULTURE_INVESTMENT_THRESHOLD) {
        subCategoryEnum = GrantSubCategoryEnum.CATEGORY_A;
      } else if (categoryValue.equals("Pêche") && investmentAmount < FISHING_INVESTMENT_THRESHOLD) {
        subCategoryEnum = GrantSubCategoryEnum.CATEGORY_A;
      } else if (categoryValue.equals("Aquaculture") && investmentAmount < AQUACULTURE_INVESTMENT_THRESHOLD) {
        subCategoryEnum = GrantSubCategoryEnum.CATEGORY_A;
      } else if (categoryValue.equals("Agriculture") && investmentAmount >= AGRICULTURE_INVESTMENT_THRESHOLD) {
        subCategoryEnum = GrantSubCategoryEnum.CATEGORY_B;
      } else if (categoryValue.equals("Pêche") && investmentAmount >= FISHING_INVESTMENT_THRESHOLD) {
        subCategoryEnum = GrantSubCategoryEnum.CATEGORY_B;
      } else if (categoryValue.equals("Aquaculture") && investmentAmount >= AQUACULTURE_INVESTMENT_THRESHOLD) {
        subCategoryEnum = GrantSubCategoryEnum.CATEGORY_B;
      }
    }
    return subCategoryEnum;
  }

  public Project calculateInvestmentProcessProgressPercentageCalculated(GrantRelatedEntities grantRelatedEntities) {
    InvestmentPlan investmentPlan = grantRelatedEntities.getInvestmentPlan();
    Double completedSum = calculateCompletedSum(investmentPlan);
    Double awardDecisionSum = calculateAwardDecisionSum(investmentPlan);
    Project project = grantRelatedEntities.getProject();
    if (awardDecisionSum != 0.0) {
      project.setInvestmentProcessProgressPercentageCalculated(completedSum / awardDecisionSum);

    } else {
      project.setInvestmentProcessProgressPercentageCalculated(0.0);
    }
    return project;
  }

  private Double calculateCompletedSum(InvestmentPlan investmentPlan) {
    Double completedSum = 0.0;
    if (investmentPlan.getLand() != null) {
      completedSum += investmentPlan.getLand().getCompleted();
    }
    if (investmentPlan.getCivilEngineeringExpenditure() != null) {
      completedSum += investmentPlan.getCivilEngineeringExpenditure().getCompleted();
    }
    if (investmentPlan.getFurnishingExpenditure() != null) {
      completedSum += investmentPlan.getFurnishingExpenditure().getCompleted();
    }
    if (investmentPlan.getImportedEquipment() != null) {
      completedSum += investmentPlan.getImportedEquipment().getCompleted();
    }
    if (investmentPlan.getLocalEquipment() != null) {
      completedSum += investmentPlan.getLocalEquipment().getCompleted();
    }
    if (investmentPlan.getTransportationEquipment() != null) {
      completedSum += investmentPlan.getTransportationEquipment().getCompleted();
    }
    if (investmentPlan.getApproachAndMiscellaneousExpenses() != null) {
      completedSum += investmentPlan.getApproachAndMiscellaneousExpenses().getCompleted();
    }
    if (investmentPlan.getWorkingCapital() != null) {
      completedSum += investmentPlan.getWorkingCapital().getCompleted();
    }
    return completedSum;
  }

  private Double calculateAwardDecisionSum(InvestmentPlan investmentPlan) {
    Double awardDecisionSum = 0.0;
    if (investmentPlan.getLand() != null) {
      awardDecisionSum += investmentPlan.getLand().getAwardDecision();
    }
    if (investmentPlan.getCivilEngineeringExpenditure() != null) {
      awardDecisionSum += investmentPlan.getCivilEngineeringExpenditure().getAwardDecision();
    }
    if (investmentPlan.getFurnishingExpenditure() != null) {
      awardDecisionSum += investmentPlan.getFurnishingExpenditure().getAwardDecision();
    }
    if (investmentPlan.getImportedEquipment() != null) {
      awardDecisionSum += investmentPlan.getImportedEquipment().getAwardDecision();
    }
    if (investmentPlan.getLocalEquipment() != null) {
      awardDecisionSum += investmentPlan.getLocalEquipment().getAwardDecision();
    }
    if (investmentPlan.getTransportationEquipment() != null) {
      awardDecisionSum += investmentPlan.getTransportationEquipment().getAwardDecision();
    }
    if (investmentPlan.getApproachAndMiscellaneousExpenses() != null) {
      awardDecisionSum += investmentPlan.getApproachAndMiscellaneousExpenses().getAwardDecision();
    }
    if (investmentPlan.getWorkingCapital() != null) {
      awardDecisionSum += investmentPlan.getWorkingCapital().getAwardDecision();
    }
    return awardDecisionSum;
  }
}
