package com.africinvest.erp.service.impl.ESG;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.esg.ESGActionPlan;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.comparator.YearQuarter;
import com.africinvest.erp.dto.esg.*;
import com.africinvest.erp.dto.relations.LinkTypeEnum;
import com.africinvest.erp.enumerations.AccessRightsStaticSectionEnum;
import com.africinvest.erp.enumerations.ActionPlanCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.FundRaisingNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.DynamicLink.IContactDynamicLinkService;
import com.africinvest.erp.service.ESG.IESGActionPlanService;
import com.africinvest.erp.service.ESG.IESGActionPlanSpecificationProvider;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.Parameter.IRegionService;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.constants.DateFormatConstants;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ESGActionPlanServiceImpl implements IESGActionPlanService {


  public static final int ADJUSTMENT_YEAR = 1900;
  private final IParameterTypesService parameterTypesService;
  private final ESGActionPlanRepository actionPlanRepository;
  private final IParameterService parameterService;
  private final IRegionService regionService;
  private final CompanyRepository companyRepository;
  private final IDealService dealService;
  private final AuditUtils auditUtils;
  private final CompanyMapper companyMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final IContactDynamicLinkService iContactDynamicLinkService;
  private final IESGActionPlanSpecificationProvider esgActionPlanSpecificationProvider;
  private final SessionBean sessionBean;
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final SpecificationUtilsService specificationUtilsService;

  @Override
  @Transactional
  public ResultListWrapper<ESGActionPlanDto> getActionPlans(int pageNumber, int itemPerPage,
      String sortParam) {
    List<ESGActionPlan> plans = actionPlanRepository
        .findAllByOrderByPlannedStartDateDesc(PageRequest.of(pageNumber - 1, itemPerPage))
        .getContent();
    List<ESGActionPlanDto> plansDto = new ArrayList<>();
    for (ESGActionPlan plan : plans) {
      plansDto.add(companyMapper.esgActionPlanToESGActionPlanDto(plan));
    }
    Long count = actionPlanRepository.countActionPlans();
    return new ResultListWrapper<>(count, plansDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<ESGActionPlanDto> getActionPlanPage(ESGActionPlanFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig, Integer revisionId) {
    Specification<ESGActionPlan> specification = null;
    if (specificationConfig != null) {
      specification =
          Specification.where(
              new EntitySpecification<>(
                  this.esgActionPlanSpecificationProvider.getActionPlanSpecification(filter, specificationConfig), specificationConfig));
    }

    List<ESGActionPlan> plans = getActionPlanPageFromRepository(specification, page,
        filter.getDealId(), revisionId);

    List<ESGActionPlanDto> plansDto = new ArrayList<>();
    Map<Long, Long> privilegeDealMapESG = getPrivilegeDealMap(plans, AccessRightsStaticSectionEnum.PIPELINE_ESG);
    Map<Long, Long> privilegeCompanyMapESG = getPrivilegeCompanyMap(plans,
        AccessRightsStaticSectionEnum.COMPANY_ESG);
    Map<Long, Long> privilegeDealMapValueCreationPlan = getPrivilegeDealMap(plans,
        AccessRightsStaticSectionEnum.PIPELINE_VALUE_CREATION_PLAN);

    for (ESGActionPlan plan : plans) {
      ESGActionPlanDto dto = companyMapper.esgActionPlanToESGActionPlanDto(plan);
      dto.setPermissionLevel(getPermissionLevel(plan, privilegeCompanyMapESG, privilegeDealMapESG, privilegeDealMapValueCreationPlan));
      plansDto.add(dto);
    }
    Long count = countActionPlans(specification, filter.getDealId(), revisionId);
    return new ResultListWrapper<>(count, plansDto);
  }

  Map<Long, Long> getPrivilegeCompanyMap(List<ESGActionPlan> actionPlans,
      AccessRightsStaticSectionEnum section) {
    Set<OwnedEntity> ownedEntityCompanyRelated = new HashSet<>();
    for (ESGActionPlan actionPlan : actionPlans) {
      if (actionPlan.getCompany() != null) {
        ownedEntityCompanyRelated.add(actionPlan.getCompany());
      }
    }
    Map<Long, Long> privilegeCompanyMap = accessRightsDefaultService.getPrivilegeLevelMapByStaticSection(ownedEntityCompanyRelated,
        section);
    return privilegeCompanyMap;
  }

  Map<Long, Long> getPrivilegeDealMap(List<ESGActionPlan> actionPlans, AccessRightsStaticSectionEnum section) {
    Map<Long, Long> map = new HashMap<>();
    for (ESGActionPlan actionPlan : actionPlans) {
      Company company = actionPlan.getCompany();
      if (company != null && company.getDeals() != null) {
        List<Deal> deals = company.getDeals();
        Long companyDealsPrivilegeLevel = PrivilegeLevelsConstants.NO_ACCESS;
        for (Deal deal : deals) {
          Long dealPrivilege = accessRightsDefaultService.getModuleRelatedDealPrivilegeLevel(deal, sessionBean.getUserId(),
              section);
          companyDealsPrivilegeLevel = Math.max(companyDealsPrivilegeLevel, dealPrivilege);
        }
        map.put(company.getId(), companyDealsPrivilegeLevel);
      }
    }
    return map;
  }

  Long getPermissionLevel(ESGActionPlan actionPlan, Map<Long, Long> privilegeCompanyMap, Map<Long, Long> privilegeDealMapESG,
      Map<Long, Long> privilegeDealMapValueCreationPlan) {

    Long companyPermissionLevel =
        actionPlan.getCompany() != null ? privilegeCompanyMap.getOrDefault(actionPlan.getCompany().getId(),
            PrivilegeLevelsConstants.NO_ACCESS) : PrivilegeLevelsConstants.NO_ACCESS;
    Long dealValueCreationPlanPermissionLevel =
        actionPlan.getCompany() != null ? privilegeDealMapValueCreationPlan.getOrDefault(actionPlan.getCompany().getId(),
            PrivilegeLevelsConstants.NO_ACCESS) : PrivilegeLevelsConstants.NO_ACCESS;

    Long permissionLevel = Math.max(companyPermissionLevel, dealValueCreationPlanPermissionLevel);
    if (actionPlan.getActionPlanCategory().getActionPlanCategoryEnum() == ActionPlanCategoryEnum.ESG) {
      Long dealEsgPermissionLevel =
          actionPlan.getCompany() != null ? privilegeDealMapESG.getOrDefault(actionPlan.getCompany().getId(),
              PrivilegeLevelsConstants.NO_ACCESS) : PrivilegeLevelsConstants.NO_ACCESS;
      permissionLevel = Math.max(permissionLevel, dealEsgPermissionLevel);
    }

    return permissionLevel;
  }

  private List<ESGActionPlan> getActionPlanPageFromRepository(
      Specification<ESGActionPlan> specification,
      PageRequest page, Long dealId,
      Integer revisionId) {
    if (revisionId == null) {
      return actionPlanRepository.findAll(specification, page).getContent();
    } else {
      Deal deal = dealService.findDealFromRepository(dealId, revisionId);
      return actionPlanRepository.findCompanyActionPlanPageAtSpecificRevision(
          deal.getCompany().getId(), page,
          revisionId);
    }
  }

  private Long countActionPlans(Specification<ESGActionPlan> specification,
      Long dealId,
      Integer revisionId) {
    if (revisionId == null) {
      return actionPlanRepository.count(specification);
    } else {
      Deal deal = dealService.findDealFromRepository(dealId, revisionId);

      return actionPlanRepository.countCompanyActionPlansAtSpecificRevision(
          deal.getCompany().getId(),
          revisionId);
    }
  }

  @Override
  public void updateFinding() {
    List<Company> companies = companyRepository.findAll();
    List<ESGActionPlan> actions = new ArrayList<>();
    companies.stream().forEach(company -> {
      AtomicInteger finding = new AtomicInteger(1);
      company.getActionPlans().forEach(actionPlan -> {
        actionPlan.setFinding(finding.getAndIncrement());
        actions.add(actionPlan);
      });
    });
    actionPlanRepository.saveAll(actions);
  }

  @Override
  @Transactional
  public ESGActionPlanDto getEsgActionPlan(Long EsgActionPlanId, Integer revisionNumber)
      throws FundRaisingNotFoundException {
    ESGActionPlan esgActionPlan = findEsgActionPlanFromRepository(EsgActionPlanId, revisionNumber);
    if (esgActionPlan == null) {
      throw new FundRaisingNotFoundException();
    }
    return companyMapper.esgActionPlanToESGActionPlanDto(esgActionPlan);

  }

  private ESGActionPlan findEsgActionPlanFromRepository(Long EsgActionPlanId,
      Integer revisionNumber) {
    ESGActionPlan esgActionPlan;
    if (revisionNumber == null) {
      esgActionPlan = actionPlanRepository.findById(EsgActionPlanId).orElse(null);
    } else {
      esgActionPlan = actionPlanRepository.findRevision(EsgActionPlanId, revisionNumber).get()
          .getEntity();
    }
    return esgActionPlan;
  }

  @Override
  public void deleteActionPlan(Long id) {
    ESGActionPlan actionPlan = actionPlanRepository.findById(id).orElse(null);
    Integer finding = actionPlan.getFinding();
    Long companyId = actionPlan.getCompany().getId();
    actionPlanRepository.deleteById(id);
    updateFinding(finding, companyId);
    auditUtils.activateDealAudit(actionPlan.getCompany());
    if (actionPlan != null) {
      deleteESGActionPlanDynamicLink(actionPlan);
    }
  }

  public void deleteESGActionPlanDynamicLink(ESGActionPlan esgActionPlan) {
    Company company = esgActionPlan.getCompany();
    List<AfricinvestEntity> responsables = esgActionPlan.getResponsiblesIdentities();
    List<Long> reponsablesIds = responsables.stream().map(res -> res.getId()).toList();
    List<AfricinvestEntitySummary> summaries = africinvestEntitySummaryRepository.findAllByIdIn(reponsablesIds);
    for (AfricinvestEntitySummary summary : summaries) {
      deleteDynamicLinks(company, summary, esgActionPlan.getActionPlanCategory().getActionPlanCategoryEnum());
    }
  }

  private void deleteDynamicLinks(Company company, AfricinvestEntitySummary summary, ActionPlanCategoryEnum actionPlanCategoryEnum) {
    String linkSubType = LinkTypeEnum.ESG_ACTION_RESPONSIBLE.getLabelKey();
    if (actionPlanCategoryEnum.equals(ActionPlanCategoryEnum.OTHER)) {
      linkSubType = LinkTypeEnum.VALUE_CREATION_ACTION_RESPONSIBLE.getLabelKey();
    }
    if (company != null && summary != null) {
      if (summary.getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        iContactDynamicLinkService.deleteDealContactDynamicLinks(company, summary, linkSubType);
      }
    }
  }

  void updateFinding(Integer finding, Long companyId) {
    List<ESGActionPlan> actionPlans = new ArrayList<>();
    actionPlanRepository.findByCompany_IdAndFindingGreaterThan(companyId, finding)
        .forEach(actionPlan -> {
          actionPlan.setFinding(actionPlan.getFinding() - 1);
          actionPlans.add(actionPlan);
        });
    actionPlanRepository.saveAll(actionPlans);
  }

  @Override
  @Transactional
  public ResultListWrapper<ESGActionPlanDto> getFilteredESGActionPlan(ESGActionPlanFilterDto filter,
      int pageNumber,
      int itemPerPage) {
    List<Long> locationFilter = specificationUtilsService.getSectorFilter(filter.getCountries());
    ResultListWrapper<ESGActionPlan> actions = actionPlanRepository.findESGActionPlanCustomFilter(
        filter.getCompanies(), filter.getFunds(), filter.getSeverityList(),
        filter.getCompletionIndicatorList(),
        locationFilter, PageRequest.of(pageNumber - 1, itemPerPage));
    List<ESGActionPlanDto> actionsDto = new ArrayList<>();
    for (ESGActionPlan action : actions.getResults()) {
      actionsDto.add(companyMapper.esgActionPlanToESGActionPlanDto(action));
    }
    return new ResultListWrapper<>(actions.getCount(), actionsDto);
  }

  @Override
  @Transactional
  public ESGActionPlanParametersDto getActionPlanParameters() {
    ESGActionPlanParametersDto param = new ESGActionPlanParametersDto();
    param.setCompletionIndicatorList(parameterService.getCompletionIndicator());
    param.setSeverityList(parameterTypesService.getCollectionByType(ParameterTypeEnum.SEVERITY_ESG_AP));
    param.setCountries(regionService.getAllRegions());
    param.setActionPlanCategories(parameterService.getActionPlanCategories());
    return param;
  }

  @Override
  public List<ActionPlanStatDto> getActionPlanStat(ESGActionPlanReportingFilterDto filter)
      throws ParseException {
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    List<ActionPlanStatDto> result = new ArrayList<>();
    Calendar calendar = Calendar.getInstance();
    calendar.setTime(formatter.parse(filter.getStartDate()));
    int startDateYear = calendar.get(Calendar.YEAR);
    if (formatter.parse(filter.getStartDate()).compareTo(formatter.parse(filter.getEndDate()))
        <= 0) {
      addQuarter(startDateYear - ADJUSTMENT_YEAR, filter, result);
      DateFormat df = new SimpleDateFormat("dd-MM-yy");
      System.out.println(result + "  ->  result");
      System.out.println(result.size() + "  ->  resultSize");
      System.out.println(startDateYear + "  ->  startDateYear");
      System.out.println(formatter.parse(filter.getStartDate()) + "  ->  startDate");
      System.out.println(formatter.parse(filter.getEndDate()) + "  ->  endDate");
      if (!result.isEmpty()) {
        result.get(0).setQuarter(result.get(0).getQuarter() + "(From "
            + df.format(formatter.parse(filter.getStartDate())) + ")");
        result.get(result.size() - 1).setQuarter(result.get(result.size() - 1).getQuarter() + "(To "
            + df.format(formatter.parse(filter.getEndDate())) + ")");
      }
    }
    return result;
  }

  private List<ActionPlanStatDto> addQuarter(Integer year, ESGActionPlanReportingFilterDto filter,
      List<ActionPlanStatDto> result) throws ParseException {
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    Calendar calendar1 = Calendar.getInstance();
    calendar1.set(year + ADJUSTMENT_YEAR, 0, 1, 0, 0, 0);
    Calendar calendar2 = Calendar.getInstance();
    calendar2.set(year + ADJUSTMENT_YEAR, 2, 31, 0, 0, 0);
    Calendar calendar3 = Calendar.getInstance();
    calendar3.set(year + ADJUSTMENT_YEAR, 3, 1, 0, 0, 0);
    Calendar calendar4 = Calendar.getInstance();
    calendar4.set(year + ADJUSTMENT_YEAR, 5, 30, 0, 0, 0);
    Calendar calendar5 = Calendar.getInstance();
    calendar5.set(year + ADJUSTMENT_YEAR, 6, 1, 0, 0, 0);
    Calendar calendar6 = Calendar.getInstance();
    calendar6.set(year + ADJUSTMENT_YEAR, 8, 30, 0, 0, 0);
    Calendar calendar7 = Calendar.getInstance();
    calendar7.set(year + ADJUSTMENT_YEAR, 9, 1, 0, 0, 0);
    Calendar calendar8 = Calendar.getInstance();
    calendar8.set(year + ADJUSTMENT_YEAR, 11, 31, 0, 0, 0);

    YearQuarter firstQuarter = new YearQuarter(year, 1, calendar1.getTime(), calendar2.getTime());
    YearQuarter secondQuarter = new YearQuarter(year, 2, calendar3.getTime(), calendar4.getTime());
    YearQuarter thirdQuarter = new YearQuarter(year, 3, calendar5.getTime(), calendar6.getTime());
    YearQuarter fourthQuarter = new YearQuarter(year, 4, calendar7.getTime(), calendar8.getTime());
    Calendar startDateYear = Calendar.getInstance();
    startDateYear.setTime(formatter.parse(filter.getStartDate()));
    Calendar endDateYear = Calendar.getInstance();
    endDateYear.setTime(formatter.parse(filter.getEndDate()));
    if (addFirstQuarterActionPlanStatDto(year, filter, result, formatter, firstQuarter,
        startDateYear, endDateYear)) {
      return result;
    }
    if (addSecondQuarterActionPlanStatDto(year, filter, result, formatter, secondQuarter, endDateYear)) {
      return result;
    }
    if (addThirdQuarterActionPlanStatDto(year, filter, result, formatter, thirdQuarter, endDateYear)) {
      return result;
    }
    addFourthQuarterActionPlanStatDto(year, filter, result, formatter, fourthQuarter, endDateYear);
    return result;
  }

  public boolean addFourthQuarterActionPlanStatDto(Integer year, ESGActionPlanReportingFilterDto filter, List<ActionPlanStatDto> result,
      SimpleDateFormat formatter, YearQuarter fourthQuarter, Calendar endDateYear) throws ParseException {
    if (inQuarter(formatter.parse(filter.getEndDate()), fourthQuarter)) {
      if (formatter.parse(filter.getStartDate()).compareTo(fourthQuarter.getEnd()) <= 0) {
        result.add(getQuarter(fourthQuarter, year, filter));
      }
      if (endDateYear.get(Calendar.YEAR) == year + ADJUSTMENT_YEAR) {
        return true;
      }
    } else {
      if (formatter.parse(filter.getStartDate()).compareTo(fourthQuarter.getEnd()) <= 0) {
        result.add(getQuarter(fourthQuarter, year, filter));
        addQuarter(year + 1, filter, result);
      }
    }
    return false;
  }

  public boolean addThirdQuarterActionPlanStatDto(Integer year, ESGActionPlanReportingFilterDto filter, List<ActionPlanStatDto> result,
      SimpleDateFormat formatter, YearQuarter thirdQuarter, Calendar endDateYear) throws ParseException {
    if (inQuarter(formatter.parse(filter.getEndDate()), thirdQuarter)) {
      if (formatter.parse(filter.getStartDate()).compareTo(thirdQuarter.getEnd()) <= 0) {
        result.add(getQuarter(thirdQuarter, year, filter));
      }
      if (endDateYear.get(Calendar.YEAR) == year + 1900) {
        return true;
      }
    } else {
      if (formatter.parse(filter.getStartDate()).compareTo(thirdQuarter.getEnd()) <= 0) {
        result.add(getQuarter(thirdQuarter, year, filter));
      }
    }
    return false;
  }

  public boolean addSecondQuarterActionPlanStatDto(Integer year, ESGActionPlanReportingFilterDto filter, List<ActionPlanStatDto> result,
      SimpleDateFormat formatter, YearQuarter secondQuarter, Calendar endDateYear) throws ParseException {
    if (inQuarter(formatter.parse(filter.getEndDate()), secondQuarter)) {
      if (formatter.parse(filter.getStartDate()).compareTo(secondQuarter.getEnd()) <= 0) {
        result.add(getQuarter(secondQuarter, year, filter));
      }
      if (endDateYear.get(Calendar.YEAR) == year + 1900) {
        return true;
      }
    } else {
      if (formatter.parse(filter.getStartDate()).compareTo(secondQuarter.getEnd()) <= 0) {
        result.add(getQuarter(secondQuarter, year, filter));
      }
    }
    return false;
  }

  public boolean addFirstQuarterActionPlanStatDto(Integer year, ESGActionPlanReportingFilterDto filter,
      List<ActionPlanStatDto> result, SimpleDateFormat formatter, YearQuarter firstQuarter, Calendar startDateYear, Calendar endDateYear)
      throws ParseException {
    if (inQuarter(formatter.parse(filter.getStartDate()), firstQuarter)
        && (inQuarter(formatter.parse(filter.getEndDate()), firstQuarter))) {
      result.add(getQuarter(firstQuarter, year, filter));
      return true;
    } else {
      if (startDateYear.get(Calendar.YEAR) == year + ADJUSTMENT_YEAR) {
        if (formatter.parse(filter.getStartDate()).compareTo(firstQuarter.getEnd()) <= 0) {
          result.add(getQuarter(firstQuarter, year, filter));
        }
      } else {
        if (formatter.parse(filter.getStartDate()).compareTo(firstQuarter.getEnd()) <= 0) {
          result.add(getQuarter(firstQuarter, year, filter));
          if ((endDateYear.get(Calendar.YEAR) == year + ADJUSTMENT_YEAR)
              && (inQuarter(formatter.parse(filter.getEndDate()), firstQuarter))) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private boolean inQuarter(Date date, YearQuarter quarter) {
    return (quarter.getStart().compareTo(date) * date.compareTo(quarter.getEnd())) >= 0;
  }

  private ActionPlanStatDto getQuarter(YearQuarter quarter, int year,
      ESGActionPlanReportingFilterDto filter)
      throws ParseException {
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    Integer cumulativePlanifiedAction;
    Integer planifiedActions;
    Integer totalPlanifiedAction;
    Integer quarterYear = year + ADJUSTMENT_YEAR;
    ActionPlanQuarterStats result;
    if (filter.getCompanies().isEmpty()) {
      result = getActionPlanQuarterStats(quarter, filter, formatter);
    } else {
      result = getActionPlanQuarterStatsByCompanies(quarter, filter, formatter);
    }
    cumulativePlanifiedAction = result.cumulativeRemainingAction() + result.cumulativeClosedAction();
    planifiedActions = result.remainingActions() + result.closedActions();
    totalPlanifiedAction = result.totalRemainingAction() + result.totalClosedAction();
    return new ActionPlanStatDto("Q" + quarter.getIndex() + "-" + quarterYear, result.closedActions(),
        planifiedActions,
        result.remainingActions(),
        totalPlanifiedAction != 0 ? (100 * cumulativePlanifiedAction) / totalPlanifiedAction : 0,
        result.totalClosedAction() != 0 ? (100 * result.cumulativeClosedAction()) / totalPlanifiedAction : 0);
  }

  private ActionPlanQuarterStats getActionPlanQuarterStats(YearQuarter quarter, ESGActionPlanReportingFilterDto filter,
      SimpleDateFormat formatter) throws ParseException {
    Integer remainingActions;
    Integer closedActions;
    Integer cumulativeClosedAction;
    ActionPlanQuarterStats result;
    Integer cumulativeRemainingAction;
    Integer totalRemainingAction;
    Integer totalClosedAction;
    cumulativeRemainingAction = actionPlanRepository
        .countRemainingActionPlans(formatter.parse(filter.getStartDate()),
            inQuarter(formatter.parse(filter.getEndDate()), quarter)
                ? formatter.parse(filter.getEndDate())
                : quarter.getEnd());
    cumulativeClosedAction = actionPlanRepository.countClosedActionPlans(
        formatter.parse(filter.getStartDate()),
        inQuarter(formatter.parse(filter.getEndDate()), quarter) ? formatter.parse(
            filter.getEndDate())
            : quarter.getEnd());
    closedActions = actionPlanRepository.countClosedActionPlans(
        inQuarter(formatter.parse(filter.getStartDate()), quarter) ? formatter.parse(
            filter.getStartDate())
            : quarter.getStart(),
        inQuarter(formatter.parse(filter.getEndDate()), quarter) ? formatter.parse(
            filter.getEndDate())
            : quarter.getEnd());
    remainingActions = actionPlanRepository.countRemainingActionPlans(
        inQuarter(formatter.parse(filter.getStartDate()), quarter) ? formatter.parse(
            filter.getStartDate())
            : quarter.getStart(),
        inQuarter(formatter.parse(filter.getEndDate()), quarter) ? formatter.parse(
            filter.getEndDate())
            : quarter.getEnd());
    totalRemainingAction = actionPlanRepository.countRemainingActionPlans(
        formatter.parse(filter.getStartDate()), formatter.parse(filter.getEndDate()));
    totalClosedAction = actionPlanRepository.countClosedActionPlans(
        formatter.parse(filter.getStartDate()),
        formatter.parse(filter.getEndDate()));
    result = new ActionPlanQuarterStats(cumulativeRemainingAction, cumulativeClosedAction, closedActions, remainingActions,
        totalRemainingAction,
        totalClosedAction);
    return result;
  }

  private ActionPlanQuarterStats getActionPlanQuarterStatsByCompanies(YearQuarter quarter, ESGActionPlanReportingFilterDto filter,
      SimpleDateFormat formatter) throws ParseException {
    Integer cumulativeRemainingAction;
    Integer totalClosedAction;
    ActionPlanQuarterStats result;
    Integer closedActions;
    Integer cumulativeClosedAction;
    Integer remainingActions;
    Integer totalRemainingAction;
    cumulativeRemainingAction = actionPlanRepository
        .countRemainingActionPlans(formatter.parse(filter.getStartDate()),
            inQuarter(formatter.parse(filter.getEndDate()), quarter)
                ? formatter.parse(filter.getEndDate())
                : quarter.getEnd(),
            filter.getCompanies());
    cumulativeClosedAction = actionPlanRepository.countClosedActionPlans(
        formatter.parse(filter.getStartDate()),
        inQuarter(formatter.parse(filter.getEndDate()), quarter) ? formatter.parse(
            filter.getEndDate())
            : quarter.getEnd(),
        filter.getCompanies());
    closedActions = actionPlanRepository.countClosedActionPlans(
        inQuarter(formatter.parse(filter.getStartDate()), quarter) ? formatter.parse(
            filter.getStartDate())
            : quarter.getStart(),
        inQuarter(formatter.parse(filter.getEndDate()), quarter) ? formatter.parse(
            filter.getEndDate())
            : quarter.getEnd(),
        filter.getCompanies());
    remainingActions = actionPlanRepository.countRemainingActionPlans(
        inQuarter(formatter.parse(filter.getStartDate()), quarter) ? formatter.parse(
            filter.getStartDate())
            : quarter.getStart(),
        inQuarter(formatter.parse(filter.getEndDate()), quarter) ? formatter.parse(
            filter.getEndDate())
            : quarter.getEnd(),
        filter.getCompanies());
    totalRemainingAction = actionPlanRepository.countRemainingActionPlans(
        formatter.parse(filter.getStartDate()), formatter.parse(filter.getEndDate()),
        filter.getCompanies());
    totalClosedAction = actionPlanRepository.countClosedActionPlans(
        formatter.parse(filter.getStartDate()),
        formatter.parse(filter.getEndDate()), filter.getCompanies());
    result = new ActionPlanQuarterStats(cumulativeRemainingAction, cumulativeClosedAction, closedActions, remainingActions,
        totalRemainingAction,
        totalClosedAction);
    return result;
  }

  private record ActionPlanQuarterStats(Integer cumulativeRemainingAction, Integer cumulativeClosedAction, Integer closedActions,
                                        Integer remainingActions, Integer totalRemainingAction, Integer totalClosedAction) {

  }
}
