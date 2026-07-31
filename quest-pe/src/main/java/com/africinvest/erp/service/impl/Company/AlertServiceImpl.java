package com.africinvest.erp.service.impl.Company;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.alert.AlertModelDTO;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.AlertMapper;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.AlertFilter;
import com.africinvest.erp.domain.company.AlertParameters;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.AlertDelegationDto;
import com.africinvest.erp.dto.company.AlertDto;
import com.africinvest.erp.dto.company.AlertParametersDto;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import com.africinvest.erp.repository.commons.AlertAssigneeRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.specification.AlertSpecification;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.impl.accessRights.AccessRightsSpecificationService;
import com.africinvest.utils.CollectionUtils;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@EnableAsync
public class AlertServiceImpl implements IAlertService {

  private final AlertRepository alertRepository;
  private final IParameterService parameterService;
  private final CompanyRepository companyRepository;
  private final IParameterTypesService parameterTypesService;
  @Lazy
  private final IFundService fundService;
  private final DealRepository dealRepository;
  private final AlertAssigneeRepository alertAssigneeRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final AlertMapper alertMapper;
  private final CompanyMapper companyMapper;
  private final InvestorRepository investorRepository;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final ContactRepository contactRepository;
  private final FundRepository fundRepository;
  private final InvestorMapper mapper ;
  private final AccessRightsSpecificationService accessRightsSpecificationService;
  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("company.shortName", "company.name", "fund.shortName", "type.value", "description"));


  @Override
  public ResultListWrapper<AlertDto> getAlertsPage(AlertFilter filter, PageRequest page,
                                                   SpecificationConfig specificationConfig, String alertType) {

    Specification<Alert> specification = buildSpecification(filter, alertType, specificationConfig);

    List<AlertDto> alertDtos = fetchAlerts(specification, page).stream()
            .map(companyMapper::alertToAlertDto)
            .collect(Collectors.toList());

    return new ResultListWrapper<>(alertRepository.count(specification), alertDtos);
  }


  @Override
  public List<com.africinvest.erp.agentic.model.investor.AlertModelDTO> getAlertsPageModel(AlertFilter filter ) {

    SpecificationConfig specificationConfig = new SpecificationConfig("startDate", "DESC",
            "", "");
    Specification<Alert> specification = buildSpecification(filter, "all", specificationConfig);

    return fetchAlerts(specification, PageRequest.of(0 , Integer.MAX_VALUE))
            .stream()
            .map(mapper::alertToAlertModelDTO)
            .toList();

  }


  @Override
  public List<AlertModelDTO> getAlertsForModel(AlertFilter filter, String alertType) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "", "");
    Specification<Alert> specification = buildSpecification(filter, alertType, specificationConfig);

    return fetchAlerts(specification, PageRequest.of(0, Integer.MAX_VALUE)).stream()
            .map(alertMapper::alertToAlertModelDto)
            .collect(Collectors.toList());
  }

  private Specification<Alert> buildSpecification(AlertFilter filter, String alertType,
                                                  SpecificationConfig specificationConfig) {

    specificationConfig.setSearchFields(searchFields);
    if (alertType.equalsIgnoreCase("upComing")) {
      specificationConfig.setOrder("asc");
    }

    return Specification.where(
            new EntitySpecification<>(getAlertSpecification(filter, alertType), specificationConfig));
  }

  private List<Alert> fetchAlerts(Specification specification,  PageRequest page) {
    specification = specification.and(accessRightsSpecificationService.getAlertSpecification());
    return alertRepository.findAll(specification, page).getContent();
  }

  private AlertSpecification getAlertSpecification(AlertFilter filter, String alertType) {
    List<Long> types = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    List<Long> funds = new ArrayList<>();
    List<AfricinvestEntity> relatedTo = getRelatedToListFromRelatedToListDtoAndInvestors(filter.getRelatedTo());

    for (CompanyDto dto : filter.getCompanies()) {
      companies.add(dto.getId());
    }

    for (ParameterDto type : filter.getTypes()) {
      types.add(type.getId());
    }

    for (AfricinvestEntityDto dto : filter.getFunds()) {
      funds.add(dto.getId());
    }

    return new AlertSpecification(filter, companies, funds, types, alertType, relatedTo);
  }

  @Override
  @Transactional
  public ResultListWrapper<AlertDto> getFiltredAlert(AlertFilter alertFilter, int pageNumber, int itemsPerPage) {
    List<AlertDto> alerts = new ArrayList<>();
    List<Long> types = new ArrayList<>();
    List<Long> companies = new ArrayList<>();
    List<Long> funds = new ArrayList<>();

    for (CompanyDto dto : alertFilter.getCompanies()) {
      companies.add(dto.getId());
    }

    for (ParameterDto type : alertFilter.getTypes()) {
      types.add(type.getId());
    }

    for (AfricinvestEntityDto dto : alertFilter.getFunds()) {
      funds.add(dto.getId());
    }
    ResultListWrapper<Alert> alertsWrapper = alertRepository.findAlertCustom(alertFilter, companies, funds, types,
        PageRequest.of(pageNumber - 1, itemsPerPage), true);
    for (Alert alert : alertsWrapper.getResults()) {
      if (alert != null) {
        alerts.add(alertMapper.alertToAlertDto(alert));
      }
    }

    return new ResultListWrapper<>(alertsWrapper.getCount(), alerts);
  }

  @Override
  public AlertParameters getAlertFilterParameter() {
    AlertParameters alertParameters = new AlertParameters();
    alertParameters.setTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.ALERT_TYPE));
    List<Company> companies = CollectionUtils.toList(companyRepository.findInPortfolioCompanies());
    for (Company company : companies) {
      alertParameters.getCompanies().add(companyMapper.companyToCompanyNameDto(company));
    }
    alertParameters.setCountries(parameterService.getRegions());
    return alertParameters;
  }


  @Override
  @Transactional
  public AlertDto getAlert(Long alertId, Integer revisionNumber) throws FundRaisingNotFoundException {
    Alert alert = findAlertFromRepository(alertId, revisionNumber);
    if (alert == null) {
      throw new FundRaisingNotFoundException();
    }
    return companyMapper.alertToAlertDto(alert);

  }

  private Alert findAlertFromRepository(Long alertId, Integer revisionNumber) {
    Alert alert;
    if (revisionNumber == null) {
      alert = alertRepository.findById(alertId).orElse(null);
    } else {
      alert = alertRepository.findRevision(alertId, revisionNumber).get().getEntity();
    }
    return alert;
  }

  @Override
  @Transactional
  public AlertParametersDto getAlertParameters() {
    AlertParametersDto alertParameters = new AlertParametersDto();
    alertParameters.setFunds(fundService.getFundList(""));
    alertParameters.setTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.ALERT_TYPE));
    return alertParameters;
  }

  @Override
  @Transactional
  public void migrateAlertRelatedTo() {
    List<Alert> alerts = alertRepository.findAll();
    alerts.forEach(alert -> {
      alert.getRelatedTo().add(alert.getCompany());
      alert.getRelatedTo().add(alert.getFund());
      alert.setMigrationDate(new Date());
      alert.setCompany(null);
      alert.setFund(null);
    });

  }

  @Override
  @Transactional
  public void migrateAlertAssignees() throws DealNotFoundException {
    List<Alert> alerts = alertRepository.findAll();
    alerts.forEach(alert -> {
      if (alert.getFund() != null && alert.getCompany() != null) {
        Deal deal = dealRepository.findDealByFundIdAndCompanyId(alert.getFund().getId(), alert.getCompany().getId());

        if (deal != null) {
          alert.getAssignees().add(alertAssigneeRepository.save(new AlertAssignee(deal, AssigneeTypeEnum.DEAL_TEAM, deal.getDealName())));
          deal.getDealOwners().forEach(owner ->
              alert.getAssignees().add(alertAssigneeRepository.save(new AlertAssignee(owner, AssigneeTypeEnum.USER))));

        }
      }
    });

  }

  @Override
  @Transactional
  public ResultListWrapper<AlertDto> getDealAlerts(Long dealId, int pageNumber, int itemPerPage, String displayAlertsParam)
      throws DealNotFoundException {

    Deal deal = dealRepository.findById(dealId).orElse(null);
    Long companyId = deal.getCompany().getId();
    List<Alert> alerts;
    Long count;
    if (deal != null) {
      if (displayAlertsParam.equalsIgnoreCase("previous")) {
        alerts = alertRepository.findPreviousAlertsByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage), companyId);
        count = alertRepository.countPreviousAlertsByCompany(new Date(), companyId);
      } else if (displayAlertsParam.equalsIgnoreCase("upComing")) {
        alerts = alertRepository.findUpComingAlertsByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage), companyId);
        count = alertRepository.countUpcomingAlertsByCompany(new Date(), companyId);

      } else {
        alerts = alertRepository.findByCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
        count = alertRepository.countByCompanyId(companyId);
      }
    } else {
      throw new DealNotFoundException();
    }

    List<AlertDto> alertDto = new ArrayList<>();
    for (Alert alert : alerts) {
      alertDto.add(companyMapper.alertToAlertDto(alert));
    }
    return new ResultListWrapper<>(count, alertDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<AlertDto> getCompanyAlerts(Long companyId, int pageNumber, int itemPerPage, String displayAlertsParam) {
    List<Alert> alerts;
    Long count;
    if (displayAlertsParam.equalsIgnoreCase("previous")) {
      alerts = alertRepository.findPreviousAlertsByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage), companyId);
      count = alertRepository.countPreviousAlertsByCompany(new Date(), companyId);
    } else if (displayAlertsParam.equalsIgnoreCase("upComing")) {
      alerts = alertRepository.findUpComingAlertsByCompany(new Date(), PageRequest.of(pageNumber - 1, itemPerPage), companyId);
      count = alertRepository.countUpcomingAlertsByCompany(new Date(), companyId);

    } else {
      alerts = alertRepository.findByCompanyId(companyId, PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
      count = alertRepository.countByCompanyId(companyId);
    }
    List<AlertDto> alertDto = new ArrayList<>();
    for (Alert alert : alerts) {
      alertDto.add(companyMapper.alertToAlertDto(alert));
    }
    return new ResultListWrapper<>(count, alertDto);
  }


  @Override
  public List<EventCalendarDto> getEventsBetweenDates(Date startDate, Date endDate) {

    List<EventCalendarDto> eventsDto = new ArrayList<>();
    List<Alert> alerts = alertRepository.findBetweenDates(startDate, endDate);
    for (Alert alert : alerts) {
      eventsDto.addAll(companyMapper.alertToEventCalendarDto(alert));
    }
    return eventsDto;
  }

  @Override
  public List<EventCalendarDto> getEventsByRelatedToAndBetweenDates(Date startDate, Date endDate,
      List<AfricinvestEntityDto> relatedToList) {

    List<AfricinvestEntity> relatedTo = getRelatedToListFromRelatedToListDtoAndInvestors(relatedToList);

    List<EventCalendarDto> eventsDto = new ArrayList<>();
    List<Alert> alerts = alertRepository.findAlertsByRelatedToAndBetweenDates(startDate, endDate, relatedTo);
    for (Alert alert : alerts) {
      eventsDto.addAll(companyMapper.alertToEventCalendarDto(alert));
    }
    return eventsDto;
  }

  private List<AfricinvestEntity> getRelatedToListFromRelatedToListDtoAndInvestors(List<AfricinvestEntityDto> relatedToList) {
    List<Long> investorEntitiesIds = new ArrayList<>();
    List<AfricinvestEntity> relatedTo = new ArrayList<>();
    List<Long> investorIds = new ArrayList<>();
    for (AfricinvestEntityDto elt : relatedToList) {
      relatedTo.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(elt));
      if (elt.getCategory() != null && elt.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR)) {
        investorEntitiesIds.add(elt.getId());
      }
      if (elt.getType() != null && elt.getType().equals(AfricinvestEntityEnumType.INVESTOR)) {
        investorIds.add(elt.getId());
      }
    }
    List<AfricinvestEntitySummary> investors = investorRepository.getInvestorsByRelatedEntitiesIds(investorEntitiesIds);
    investors.forEach(summary -> relatedTo.add(africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntity(summary)));
    relatedTo.addAll(investorRepository.getRelatedEntitiesByInvestorIds(investorIds));

    return relatedTo;
  }

  @Override
  public Long getAlertPermissionLevel(long id) {
    Long permissionLevel = 0L;
    Alert alert = alertRepository.findById(id).orElse(null);
    if (alert != null) {
      permissionLevel = getRelatedToPermissionLevel(alert);
    }
    return permissionLevel;
  }

  @Override
  public void forwardAlert(AlertDelegationDto alertDelegationDto) {
    alertAssigneeRepository.updateAssigned(alertDelegationDto.getId(),
        alertDelegationDto.getDelegate().getFirstName() + " " + alertDelegationDto.getDelegate().getLastName(),
        alertDelegationDto.getDelegate().getId());
  }

  private Long getRelatedToPermissionLevel(Alert alert) {
    Long permissionLevel = PrivilegeLevelsConstants.NO_ACCESS;
    Set<AfricinvestEntity> relatedTo = alert.getRelatedTo();
    if (relatedTo.isEmpty()) {
      return PrivilegeLevelsConstants.FULL_ACCESS;
    }
    Set<OwnedEntity> investors = new HashSet<>();
    Set<OwnedEntity> contacts = new HashSet<>();
    Set<OwnedEntity> companies = new HashSet<>();
    Set<OwnedEntity> funds = new HashSet<>();
    Set<OwnedEntity> deals = new HashSet<>();

    for (AfricinvestEntity africinvestEntity : relatedTo) {
      if (africinvestEntity instanceof Investor) {

        investorRepository.findById(africinvestEntity.getId()).ifPresent(investor -> {
          investors.add(investor);
          if (investor.getInvestorEntityType() == AfricinvestEntityEnumType.COMPANY) {
            companyRepository.findById(investor.getInvestorEntity().getId()).ifPresent(company -> {
              companies.add(company);
            });
          } else if (investor.getInvestorEntityType() == AfricinvestEntityEnumType.CONTACT) {
            contactRepository.findById(africinvestEntity.getId()).ifPresent(contact -> {
              contacts.add(contact);
            });
          }
        });
      } else if (africinvestEntity instanceof Contact) {
        contactRepository.findById(africinvestEntity.getId()).ifPresent(contact -> {
          contacts.add(contact);
          if (contact.getInvestor() != null) {
            investors.add(contact.getInvestor());
          }
        });
      } else if (africinvestEntity instanceof Company) {
        companyRepository.findById(africinvestEntity.getId()).ifPresent(company -> {
          companies.add(company);
          if (company.getInvestor() != null) {
            investors.add(company.getInvestor());
          }
          List<Deal> companyDealList = dealRepository.findByCompanyId(company.getId());
          deals.addAll(companyDealList);
        });

      } else if (africinvestEntity instanceof Fund) {
        fundRepository.findById(africinvestEntity.getId()).ifPresent(fund -> {
          funds.add(fund);
        });
      }
    }

    Map<Long, Long> privilegeMap = new HashMap<>();

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(investors,
        AccessRightsStaticSectionEnum.INVESTOR_ALERTS));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(contacts,
        AccessRightsStaticSectionEnum.CONTACT_ALERTS));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(companies,
        AccessRightsStaticSectionEnum.COMPANY_ALERTS));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(funds,
        AccessRightsStaticSectionEnum.FUND_ALERTS));

    privilegeMap.putAll(accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(deals,
        AccessRightsStaticSectionEnum.PIPELINE_ALERTS));

    for (Map.Entry<Long, Long> privilegeEntry : privilegeMap.entrySet()) {
      permissionLevel = Math.max(privilegeEntry.getValue(), permissionLevel);
    }

    return permissionLevel;
  }

}
