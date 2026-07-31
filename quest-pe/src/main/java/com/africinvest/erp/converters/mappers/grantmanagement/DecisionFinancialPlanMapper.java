package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.DecisionFinancialPlan;
import com.africinvest.erp.dto.grantmanagement.DecisionFinancialPlanDto;
import org.mapstruct.Mapper;

import java.util.List;
@Mapper(config = GlobalMapperConfig.class, uses = {})
public interface DecisionFinancialPlanMapper {
    public DecisionFinancialPlan decisionFinancialPlanDtotoDecisionFinancialPlan(DecisionFinancialPlanDto decisionFinancialPlanDto);
    public DecisionFinancialPlanDto decisionFinancialPlantoDecisionFinancialPlanDto(DecisionFinancialPlan decisionFinancialPlan);

    public List<DecisionFinancialPlanDto> decisionFinancialPlanListtoDecisionFinancialPlanDtoList(List<DecisionFinancialPlan> decisionFinancialPlans);

}
