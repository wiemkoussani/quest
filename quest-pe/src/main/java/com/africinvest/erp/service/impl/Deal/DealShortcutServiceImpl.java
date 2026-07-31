package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.GICS;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.InvestmentEntity;
import com.africinvest.erp.dto.deal.DealShortcutDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.InvestmentEntityRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Deal.IDealShortcutService;
import com.africinvest.erp.service.Deal.IDealTeamService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.utils.audit.AuditUtils;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DealShortcutServiceImpl implements IDealShortcutService {

  private final DealRepository dealRepository;
  private final IDealService dealService;
  private final IDealTeamService dealTeamService;
  private final AuditUtils auditUtils;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final ICompanyDealService companyDealService;
  private final AddressRepository addressRepository;
  private final FundMapper fundMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final GICSMapper gICSMapper;
  private final ParameterMapper parameterMapper;
  private final LocationMapper locationMapper;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

  @Override
  public DealShortcutDto getDealShortcut(Long dealId, Integer revisionNumber)
      throws DealNotFoundException {
    Deal deal = dealService.findDealFromRepository(dealId, revisionNumber);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    return dealOverviewMapper.dealToDealShortcut(deal);
  }

  @Override
  public DealShortcutDto saveDealShortCut(DealShortcutDto dealShortcutDto)
      throws DealNotFoundException {
    Deal deal = dealRepository.findById(dealShortcutDto.getId()).orElse(null);
    if (deal == null) {
      throw new DealNotFoundException();
    }
    auditUtils.activateDealAudit(deal);
    if (dealShortcutDto.getFirstInvestmentEntity().getInvestmentEntity() != null) {
      dealService.updateRelatedEntitiesAfterChangeDealFirstInvestment(deal,
          dealShortcutDto.getFirstInvestmentEntity().getInvestmentEntity().getId());
    }
    deal.setHotDeal(
        dealShortcutDto.getHotDeal() != null
            ? parameterMapper.orderedParameterDtoToOrderedParameter(
            dealShortcutDto.getHotDeal()) : null);

    deal.setSubStatus(
        dealShortcutDto.getSubStatus() != null ? parameterMapper.parameterDtoToParameter(
            dealShortcutDto.getSubStatus()) : null);

    deal.setScreeningMemoLink(dealShortcutDto.getScreeningMemoLink());

    Company company = updateCompany(dealShortcutDto, deal);

    deal.setCompany(company);

    deal.setInvestmentTypeEkuity(dealShortcutDto.getInvestmentTypeEkuity() != null ?
        parameterMapper.parameterDtoToParameter(dealShortcutDto.getInvestmentTypeEkuity()) : null);

    if (dealShortcutDto.getFirstInvestmentEntity() != null) {
      InvestmentEntityDto firstInvestmentDto = dealShortcutDto.getFirstInvestmentEntity();
      FundNameDto fundNameDto = firstInvestmentDto.getInvestmentEntity();
      Double potentialFollowOn = firstInvestmentDto.getPotentialFollowOnInvestment();
      InvestmentEntity firstInvestment = deal.getFirstInvestment();
      if (fundNameDto != null) {
        firstInvestment.setInvestmentEntity(fundMapper.fundNameDtoToFund(fundNameDto));
      } else {
        firstInvestment.setInvestmentEntity(null);
      }
      firstInvestment.setPotentialFollowOnInvestment(potentialFollowOn);
      firstInvestment = investmentEntityRepository.save(firstInvestment);
      if (firstInvestmentDto.getInvestmentEntity() != null &&
          (deal.getFirstInvestment().getInvestmentEntity() == null ||
              !firstInvestmentDto.getInvestmentEntity().getId()
                  .equals(deal.getFirstInvestment().getInvestmentEntity().getId()))) {
        dealTeamService.notifyDealFundTeam(firstInvestmentDto.getInvestmentEntity().getId(), deal);
      }
      deal.setFirstInvestment(firstInvestment);
    }
    Deal savedDeal = dealRepository.save(deal);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.PIPELINE, deal.getId());
    if (deal.getDynamicRoleBasedAccessConfiguration() != null) {
      roleBasedAccessManagementService.updateGeneratedRole(
          deal.getDynamicRoleBasedAccessConfiguration(), "DT_" + deal.getDealShortName());
    }
    return dealOverviewMapper.dealToDealShortcut(savedDeal);
  }

  public Company updateCompany(DealShortcutDto dealShortcutDto, Deal deal) {
    Company company = deal.getCompany();
    company.setAfricinvestSector(dealShortcutDto.getAfricinvestSector() != null ?
        parameterMapper.parameterDtoToParameter(dealShortcutDto.getAfricinvestSector()) : null);

    if (dealShortcutDto.getCountry() != null) {
      Address address = new Address();
      if (company.getFullAddress() != null) {
        address = company.getFullAddress();
      }
      address.setCountry(locationMapper.locationDtoToLocation(dealShortcutDto.getCountry()));
      company.setFullAddress(addressRepository.save(address));
    } else {
      if (company.getFullAddress() != null) {
        company.getFullAddress().setCountry(null);
      }
    }

    if (dealShortcutDto.getSectors() != null && !dealShortcutDto.getSectors().isEmpty()) {
      List<GICS> sectorsDto = new ArrayList<>();
      for (GICSDto sector : dealShortcutDto.getSectors()) {
        sectorsDto.add(gICSMapper.gicsDtoToGICS(sector));
      }
      company.setCompanySector(sectorsDto);
    } else {
      company.setCompanySector(null);
    }
    if (dealShortcutDto.getGovernorate() != null) {
      company.setGovernorate(
          locationMapper.locationDtoToLocation(dealShortcutDto.getGovernorate()));
    }
    company.setDelegation(
        dealShortcutDto.getGovernorate() != null ? locationMapper.locationDtoToLocation(
            dealShortcutDto.getDelegation())
            : null);

    company = companyDealService.save(company);
    return company;
  }


}
