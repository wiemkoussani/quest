package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.task.CompanyOpportunityStatusHistory;
import com.africinvest.erp.domain.task.TaskOpportunityDefinitionStatusHistory;
import com.africinvest.erp.dto.task.StatusHistoryDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface StatusHistoryMapper {
  StatusHistoryDto companyOpportunityStatusHistoryToStatusHistoryDto(CompanyOpportunityStatusHistory companyOpportunityStatusHistory);

  StatusHistoryDto taskOpportunityDefinitionStatusHistoryToStatusHistoryDto(TaskOpportunityDefinitionStatusHistory taskOpportunityDefinitionStatusHistory);

}
