package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.InfrastructureExpenses;
import com.africinvest.erp.dto.grantmanagement.InfrastructureExpensesDto;
import org.mapstruct.Mapper;

import java.util.List;
@Mapper(config = GlobalMapperConfig.class, uses = {ParameterMapper.class, ContactMapper.class, ProjectMapper.class, InvestmentPlanMapper.class, FinancialPlanMapper.class})
public interface InfrastructureExpensesMapper {
    public InfrastructureExpenses infrastructureExpensesDtotoInfrastructureExpenses(InfrastructureExpensesDto infrastructureExpensesDto);
    public InfrastructureExpensesDto infrastructureExpensestoInfrastructureExpensesDto(InfrastructureExpenses infrastructureExpenses);

    public List<InfrastructureExpensesDto> infrastructureExpensesListtoInfrastructureExpensesDtoList(List<InfrastructureExpenses> infrastructureExpensess);
}
