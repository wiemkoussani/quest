package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.FinancialPlan;
import com.africinvest.erp.dto.grantmanagement.FinancialPlanDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {DecisionFinancialPlanMapper.class})
public interface FinancialPlanMapper {
    public FinancialPlan financialPlanDtotoFinancialPlan(FinancialPlanDto financialPlanDto);
    public FinancialPlanDto financialPlantoFinancialPlanDto(FinancialPlan financialPlan);

    public List<FinancialPlanDto> financialPlanListtoFinancialPlanDtoList(List<FinancialPlan> financialPlans);

}
