package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.dto.accessRights.SharingRuleDto;
import com.africinvest.erp.dto.accessRights.SharingRuleSummaryDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class, uses = {AccessRightsMapper.class, AIUserMapper.class,
    ComplianceRuleMapper.class, AfricinvestEntityMapper.class, DealMapper.class,
    DealOverviewMapper.class})
public interface SharingRuleMapper {

  SharingRuleDto sharingRuleToSharingRuleDto(SharingRule sharingRule);

  SharingRuleSummaryDto sharingRuleToSharingRuleSummaryDto(SharingRule sharingRule);


  SharingRule sharingRuleDtoToSharingRule(SharingRuleDto sharingRuleDto);


}
