package com.africinvest.erp.service.impl.financialInstrument;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.deal.InstrumentModelDTO;
import com.africinvest.erp.converters.mappers.financialInstrument.InstrumentInfoMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.financialInstrument.*;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.financialInstrument.InstrumentDetailsDto;
import com.africinvest.erp.dto.financialInstrument.InstrumentInfoDto;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.financialInstrument.*;
import com.africinvest.erp.repository.specification.InstrumentSpecification;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.financialInstrument.IInstrumentInfoService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public
class InstrumentInfoServiceImpl implements IInstrumentInfoService {

  private final InstrumentInfoRepository instrumentInfoRepository;
  private final ActionInstrumentRepository actionInstrumentRepository;
  private final InvestVehicleActionInstrumentRepository investVehicleActionInstrumentRepository;
  private final BondInstrumentRepository bondInstrumentRepository;
  private final GrantInstrumentRepository grantInstrumentRepository;
  private final LoanInstrumentRepository loanInstrumentRepository;
  private final ObligationInstrumentRepository obligationInstrumentRepository;
  private final OffBalanceSheetInstrumentRepository offBalanceSheetInstrumentRepository;
  private final InstrumentInfoMapper instrumentInfoMapper;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final CompanyRepository companyRepository;

  @Override
  public ResultListWrapper<InstrumentInfoDto> getInstrumentInfoPage(Long companyId, SpecificationConfig specificationConfig,
      PageRequest page) {

    specificationConfig.setSearchFields(
        Arrays.asList("name", "company.name", "issueDate", "instrumentType", "currency.name", "shortCode", "comment"));

    Specification<InstrumentInfo> specification = Specification.where(
        new EntitySpecification<>(this.getInstrumentSpecification(companyId, specificationConfig), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getInstrumentSpecification());
    Page<InstrumentInfo> instrumentInfos = instrumentInfoRepository.findAll(specification, page);
    List<InstrumentInfoDto> result = getInstrumentInfoDtoAndSetPermissionLevel(instrumentInfos.getContent());
    Long count = instrumentInfos.getTotalElements();
    ResultListWrapper<InstrumentInfoDto> resultListWrapper = new ResultListWrapper<>(count,
        result);
    return resultListWrapper;
  }

  private InstrumentSpecification getInstrumentSpecification(Long entityId, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("name", "company.name", "issueDate", "instrumentType", "currency.name", "shortCode", "comment"));
    List<Long> companiesIds = new ArrayList<>();
    if (entityId != null && entityId > -1) {
      companiesIds.add(entityId);
    }
    return new InstrumentSpecification(companiesIds);
  }

  public List<InstrumentInfoDto> getInstrumentInfoDtoAndSetPermissionLevel(List<InstrumentInfo> instrumentInfos) {
    List<InstrumentInfoDto> instrumentInfoDtos = new ArrayList<>();
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    ownedEntity.addAll(instrumentInfos);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_INSTRUMENTS, null);
    for (InstrumentInfo instrumentInfo : instrumentInfos) {
      InstrumentInfoDto dto = instrumentInfoMapper.instrumentInfoToInstrumentInfoDto(instrumentInfo);
      dto.setPermissionLevel(privilegeMap.getOrDefault(instrumentInfo.getId(), PrivilegeLevelsConstants.NO_ACCESS));
      instrumentInfoDtos.add(dto);
    }
    return instrumentInfoDtos;
  }

  @Override
  public InstrumentInfoDto saveInstrumentInfo(InstrumentInfoDto instrumentInfoDto) {
    setIssueDateToNewInstrument(instrumentInfoDto);
    switch (instrumentInfoDto.getInstrumentType()) {
      case ACTION -> {
        ActionInstrument actionInstrument = instrumentInfoMapper.instrumentInfoDtoToActionInstrument(instrumentInfoDto);
        actionInstrument = actionInstrumentRepository.save(actionInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(actionInstrument);
      }
      case BOND -> {
        BondInstrument bondInstrument = instrumentInfoMapper.instrumentInfoDtoToBondInstrument(instrumentInfoDto);
        bondInstrument = bondInstrumentRepository.save(bondInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(bondInstrument);
      }
      case GRANT -> {
        GrantInstrument grantInstrument = instrumentInfoMapper.instrumentInfoDtoToGrantInstrument(instrumentInfoDto);
        grantInstrument = grantInstrumentRepository.save(grantInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(grantInstrument);
      }
      case LOAN -> {
        LoanInstrument loanInstrument = instrumentInfoMapper.instrumentInfoDtoToLoanInstrument(instrumentInfoDto);
        loanInstrument = loanInstrumentRepository.save(loanInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(loanInstrument);
      }
      case OBLIGATION -> {
        ObligationInstrument obligationInstrument = instrumentInfoMapper.instrumentInfoDtoToObligationInstrument(instrumentInfoDto);
        obligationInstrument = obligationInstrumentRepository.save(obligationInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(obligationInstrument);
      }
      case OFF_BALANCE_SHEET -> {
        OffBalanceSheetInstrument offBalanceSheetInstrument = instrumentInfoMapper.instrumentInfoDtoToOffBalanceSheetInstrument(
            instrumentInfoDto);
        offBalanceSheetInstrument = offBalanceSheetInstrumentRepository.save(offBalanceSheetInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(offBalanceSheetInstrument);
      }
      case INVEST_VEHICLE_ACTION -> {
        InvestVehicleActionInstrument investVehicleActionInstrument = instrumentInfoMapper.instrumentInfoDtoToInvestVehicleActionInstrument(
            instrumentInfoDto);
        investVehicleActionInstrument = investVehicleActionInstrumentRepository.save(investVehicleActionInstrument);
        return getInstrumentInfoDtoAndSetPermissionLevel(investVehicleActionInstrument);
      }
      default -> {
        return null;
      }
    }
  }

  public InstrumentInfoDto getInstrumentInfoDtoAndSetPermissionLevel(InstrumentInfo instrumentInfos) {
    Set<OwnedEntityDealOrFundRelated> ownedEntity = new HashSet<>();
    Company company = companyRepository.findById(instrumentInfos.getCompany().getId()).orElse(null);
    instrumentInfos.setCompany(company);
    ownedEntity.add(instrumentInfos);
    Map<Long, Long> privilegeMap = accessRightsDefaultService.getSecondLevelPrivilegeLevelMap(ownedEntity,
        AccessRightsStaticSectionEnum.PIPELINE_INSTRUMENTS, null);
    InstrumentInfoDto dto = instrumentInfoMapper.instrumentInfoToInstrumentInfoDto(instrumentInfos);
    dto.setPermissionLevel(privilegeMap.getOrDefault(instrumentInfos.getId(), PrivilegeLevelsConstants.NO_ACCESS));
    return dto;
  }

  @Override
  public void deleteInstrumentInfo(Long instrumentInfoId) {
    instrumentInfoRepository.deleteById(instrumentInfoId);
  }


  @Override
  public List<InstrumentInfoDto> getInstrumentInfoList(Long companyId, SpecificationConfig specificationConfig) {
    Specification<InstrumentInfo> specification = Specification.where(
        new EntitySpecification<>(this.getInstrumentSpecification(companyId, specificationConfig), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getInstrumentSpecification());
    List<InstrumentInfo> instrumentInfos = this.instrumentInfoRepository.findAll(specification);
    Set<InstrumentInfoDto> result = instrumentInfos
        .stream()
        .map(instrumentInfoMapper::instrumentInfoToInstrumentInfoDto)
        .collect(Collectors.toSet());
    return result.stream().toList();
  }

  @Override
  public List<InstrumentModelDTO> getInstrumentInfoModelList(Long companyId, SpecificationConfig specificationConfig) {
    Specification<InstrumentInfo> specification = Specification.where(
            new EntitySpecification<>(this.getInstrumentSpecification(companyId, specificationConfig), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getInstrumentSpecification());
    List<InstrumentInfo> instrumentInfos = this.instrumentInfoRepository.findAll(specification);
    return instrumentInfos.stream()
            .map(instrumentInfoMapper::instrumentInfoToInstrumentModelDto)
            .distinct()
            .toList();
  }

  @Override
  public List<InstrumentDetailsDto> getInstrumentsByCompanyID(Long companyID) {
    return instrumentInfoMapper.instrumentInfoListToInstrumentDetailsDtoList(
        instrumentInfoRepository.findInstrumentInfoByCompany_Id(companyID));
  }

  private void setIssueDateToNewInstrument(InstrumentInfoDto instrumentInfoDto) {
    if (instrumentInfoDto.getId() == null) {
      instrumentInfoDto.setIssueDate(new Date());
    }
  }
}
