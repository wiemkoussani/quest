package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.ApprovedInvestmentPlan;
import com.africinvest.erp.dto.grantmanagement.ApprovedInvestmentPlanDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {})

public interface ApprovedInvestmentPlanMapper {
    public ApprovedInvestmentPlan approvedInvestmentPlanDtotoApprovedInvestmentPlan(ApprovedInvestmentPlanDto approvedInvestmentPlanDto);
    public ApprovedInvestmentPlanDto approvedInvestmentPlantoApprovedInvestmentPlanDto(ApprovedInvestmentPlan approvedInvestmentPlan);

    public List<ApprovedInvestmentPlanDto> approvedInvestmentPlanListtoApprovedInvestmentPlanDtoList(List<ApprovedInvestmentPlan> approvedInvestmentPlans);

}
