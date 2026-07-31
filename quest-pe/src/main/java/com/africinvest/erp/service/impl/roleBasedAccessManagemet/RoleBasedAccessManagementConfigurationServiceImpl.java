package com.africinvest.erp.service.impl.roleBasedAccessManagemet;

import com.africinvest.erp.converters.mappers.RoleBasedAccessConfigurationMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.dto.configuration.DynamicRoleBasedAccessConfigurationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.rbac.DynamicRoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.rbac.RoleBasedAccessConfigurationRepository;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementConfigurationService;
import com.africinvest.utils.audit.AuditUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleBasedAccessManagementConfigurationServiceImpl implements IRoleBasedAccessManagementConfigurationService {
  private final RoleBasedAccessConfigurationMapper roleBasedAccessConfigurationMapper;
  private final RoleBasedAccessConfigurationRepository roleBasedAccessConfigurationRepository;
  private final DealRepository dealRepository;
  private final AfricinvestEntityRepository africinvestEntityRepository;
  private final DynamicRoleBasedAccessConfigurationRepository dynamicRoleBasedAccessConfigurationRepository;
  private final AuditUtils auditUtils;
  private final RoleBasedAccessManagementUtilsService roleBasedAccessManagementUtilsService;
  private final InvestorRepository investorRepository;
  private final CompanyRepository companyRepository;
  private final FundRepository fundRepository;

  @Override
  @Transactional
  public void saveEntityRoleBasedConfiguration(Long entityId,
                                               DynamicRoleBasedAccessConfigurationDto configurationDto) {
    AfricinvestEntity entity = africinvestEntityRepository.findById(entityId).orElse(null);
    activateAudit(entity);
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationDtoToDynamicRoleBasedAccessConfiguration(
        configurationDto);
    dynamicConfiguration.setRelatedTo(entity);
    if (dynamicConfiguration.getId() != null) {
      roleBasedAccessConfigurationRepository.deleteByConfiguration(dynamicConfiguration.getId());
      dynamicRoleBasedAccessConfigurationRepository.deleteByEntityIdAndConfigId(entityId,
          dynamicConfiguration.getId());
    }
    roleBasedAccessManagementUtilsService.generateRoleBasedConfigurationByOperation(dynamicConfiguration, configurationDto);
  }

  @Override
  public DynamicRoleBasedAccessConfigurationDto getEntityRoleBasedAccessConfiguration(
      Long entityId) {
    AfricinvestEntity entity = africinvestEntityRepository.findById(entityId).orElse(null);
    DynamicRoleBasedAccessConfiguration config = entity.getDynamicRoleBasedAccessConfiguration();
    return (config == null) ? new DynamicRoleBasedAccessConfigurationDto()
        : roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(
        config);
  }

  @Override
  @Transactional
  public void saveDealRoleBasedConfiguration(Long dealId,
                                             DynamicRoleBasedAccessConfigurationDto configurationDto) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    auditUtils.activateDealAudit(deal);
    DynamicRoleBasedAccessConfiguration dynamicConfiguration = roleBasedAccessConfigurationMapper.
        dynamicRoleBasedAccessConfigurationDtoToDynamicRoleBasedAccessConfiguration(
            configurationDto);
    dynamicConfiguration.setRelatedDeal(deal);
    if (dynamicConfiguration.getId() != null) {
      roleBasedAccessConfigurationRepository.deleteByConfiguration(dynamicConfiguration.getId());
      dynamicRoleBasedAccessConfigurationRepository.deleteByDealIdAndConfigId(dealId,
          dynamicConfiguration.getId());
    }
    roleBasedAccessManagementUtilsService.generateRoleBasedConfigurationByOperation(dynamicConfiguration, configurationDto);
  }

  @Override
  public DynamicRoleBasedAccessConfigurationDto getDealRoleBasedAccessConfiguration(Long dealId) {
    Deal deal = dealRepository.findById(dealId).orElse(null);
    DynamicRoleBasedAccessConfiguration config = deal.getDynamicRoleBasedAccessConfiguration();
    return (config == null) ? new DynamicRoleBasedAccessConfigurationDto()
        : roleBasedAccessConfigurationMapper.dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto(
        config);
  }

  private void activateAudit(AfricinvestEntity entity) {
    if (entity.getSummary().getCategory() != null && entity.getSummary().getCategory()
        .equals(AfricinvestEntityCategoryEnum.INVESTOR)) {
      investorRepository.findById(entity.getId()).ifPresent(investor -> {
        investor.setAuditField(!investor.getAuditField());
        investorRepository.save(investor);
      });

    } else if (entity.getSummary().getType() != null && entity.getSummary().getType()
        .equals(AfricinvestEntityEnumType.FUND)) {
      fundRepository.findById(entity.getId()).ifPresent(fund -> {
        fund.setAuditField(!fund.isAuditField());
        fundRepository.save(fund);
      });
    } else if (entity.getSummary().getType() != null && entity.getSummary().getType()
        .equals(AfricinvestEntityEnumType.COMPANY)) {
      companyRepository.findById(entity.getId()).ifPresent(company -> {
        company.setAuditField(!company.getAuditField());
        companyRepository.save(company);
      });
    }
  }
}
