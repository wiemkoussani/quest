package com.africinvest.erp.dto.grantmanagement;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class InvestmentPlanDto {
    private Long id;

    private ApprovedInvestmentPlanDto land;
    private ApprovedInvestmentPlanDto civilEngineeringExpenditure;
    private ApprovedInvestmentPlanDto furnishingExpenditure;
    private ApprovedInvestmentPlanDto importedEquipment;
    private ApprovedInvestmentPlanDto localEquipment;
    private ApprovedInvestmentPlanDto transportationEquipment;
    private ApprovedInvestmentPlanDto approachAndMiscellaneousExpenses;
    private ApprovedInvestmentPlanDto workingCapital;
}
