package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.InvestmentPlan;
import com.africinvest.erp.dto.grantmanagement.InvestmentPlanDto;
import org.mapstruct.Mapper;

import java.util.List;
@Mapper(config = GlobalMapperConfig.class, uses = {ApprovedInvestmentPlanMapper.class})
public interface InvestmentPlanMapper {

    public InvestmentPlan investmentPlanDtotoInvestmentPlan(InvestmentPlanDto investmentPlanDto);
    public InvestmentPlanDto investmentPlantoInvestmentPlanDto(InvestmentPlan investmentPlan);

    public List<InvestmentPlanDto> investmentPlanListtoInvestmentPlanDtoList(List<InvestmentPlan> investmentPlans);


}
