package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.dto.grantmanagement.FtiGrantDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.service.grantmanagement.IRegionalDevelopmentGrantService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {DocumentMapper.class, PromoterMapper.class, ProjectMapper.class, InvestmentPlanMapper.class, FinancialPlanMapper.class, CommonMapperService.class, UnlockRequestHistoryMapper.class})
public abstract class FtiGrantMapper {
  @Autowired
  private IRegionalDevelopmentGrantService regionalDevelopmentGrantService;

  public abstract FtiGrant ftiGrantDtotoFtiGrant(FtiGrantDto ftiGrantDto);

  @Mapping(target = "hasInfrastructureAddButton", source = "ftiGrant", qualifiedByName = "checkHasInfrastructureAddButton")
  public abstract FtiGrantDto ftiGranttoFtiGrantDto(FtiGrant ftiGrant);

  @Named("checkHasInfrastructureAddButton")
  public Boolean checkHasInfrastructureAddButton(FtiGrant ftiGrant) {
    boolean result = false;
    if (ftiGrant != null && (ftiGrant.getBenefitName() != null && ftiGrant.getBenefitName().equals(GrantTypeEnum.REGIONAL_DEVELOPMENT_GRANT)) && ftiGrant.getProject() != null) {
      result = regionalDevelopmentGrantService.checkForInfrastructureRightByGrantId(ftiGrant.getId()) && !regionalDevelopmentGrantService.checkForExistingInfrastructureExpensesByProjectId(ftiGrant.getProject().getId());
    }
    return result;
  }

  public abstract List<FtiGrantDto> ftiGrantListtoFtiGrantDtoList(List<FtiGrant> ftiGrants);


}