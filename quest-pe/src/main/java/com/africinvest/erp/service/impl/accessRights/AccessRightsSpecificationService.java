package com.africinvest.erp.service.impl.accessRights;

import static com.africinvest.utils.constants.DocumentModuleSectionConstants.*;

import com.africinvest.app.AccessRightsFilterSpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.accessRights.DefaultPermissionType;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.domain.formBuilder.CustomField;
import com.africinvest.erp.domain.formBuilder.CustomFieldValue;
import com.africinvest.erp.domain.formBuilder.SingularValue;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ChecklistData;
import com.africinvest.erp.dto.deal.DealFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.document.DocumentSourceInfo;
import com.africinvest.erp.dto.document.DocumentSourceNameDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.repository.accessRights.specifications.*;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.crm.KycContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.formBuilder.SubmittedFormRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.KYCInvestorRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.specification.DealSpecification;
import com.africinvest.erp.repository.specification.InPortfolioDealSpecification;
import com.africinvest.erp.repository.workflow.ChecklistDataRepository;
import com.africinvest.erp.service.Deal.IDealService;
import com.africinvest.erp.service.Fund.IPortfolioSpecificationProvider;
import com.africinvest.erp.service.accessRights.IAccessRightsDefaultService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.utils.constants.DocumentSections;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccessRightsSpecificationService implements IAccessRightsSpecificationService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IAccessRightsDefaultService accessRightsDefaultService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final SessionBean sessionBean;
  @Lazy
  private final IDealService dealService;
  @Lazy
  private final IPortfolioSpecificationProvider portfolioSpecificationProvider;
  private final CompanyRepository companyRepository;
  private final ContactRepository contactRepository;
  private final FundRepository fundRepository;
  private final DealRepository dealRepository;
  private final InvestorRepository investorRepository;
  private final DocumentSourceRepository documentSourceRepository;
  private final EntityManager entityManager;
  private final SubmittedFormRepository submittedFormRepository;
  private final KycContactRepository kycContactRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final KYCInvestorRepository kYCInvestorRepository;
  private final AIUserRepository aiUserRepository;


  @Override
  public AccessRightsDealSpecification getDealSpecification(Long level) {
    return new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.PIPELINE, level),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), level, AccessRightsModuleEnum.PIPELINE));

  }

  @Override
  public AccessRightsFundSpecification getFundSpecification(Long level) {
    return new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.FUND, level),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), level, AccessRightsModuleEnum.FUND));
  }

  @Override
  public AccessRightsContactSpecification getContactSpecification(Long level) {
    return new AccessRightsContactSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(), AccessRightsModuleEnum.CONTACT, level),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), level, AccessRightsModuleEnum.CONTACT));
  }

  @Override
  public AccessRightsCompanySpecification getCompaniesSpecification(Long level) {
    return new AccessRightsCompanySpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(), AccessRightsModuleEnum.COMPANY, level),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), level, AccessRightsModuleEnum.COMPANY));
  }

  @Override
  public AccessRightsInvestorSpecification getInvestorSpecification(Long level) {
    return new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(), AccessRightsModuleEnum.INVESTOR, level),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), level, AccessRightsModuleEnum.INVESTOR));
  }

  @Override
  public AccessRightsInvestorVehicleSpecification getInvestorVehicleSpecification(Long level) {
    return new AccessRightsInvestorVehicleSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(), AccessRightsModuleEnum.VEHICLE, level),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), level, AccessRightsModuleEnum.VEHICLE));
  }

  @Override
  public AccessRightsAfricinvestEntitySummarySpecification getAfricinvestEntitySummarySpecification(List<AfricinvestEntityEnumType> types) {
    if (sessionBean.getUser() == null) {
      return new AccessRightsAfricinvestEntitySummarySpecification();
    }
    DealSpecification dealSpecification = dealService.getDealSpecification(new DealFilterDto(), "all", "false");
    InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
        new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());
    AccessRightsDealSpecification accessRightsDealSpecification = getDealSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    AccessRightsFundSpecification accessRightsFundSpecification = getFundSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    AccessRightsContactSpecification accessRightsContactSpecification = getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    AccessRightsCompanySpecification accessRightsCompanySpecification = getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    AccessRightsInvestorSpecification accessRightsInvestorSpecification = getInvestorSpecification(PrivilegeLevelsConstants.LIST_ACCESS);
    AccessRightsFundRaisingSpecification accessRightsFundRaisingSpecification = getFundraisingSpecification();
    return new AccessRightsAfricinvestEntitySummarySpecification(types, dealSpecification, inPortfolioDealSpecification,
        accessRightsDealSpecification, accessRightsFundSpecification, accessRightsContactSpecification, accessRightsCompanySpecification,
        accessRightsInvestorSpecification, accessRightsFundRaisingSpecification);
  }


  @Override
  public AccessRightsAfricinvestEntitySummaryAlertRelatedSpecification getAfricinvestEntitySummaryAlertedRelatedSpecification() {
    AIUser user = sessionBean.getUser();
    DealSpecification dealSpecification = dealService.getDealSpecification(new DealFilterDto(), "all", "false");
    InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
        new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());

    AccessRightsInvestorSpecification accessRightsInvestorSpecification = new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForEdit(user.getId(),
            AccessRightsStaticSectionEnum.INVESTOR_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(user.getId(),
            AccessRightsStaticSectionEnum.INVESTOR_ALERTS));

    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(user,
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(AccessRightsStaticSectionEnum.FUND_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(user.getId(),
            AccessRightsStaticSectionEnum.FUND_ALERTS));

    AccessRightsContactSpecification accessRightsContactSpecification = new AccessRightsContactSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForEdit(user.getId(),
            AccessRightsStaticSectionEnum.CONTACT_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(user.getId(),
            AccessRightsStaticSectionEnum.CONTACT_ALERTS));

    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(user,
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(AccessRightsStaticSectionEnum.PIPELINE_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(user.getId(),
            AccessRightsStaticSectionEnum.PIPELINE_ALERTS));

    return new AccessRightsAfricinvestEntitySummaryAlertRelatedSpecification(dealSpecification, inPortfolioDealSpecification,
        accessRightsDealSpecification, accessRightsFundSpecification, accessRightsContactSpecification, accessRightsInvestorSpecification);
  }

  @Override
  public AccessRightsInvestorSpecification getInvestorSpecification() {
    return new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(), AccessRightsModuleEnum.INVESTOR,
            PrivilegeLevelsConstants.LIST_ACCESS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), PrivilegeLevelsConstants.LIST_ACCESS,
            AccessRightsModuleEnum.INVESTOR));
  }

  @Override
  public AccessRightsLoanSpecification getLoanSpecifications() {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_LOANS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_LOANS));

    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT));

    AccessRightsLoanSpecification accessRightsLoanSpecification = new AccessRightsLoanSpecification(accessRightsDealSpecification,
        accessRightsFundSpecification);
    return accessRightsLoanSpecification;
  }

  @Override
  public AccessRightsValuationSpecification getFundValuationSpecification() {
    return new AccessRightsValuationSpecification(new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_VALUATION),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_VALUATION)));
  }

  @Override
  public AccessRightsCashflowSpecification getPortfolioValuationSpecification() {
    DealSpecification dealSpecification = dealService.getDealSpecification(new DealFilterDto(), "all", "false");
    InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
        new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_VALUATION),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_VALUATION));
    return new AccessRightsCashflowSpecification(null, accessRightsDealSpecification, dealSpecification, inPortfolioDealSpecification);
  }

  @Override
  public AccessRightsBankAcountSpecification getBankAccountSpecification() {
    AccessRightsInvestorSpecification accessRightsInvestorSpecification = new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_BANK_ACCOUNT),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_BANK_ACCOUNT));

    AccessRightsInvestorVehicleSpecification accessRightsInvestorVehicleSpecification = new AccessRightsInvestorVehicleSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_BANK_ACCOUNT),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_BANK_ACCOUNT));

    return new AccessRightsBankAcountSpecification(accessRightsInvestorSpecification, accessRightsInvestorVehicleSpecification);
  }


  @Override
  public AccessRightsCommitteeFollowUpSpecification getCommitteeFollowUpSpecification() {
    List<DefaultPermissionType> permissionType = accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
        AccessRightsStaticSectionEnum.COMMITTEE_FOLLOW_UP);

    Set<Long> permittedEntities = accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(
        sessionBean.getUserId(), AccessRightsStaticSectionEnum.PIPELINE_COMMITTEE);

    AccessRightsCompanySpecification accessRightsCompanySpecification = new AccessRightsCompanySpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.COMPANY_COMMITTEE),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.COMPANY_COMMITTEE));

    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_COMMITTEE),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_COMMITTEE));

    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_COMMITTEE),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_COMMITTEE));

    DealSpecification dealSpecification = dealService.getDealSpecification(new DealFilterDto(), "all", "false");
    InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
        new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());

    return new AccessRightsCommitteeFollowUpSpecification(permissionType, permittedEntities, accessRightsCompanySpecification,
        accessRightsFundSpecification, accessRightsDealSpecification, dealSpecification, inPortfolioDealSpecification);
  }

  @Override
  public AccessRightsFundRaisingSpecification getFundraisingSpecification() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES));

    AccessRightsInvestorSpecification accessRightsInvestorSpecification = new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_FUND_RAISING),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_FUND_RAISING));

    return new AccessRightsFundRaisingSpecification(accessRightsFundSpecification, accessRightsInvestorSpecification);
  }

  @Override
  public AccessRightsEventSpecification getEventSpecification() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES));
    AccessRightsEventSpecification accessRightsEventSpecification = new AccessRightsEventSpecification(accessRightsFundSpecification);
    return accessRightsEventSpecification;
  }

  @Override
  public AccessRightsReceivableSpecification getReceivableSpecification() {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_ALERTS));

    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT));

    AccessRightsReceivableSpecification accessRightsReceivableSpecification = new AccessRightsReceivableSpecification(
        accessRightsDealSpecification, dealService.getDealSpecification(new DealFilterDto(), "all", "false"),
        portfolioSpecificationProvider.getInPortfolioDealSpecification(new DealPortfolioFilterDto(), "false", "all",
            new SpecificationConfig()), accessRightsFundSpecification);
    return accessRightsReceivableSpecification;
  }

  @Override
  public AccessRightsCommitteeMeetingSpecification getCommitteeMeetingSpecification() {
    AccessRightsCommitteeMeetingSpecification accessRightsCommitteeMeetingSpecification = new AccessRightsCommitteeMeetingSpecification(
        sessionBean.getUser(),
        accessRightsDefaultService.getPermissionType(AccessRightsModuleEnum.COMMITTEE, PrivilegeLevelsConstants.LIST_ACCESS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(), 1l, AccessRightsModuleEnum.COMMITTEE));
    return accessRightsCommitteeMeetingSpecification;
  }

  @Override
  public AccessRightsCashflowSpecification getCashflowSpecification() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT));

    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW));

    AccessRightsCashflowSpecification accessRightsCashflowSpecification = new AccessRightsCashflowSpecification(
        accessRightsFundSpecification, accessRightsDealSpecification, dealService.getDealSpecification(new DealFilterDto(), "all", "false"),
        portfolioSpecificationProvider.getInPortfolioDealSpecification(new DealPortfolioFilterDto(), "false", "all",
            new SpecificationConfig()));

    return accessRightsCashflowSpecification;
  }

  @Override
  public AccessRightsFeesSpecification getFeesSpecification() {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_FEES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_FEES));

    return new AccessRightsFeesSpecification(accessRightsDealSpecification);
  }

  public AccessRightsAlertSpecification getAlertSpecification() {
    AccessRightsCompanySpecification accessRightsCompanySpecification = new AccessRightsCompanySpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.COMPANY_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.COMPANY_ALERTS));

    AccessRightsInvestorSpecification accessRightsInvestorSpecification = new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_ALERTS));

    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_ALERTS));

    AccessRightsContactSpecification accessRightsContactSpecification = new AccessRightsContactSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.CONTACT_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.CONTACT_ALERTS));

    DealSpecification dealSpecification = dealService.getDealSpecification(new DealFilterDto(), "all", "false");
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_ALERTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_ALERTS));

    InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
        new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());

    AccessRightsAlertSpecification accessRightsAlertSpecification = new AccessRightsAlertSpecification(dealSpecification,
        inPortfolioDealSpecification, accessRightsDealSpecification, accessRightsFundSpecification, accessRightsCompanySpecification,
        accessRightsInvestorSpecification, accessRightsContactSpecification);
    return accessRightsAlertSpecification;
  }

  public AccessRightsActivitySpecification getActivityDocumentsRelatedAccessRightsSpecification() {
    Set<Long> internalPermittedOwnerIds = accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(),
        AccessRightsModuleEnum.ACTIVITY, PrivilegeLevelsConstants.LIST_ACCESS);
    Set<Long> internalEntityIds = accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(),
        PrivilegeLevelsConstants.LIST_ACCESS,
        AccessRightsModuleEnum.ACTIVITY);
    AccessRightsActivitySpecification accessRightsActivitySpecification = new AccessRightsActivitySpecification(internalPermittedOwnerIds,
        internalEntityIds);
    return accessRightsActivitySpecification;
  }

  @Override
  public AccessRightsActivitySpecification getActivityAccessRightsSpecification(boolean getNoExternalNoRelatedToActivities) {
    Set<Long> internalPermittedOwnerIds = accessRightsDefaultService.getPermittedEntitiesOwnersIds(sessionBean.getUserId(),
        AccessRightsModuleEnum.ACTIVITY, PrivilegeLevelsConstants.LIST_ACCESS);
    Set<Long> internalEntityIds = accessRightsSharingRuleService.getEntityIdsUserCanAccess(sessionBean.getUserId(),
        PrivilegeLevelsConstants.LIST_ACCESS,
        AccessRightsModuleEnum.ACTIVITY);

    AccessRightsInvestorSpecification accessRightsInvestorSpecification = new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.INVESTOR_ACTIVITIES));

    AccessRightsInvestorVehicleSpecification accessRightsInvestorVehicleSpecification = new AccessRightsInvestorVehicleSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.VEHICLE_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.VEHICLE_ACTIVITIES));

    AccessRightsCompanySpecification accessRightsCompanySpecification = new AccessRightsCompanySpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.COMPANY_PROFILE),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.COMPANY_PROFILE));

    AccessRightsContactSpecification accessRightsContactSpecification = new AccessRightsContactSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.CONTACT_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.CONTACT_ACTIVITIES));

    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES));

    AccessRightsActivitySpecification accessRightsActivitySpecification = new AccessRightsActivitySpecification(internalPermittedOwnerIds,
        internalEntityIds, getNoExternalNoRelatedToActivities, accessRightsCompanySpecification, accessRightsContactSpecification,
        accessRightsInvestorSpecification, accessRightsInvestorVehicleSpecification, accessRightsFundSpecification);
    return accessRightsActivitySpecification;
  }

  @Override
  public AccessRightsInstrumentsSpecification getInstrumentSpecification() {
    DealSpecification dealSpecification = dealService.getDealSpecification(new DealFilterDto(), "all", "false");
    InPortfolioDealSpecification inPortfolioDealSpecification = portfolioSpecificationProvider.getInPortfolioDealSpecification(
        new DealPortfolioFilterDto(), "false", "all", new SpecificationConfig());
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_INSTRUMENTS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_INSTRUMENTS));
    return new AccessRightsInstrumentsSpecification(accessRightsDealSpecification, dealSpecification, inPortfolioDealSpecification);
  }

  @Override
  public AccessRightsFundSpecification getAccessRightsFundSpecificationWithPortfolioManagementEditPermission() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_FUND_RAISING_AND_ACTIVITIES));
    return accessRightsFundSpecification;
  }

  public AccessRightsFundSpecification getAccessRightsFundSpecificationWithInvestorEditPermission() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.FUND_INVESTORS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_INVESTORS));
    return accessRightsFundSpecification;
  }

  @Override
  public AccessRightsPostSpecification getPostSpecification() {
    AccessRightsPostSpecification postSpecification = new AccessRightsPostSpecification(sessionBean.getUserId());
    return postSpecification;
  }

  @Override
  public AccessRightsCapitalCallSpecification getCapitalCallSpecification() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_INVESTORS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_INVESTORS));
    return new AccessRightsCapitalCallSpecification(accessRightsFundSpecification);
  }
  @Override
  public AccessRightsSubFundSpecification getSubFundSpecification() {
    AccessRightsFundSpecification accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
            accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.FUND_INVESTORS),
            accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUser().getId(),
                    AccessRightsStaticSectionEnum.FUND_INVESTORS));
    return new AccessRightsSubFundSpecification(accessRightsFundSpecification);
  }

  /**
   * Builds an AccessRightsDocumentSpecification based on the given filter.
   * Extracts the document source info from the filter and processes access rights for that source.
   */
  @Override
  public AccessRightsDocumentSpecification getDocumentSpecification(DocumentsFilterDto filter) {
    DocumentSourceInfo documentSourceInfo = extractDocumentSourceInfo(filter);
    return processAccessRightsSpecifications(filter, documentSourceInfo);
  }


  /** Checks if a module-section is part of the shared (cross-module) sections. */
  private boolean isCrossModulesSection(String module, String section) {
    return Optional.ofNullable(SHARED_SECTIONS.get(module))
        .orElse(Collections.emptyList())
        .contains(section);
  }

  /**
   * Builds access rights specifications for a single document source.
   * Mutates sourceInfo to store dynamic results.
   */
  private AccessRightsDocumentSpecification processAccessRightsSpecifications(DocumentsFilterDto filter, DocumentSourceInfo sourceInfo) {
    AccessRightsDealSpecification accessRightsDealSpecification = null;
    Boolean isGLobal = isGlobalList(filter);
    boolean isCrossModulesSection = isCrossModulesSection(sourceInfo.getModule(), sourceInfo.getSection());
    if (shouldProcessDeal(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {
      if (!isCrossModulesSection) {
        accessRightsDealSpecification = createDealDocumentRightsSpecification(sourceInfo);
        List<Long> dealsIds = executeDealSpecificationForIds(accessRightsDealSpecification);
        List<SubmittedForm> submittedForms = findAllSubmittedFormsByDealIds(dealsIds, sourceInfo.getOriginalSection());
        sourceInfo.setDocIdsRelatedToDynamicSection(this.getCustomDynamicSectionDocsIds(submittedForms));
        List<ChecklistData> checklistDataList = findAllChecklistDataListByDealIds(dealsIds);
        sourceInfo.setDocIdsRelatedToChecklists(this.getChecklistsDocsIds(checklistDataList));
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "DEAL");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("DEAL", targetSection);
          accessRightsDealSpecification = createDealDocumentRightsSpecification(targetSource);
        }

      }
    }

    AccessRightsFundSpecification accessRightsFundSpecification = null;
    if (shouldProcessFund(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {

      if (!isCrossModulesSection) {
        accessRightsFundSpecification = createFundDocumentRightsSpecification(sourceInfo);

        Set<Long> fundsIds = new HashSet<>(executeFundSpecificationForIds(accessRightsFundSpecification));
        List<SubmittedForm> submittedForms = fundRepository.findSubmittedFormsByFundsIds(fundsIds);
        sourceInfo.setDocIdsRelatedToDynamicSection(this.getCustomDynamicSectionDocsIds(submittedForms));
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "FUND");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("FUND", targetSection);
          accessRightsFundSpecification = createFundDocumentRightsSpecification(targetSource);
        }
      }
    }

    AccessRightsCompanySpecification accessRightsCompanySpecification = null;
    if (shouldProcessCompany(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {

      if (!isCrossModulesSection) {
        accessRightsCompanySpecification = createCompanyDocumentsRightsSpecification(sourceInfo);

        Set<Long> companiesIds = new HashSet<>(executeCompanySpecificationForIds(accessRightsCompanySpecification));
        List<SubmittedForm> submittedForms = companyRepository.findSubmittedFormsByCompaniesIds(companiesIds);
        sourceInfo.setDocIdsRelatedToDynamicSection(this.getCustomDynamicSectionDocsIds(submittedForms));
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "COMPANY");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("COMPANY", targetSection);
          accessRightsCompanySpecification = createCompanyDocumentsRightsSpecification(targetSource);
        }
      }

    }

    AccessRightsContactSpecification accessRightsContactDocumentSpecification = null;
    if (shouldProcessContact(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {

      if (!isCrossModulesSection) {
        accessRightsContactDocumentSpecification = createContactDocumentRightsSpecification(sourceInfo);

        Set<Long> contactsIds = new HashSet<>(executeContactSpecificationForIds(accessRightsContactDocumentSpecification));
        List<SubmittedForm> submittedForms = contactRepository.findSubmittedFormsByContactIds(contactsIds);
        submittedForms.addAll(kycContactRepository.findSubmittedFormsByContactIds(contactsIds));
        sourceInfo.setDocIdsRelatedToDynamicSection(this.getCustomDynamicSectionDocsIds(submittedForms));
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "CONTACT");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("CONTACT", targetSection);
          accessRightsContactDocumentSpecification = createContactDocumentRightsSpecification(targetSource);
        }
      }

    }

    AccessRightsInvestorSpecification accessRightsInvestorSpecification = null;
    if (shouldProcessInvestor(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {

      if (!isCrossModulesSection) {
        accessRightsInvestorSpecification = createInvestorDocumentRightsSpcificaction(sourceInfo);

        Set<Long> investorsIds = new HashSet<>(executeInvestorSpecificationForIds(accessRightsInvestorSpecification));
        List<SubmittedForm> submittedForms = investorRepository.findSubmittedFormsByInvestorsIds(investorsIds);
        submittedForms.addAll(kYCInvestorRepository.findSubmittedFormsByInvestorIds(investorsIds));
        sourceInfo.setDocIdsRelatedToDynamicSection(this.getCustomDynamicSectionDocsIds(submittedForms));
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "INVESTOR");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("INVESTOR", targetSection);
          accessRightsInvestorSpecification = createInvestorDocumentRightsSpcificaction(targetSource);
        }
      }

    }

    AccessRightsInvestorVehicleSpecification accessRightsVehicleSpecification = null;
    if (shouldProcessVehicle(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {

      if (!isCrossModulesSection) {
        accessRightsVehicleSpecification = createVehicleDocumentRightsSpecification(sourceInfo);
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "VEHICLE");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("VEHICLE", targetSection);
          accessRightsVehicleSpecification = createVehicleDocumentRightsSpecification(targetSource);
        }
      }
    }

    AccessRightsCommitteeMeetingSpecification accessRightsCommitteeMeetingSpecification = null;
    if (shouldProcessCommittee(filter, isGLobal, sourceInfo.getModule(), sourceInfo.getSection())
        || (isCrossModulesSection && sourceInfo.getModule() != null && sourceInfo.getSection() != null)) {

      if (!isCrossModulesSection) {
        accessRightsCommitteeMeetingSpecification = createCommitteDocumentRightsSpecification(sourceInfo);
      } else {
        String targetSection = getTargetSectionForModule(sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), "COMMITEE");
        if (targetSection != null) {
          DocumentSourceInfo targetSource = new DocumentSourceInfo("COMMITEE", targetSection);
          accessRightsCommitteeMeetingSpecification = createCommitteDocumentRightsSpecification(targetSource);
        }
      }
    }

    AccessRightsActivitySpecification activitySpec = null;
    activitySpec = getActivityDocumentsRelatedAccessRightsSpecification();

    return new AccessRightsDocumentSpecification(dealService.getDealSpecification(new DealFilterDto(), "all", "false"),
        portfolioSpecificationProvider.getInPortfolioDealSpecification(new DealPortfolioFilterDto(), "false", "all",
            new SpecificationConfig()), accessRightsDealSpecification, accessRightsFundSpecification, accessRightsCompanySpecification,
        accessRightsContactDocumentSpecification, accessRightsInvestorSpecification, accessRightsVehicleSpecification,
        sourceInfo.getOriginalModule(), sourceInfo.getOriginalSection(), sourceInfo.getDocIdsRelatedToDynamicSection(),
        sourceInfo.getDocIdsRelatedToChecklists(),
        activitySpec, isCrossModulesSection, entityManager, accessRightsCommitteeMeetingSpecification);
  }

  /** Creates access rights for Investor Vehicle documents. */
  private AccessRightsInvestorVehicleSpecification createVehicleDocumentRightsSpecification(DocumentSourceInfo sourceInfo) {
    AccessRightsInvestorVehicleSpecification accessRightsVehicleSpecification;
    if (VEHICLE_PROFILE_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Investor.PROFILE);
    }

    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    String sectionName = sectionEnum != null ? sectionEnum.name().toString() : sourceInfo.getSection();

    accessRightsVehicleSpecification = new AccessRightsInvestorVehicleSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName));
    return accessRightsVehicleSpecification;
  }

  /** Creates access rights for Committee Meeting documents. */
  private AccessRightsCommitteeMeetingSpecification createCommitteDocumentRightsSpecification(DocumentSourceInfo sourceInfo) {
    AccessRightsCommitteeMeetingSpecification accessRightsCommitteeMeetingSpecification;

    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    String sectionName = sectionEnum != null ? sectionEnum.name().toString() : sourceInfo.getSection();

    accessRightsCommitteeMeetingSpecification = new AccessRightsCommitteeMeetingSpecification(
        sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByDynamicSectionForView(sourceInfo.getModule(), sectionName),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName));

    return accessRightsCommitteeMeetingSpecification;
  }

  /** Creates access rights for Investor documents. */
  private AccessRightsInvestorSpecification createInvestorDocumentRightsSpcificaction(DocumentSourceInfo sourceInfo) {
    AccessRightsInvestorSpecification accessRightsInvestorSpecification;
    if (INVESTOR_PROFILE_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Investor.PROFILE);
    }

    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    String sectionName = sectionEnum != null ? sectionEnum.name().toString() : sourceInfo.getSection();

    accessRightsInvestorSpecification = new AccessRightsInvestorSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName));
    return accessRightsInvestorSpecification;
  }

  /** Creates access rights for Contact documents. */
  private AccessRightsContactSpecification createContactDocumentRightsSpecification(DocumentSourceInfo sourceInfo) {
    AccessRightsContactSpecification accessRightsContactDocumentSpecification;
    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    String sectionName = sectionEnum != null ? sectionEnum.name().toString() : sourceInfo.getSection();

    accessRightsContactDocumentSpecification = new AccessRightsContactSpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName));
    return accessRightsContactDocumentSpecification;
  }

  /** Creates access rights for Company documents. */
  private AccessRightsCompanySpecification createCompanyDocumentsRightsSpecification(DocumentSourceInfo sourceInfo) {
    AccessRightsCompanySpecification accessRightsCompanySpecification;
    if (COMPANY_PROFILE_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Company.PROFILE);
    }

    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    String sectionName = sectionEnum != null ? sectionEnum.name().toString() : sourceInfo.getSection();

    accessRightsCompanySpecification = new AccessRightsCompanySpecification(
        accessRightsDefaultService.getPermittedEntitiesOwnersIdsByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName));
    return accessRightsCompanySpecification;
  }

  /** Creates access rights for Fund documents. */
  private AccessRightsFundSpecification createFundDocumentRightsSpecification(DocumentSourceInfo sourceInfo) {
    AccessRightsFundSpecification accessRightsFundSpecification;
    if (FUND_ACTIVITIES_AND_FUNDRAISING_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Fund.FUND_RAISING_AND_ACTIVITIES);
    }
    if (FUND_MANAGEMENT_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Fund.PORTFOLIO_MANAGEMENT);
    }
    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    String sectionName = sectionEnum != null ? sectionEnum.name().toString() : sourceInfo.getSection();

    accessRightsFundSpecification = new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByDynamicSectionForView(
            sourceInfo.getModule(), sectionName),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
            sourceInfo.getModule(), sectionName));
    return accessRightsFundSpecification;
  }

  /** Creates access rights for Deal documents. */
  private AccessRightsDealSpecification createDealDocumentRightsSpecification(DocumentSourceInfo sourceInfo) {
    AccessRightsDealSpecification accessRightsDealSpecification;
    if (DEAL_PROFILE_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Deal.PROFILE);
    }
    if (DEAL_ESG_STATIC_SUBSECTIONS.contains(sourceInfo.getSection())) {
      sourceInfo.setSection(DocumentSections.Deal.ESG);
    }
    sourceInfo.setModule("PIPELINE");
    AccessRightsStaticSectionEnum sectionEnum = AccessRightsStaticSectionEnum.getStaticAccessRightsSectionByVisibilityKeyAndModule(
        sourceInfo.getSection(), sourceInfo.getModule());
    if (sectionEnum != null) {
      accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
          accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(sectionEnum),
          accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
              sectionEnum));
    } else {
      accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
          accessRightsDefaultService.getDefaultPermissionTypeByDynamicSectionForView(
              sourceInfo.getModule(), sourceInfo.getSection()),
          accessRightsSharingRuleService.getEntityIdsUserCanAccessByDynamicSectionForView(sessionBean.getUserId(),
              sourceInfo.getModule(), sourceInfo.getSection()));
    }
    return accessRightsDealSpecification;
  }

  /** Returns the target section for cross-module mapping, or null if none exists. */
  public String getTargetSectionForModule(String sourceModule, String sourceSection, String targetModule) {
    if (sourceModule == null || sourceSection == null || targetModule == null) {
      return null;
    }
    if (sourceModule.equals(targetModule)) {
      return sourceSection;
    }

    return Optional.ofNullable(CROSS_MODULE_SECTION_MAPPING.get(sourceModule))
        .map(sectionMappings -> sectionMappings.get(sourceSection))
        .orElse(Collections.emptyList())
        .stream()
        .filter(pair -> targetModule.equals(pair.getModuleName()))
        .findFirst()
        .map(DocumentSourceNameDto::getSectionName)
        .orElse(null);
  }

  /** Extracts document source info from filter (supports only first document source). */
  private DocumentSourceInfo extractDocumentSourceInfo(DocumentsFilterDto filter) {
    Long docSourceId = filter.getDocumentSources().isEmpty() ? null : filter.getDocumentSources().get(0);
    DocumentSource documentSource = docSourceId != null ? documentSourceRepository.findBy_Id(docSourceId) : null;

    String documentSourceModule = null;
    String documentSourceSection = null;
    String originalDocumentSourceModule = null;
    String originalDocumentSourceSection = null;

    if (documentSource != null) {
      documentSourceModule = documentSource.getModuleName();
      documentSourceSection = documentSource.getSectionName();
      originalDocumentSourceModule = documentSource.getModuleName();
      originalDocumentSourceSection = documentSource.getSectionName();
    }

    return new DocumentSourceInfo(
        documentSourceModule,
        documentSourceSection,
        originalDocumentSourceModule,
        originalDocumentSourceSection,
        new ArrayList<>(),
        new ArrayList<>()
    );
  }

  private boolean shouldProcessDeal(DocumentsFilterDto filter, boolean isGlobal, String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.DEAL) || isGlobal)
        && module != null && section != null && module.equals("DEAL");
  }

  private boolean shouldProcessFund(DocumentsFilterDto filter, boolean isGlobal, String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.FUND) || isGlobal)
        && module != null && section != null && module.equals("FUND");
  }

  private boolean shouldProcessCompany(DocumentsFilterDto filter, boolean isGlobal,
      String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.COMPANY) || isGlobal)
        && module != null && section != null && module.equals("COMPANY");
  }

  private boolean shouldProcessContact(DocumentsFilterDto filter, boolean isGlobal,
      String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.CONTACT) || isGlobal)
        && module != null && section != null && module.equals("CONTACT");
  }

  private boolean shouldProcessInvestor(DocumentsFilterDto filter, boolean isGlobal,
      String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.INVESTOR) || isGlobal)
        && module != null && section != null && module.equals("INVESTOR");
  }

  private boolean shouldProcessVehicle(DocumentsFilterDto filter, boolean isGlobal,
      String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.VEHICLE) || isGlobal)
        && module != null && section != null && module.equals("VEHICLE");
  }

  private boolean shouldProcessCommittee(DocumentsFilterDto filter, boolean isGlobal,
      String module, String section) {
    return (filter.getLinkedToEnums().contains(DocumentLinkedToEnum.COMMITEE) || isGlobal)
        && module != null && section != null && module.equals("COMMITTEE");
  }

  public List<SubmittedForm> findAllSubmittedFormsByDealIds(List<Long> dealIds, String documentSourceSection) {
    List<SubmittedForm> submittedForms = new ArrayList<>();
    switch (documentSourceSection) {
      case DocumentSections.Deal.PROFILE: {
        submittedForms.addAll(submittedFormRepository.findAllDealProfilesSubmittedFormsByDealsIds(dealIds));
        break;
      }
      case DocumentSections.Deal.STAKEHOLDERS: {
        submittedForms.addAll(submittedFormRepository.findByDealIds(dealIds));
        break;
      }
      case DocumentSections.Deal.SHAREHOLDERS_AND_GOVERNANCE: {
        submittedForms.addAll(submittedFormRepository.findShareholdingSubmittedFormByDealIds(dealIds));
      }
      case DocumentSections.Deal.ESGFIRSTTAP: {
        submittedForms.addAll(submittedFormRepository.findFicheEsgSubmittedFormByDealIds(dealIds));
      }
      default: {
        submittedForms.addAll(submittedFormRepository.findSubmittedFormByDealIds(dealIds));
        break;
      }
    }
    return submittedForms;
  }

  List<ChecklistData> findAllChecklistDataListByDealIds(List<Long> dealIds) {
    List<ChecklistData> checklistDataList = checklistDataRepository.findChecklistsByDealIds(dealIds);
    return checklistDataList;
  }

  private List<Long> executeDealSpecificationForIds(AccessRightsDealSpecification accessRightsDealSpecification) {
    return dealRepository.findAll(accessRightsDealSpecification)
        .stream()
        .map(Deal::getId)
        .collect(Collectors.toList());
  }

  private Set<Long> executeCompanySpecificationForIds(AccessRightsCompanySpecification specification) {
    return executeSpecificationForIds(Company.class, specification::toCustomPredicate);
  }

  private Set<Long> executeContactSpecificationForIds(AccessRightsContactSpecification specification) {
    return executeSpecificationForIds(Contact.class, specification::toCustomPredicate);
  }

  private Set<Long> executeFundSpecificationForIds(AccessRightsFundSpecification specification) {
    return executeSpecificationForIds(Fund.class, specification::toCustomPredicate);
  }

  private Set<Long> executeInvestorSpecificationForIds(AccessRightsInvestorSpecification specification) {
    return executeSpecificationForIds(Investor.class, specification::toCustomPredicate);
  }

  private <T> Set<Long> executeSpecificationForIds(Class<T> entityClass,
      SpecificationFunction<T> specificationFunction) {
    CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
    CriteriaQuery<Long> query = criteriaBuilder.createQuery(Long.class);
    Root<T> root = query.from(entityClass);
    query.select(root.get("id"));
    Predicate predicate = specificationFunction.apply(root, query, criteriaBuilder);
    query.where(predicate);
    List<Long> ids = entityManager.createQuery(query).getResultList();
    return new HashSet<>(ids);
  }

  private List<Long> getCustomDynamicSectionDocsIds(List<SubmittedForm> submittedForms) {
    List<Long> documentIds = new ArrayList<>();
    for (SubmittedForm submittedForm : submittedForms) {
      for (CustomFieldValue customFieldValue : submittedForm.getCustomFieldValues()) {
        CustomField customField = customFieldValue.getCustomField();
        List<SingularValue> values = customFieldValue.getValues();
        if (customField != null && customField.getFieldType() != null && customField.getFieldType() == CustomFieldTypeEnum.file
            && !values.isEmpty()) {
          for (SingularValue singularValue : values) {
            String jsonString = singularValue.getValue();
            if (jsonString != null && !jsonString.isEmpty()) {
              documentIds.addAll(this.extractDocumentIds(jsonString, true));
            }
          }
        }
      }
    }
    return documentIds;
  }

  private List<Long> getChecklistsDocsIds(List<ChecklistData> checklistDataList) {
    List<Long> documentIds = new ArrayList<>();
    for (ChecklistData checklistData : checklistDataList) {
      String jsonString = checklistData.getSubmission();
      if (jsonString != null && !jsonString.isEmpty()) {
        documentIds.addAll(this.extractDocumentIds(jsonString, false));
      }
    }
    return documentIds;
  }

  private List<Long> extractDocumentIds(String jsonString, boolean isCustomFieldRelated) {
    try {
      ObjectMapper objectMapper = new ObjectMapper();
      JsonNode rootNode = objectMapper.readTree(jsonString);
      if (isCustomFieldRelated) {
        List<Long> documentIds = new ArrayList<>();
        for (JsonNode document : rootNode) {
          documentIds.add(document.get("id").asLong());
        }
        return documentIds;
      } else {
        return extractDocumentIds(rootNode);
      }
    } catch (Exception e) {
      logger.error("An error occurred", e);
      return new ArrayList<>();
    }
  }

  public List<Long> extractDocumentIds(JsonNode jsonNode) {
    return StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(jsonNode.fields(), Spliterator.ORDERED),
            false)
        .filter(entry -> entry.getKey().startsWith(UPLOAD_COMPONENT_PREFIX))
        .map(Map.Entry::getValue)
        .filter(JsonNode::isArray)
        .flatMap(arrayNode -> StreamSupport.stream(arrayNode.spliterator(), false))
        .map(documentNode -> documentNode.get("id"))
        .filter(Objects::nonNull)
        .filter(JsonNode::isNumber)
        .map(JsonNode::asLong)
        .collect(Collectors.toList());
  }

  private Boolean isGlobalList(DocumentsFilterDto filter) {
    return !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.COMPANY) &&
        !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.FUND) &&
        !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.DEAL) &&
        !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.CONTACT) &&
        !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.INVESTOR) &&
        !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.ACTIVITY) &&
        !filter.getLinkedToEnums().contains(DocumentLinkedToEnum.VEHICLE);
  }

  public boolean hasAccessToCompany(Long companyId) {
    Specification<Company> specification = getCompaniesSpecification(PrivilegeLevelsConstants.LIST_ACCESS).and(
        new AccessRightsFilterSpecification(companyId));
    return hasAccessRights(companyRepository, specification);
  }

  @Override
  public boolean hasAccessToDealCashflow(Long dealId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_INVESTMENT_CASHFLOW));

    Specification<Deal> specification = accessRightsDealSpecification.and(new AccessRightsFilterSpecification(dealId));
    return hasAccessRights(dealRepository, specification);
  }

  public boolean hasAccessToDealLoanEdit(Long dealId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_LOANS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_LOANS));

    Specification<Deal> specification = accessRightsDealSpecification.and(new AccessRightsFilterSpecification(dealId));
    return hasAccessRights(dealRepository, specification);
  }

  @Override
  public boolean hasAccessToDealValuation(Long dealId) {
    AccessRightsDealSpecification accessRightsDealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(
            AccessRightsStaticSectionEnum.PIPELINE_VALUATION),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_VALUATION));

    Specification<Deal> specification = accessRightsDealSpecification.and(new AccessRightsFilterSpecification(dealId));
    return hasAccessRights(dealRepository, specification);
  }

  public boolean hasAccessToContact(Long contactId) {
    Specification<Contact> specification = getContactSpecification(PrivilegeLevelsConstants.LIST_ACCESS).and(
        new AccessRightsFilterSpecification(contactId));
    return hasAccessRights(contactRepository, specification);
  }

  public boolean hasAccessToFund(Long fundId) {
    Specification<Fund> specification = getFundSpecification(PrivilegeLevelsConstants.LIST_ACCESS).and(
        new AccessRightsFilterSpecification(fundId));
    return hasAccessRights(fundRepository, specification);
  }

  public boolean hasAccessToFundEditPortfolioManagement(Long fundId) {
    Specification<Fund> specification = getFundSpecification(PrivilegeLevelsConstants.LIST_ACCESS).and(
        new AccessRightsFilterSpecification(fundId));
    return hasAccessRights(fundRepository, specification);
  }

  @Override
  public AccessRightsFundSpecification getAccessRightsFundSpecificationWithCapitalCallEditPermission() {
    return new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(AccessRightsStaticSectionEnum.FUND_INVESTORS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_INVESTORS));
  }

  public AccessRightsFundSpecification getAccessRightsFundSpecificationWithLoanEditPermission() {
    return new AccessRightsFundSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForEdit(AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForEdit(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.FUND_PORTFOLIO_MANAGEMENT));
  }

  public boolean hasAccessToFundRelatedToCapitalCall(Long fundId) {
    Specification<Fund> specification = getAccessRightsFundSpecificationWithCapitalCallEditPermission().and(
        new AccessRightsFilterSpecification(fundId));
    return hasAccessRights(fundRepository, specification);
  }

  public boolean hasAccessToFundRelatedToPortfolioLoan(Long fundId) {
    Specification<Fund> specification = getAccessRightsFundSpecificationWithLoanEditPermission().and(
        new AccessRightsFilterSpecification(fundId));
    Specification<Deal> dealSpecification = new AccessRightsDealSpecification(sessionBean.getUser(),
        accessRightsDefaultService.getDefaultPermissionTypeByStaticSectionForView(AccessRightsStaticSectionEnum.PIPELINE_LOANS),
        accessRightsSharingRuleService.getEntityIdsUserCanAccessByStaticSectionForView(sessionBean.getUserId(),
            AccessRightsStaticSectionEnum.PIPELINE_LOANS));
    //TODO: Optimization
    List<Deal> deals = dealRepository.findAll(dealSpecification);
    List<Long> fundIds = deals.stream().filter(
        deal -> deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null && deal.getFirstInvestment()
            .getInvestmentEntity().getId().equals(fundId)).map(deal -> deal.getFirstInvestment().getInvestmentEntity().getId()).collect(
        Collectors.toList());

    return hasAccessRights(fundRepository, specification) || fundIds.size() > 0;
  }

  public boolean hasAccessToInvestor(Long investorId) {
    Specification<Investor> specification = getInvestorSpecification(PrivilegeLevelsConstants.LIST_ACCESS).and(
        new AccessRightsFilterSpecification(investorId));
    return hasAccessRights(investorRepository, specification);
  }

  public <T> boolean hasAccessRights(JpaSpecificationExecutor<T> repository, Specification<T> spec) {
    return repository.count(spec) > 0;
  }

  @Override
  public void assertDealViewAccess(Long dealId) {
    Specification<Deal> specification = getDealSpecification(PrivilegeLevelsConstants.LIST_ACCESS)
        .and(new AccessRightsFilterSpecification(dealId));
    if (!hasAccessRights(dealRepository, specification)) {
      throw new AccessDeniedException("User does not have permission to view this deal.");
    }
  }

  @Override
  public Map<AccessRightsModuleEnum, Set<Long>> getEntityIdsByTypeForUser(Long userId, Long level) {
    Map<AccessRightsModuleEnum, Set<Long>> result = new EnumMap<>(AccessRightsModuleEnum.class);
    AIUser user = aiUserRepository.findById(userId).orElse(null);
    for (AccessRightsModuleEnum module : AccessRightsModuleEnum.values()) {
      Set<Long> sharingRuleIds = accessRightsSharingRuleService.getEntityIdsUserCanAccess(userId, level, module);
      switch (module) {
        case FUND: {
          if (user == null) { result.put(module, sharingRuleIds); break; }
          List<DefaultPermissionType> permTypes = accessRightsDefaultService.getPermissionType(module, level);
          result.put(module, getEntityIds(Fund.class, new AccessRightsFundSpecification(user, permTypes, sharingRuleIds)));
          break;
        }
        case PIPELINE: {
          if (user == null) { result.put(module, sharingRuleIds); break; }
          List<DefaultPermissionType> permTypes = accessRightsDefaultService.getPermissionType(module, level);
          result.put(module, getEntityIds(Deal.class, new AccessRightsDealSpecification(user, permTypes, sharingRuleIds)));
          break;
        }
        case COMMITTEE: {
          if (user == null) { result.put(module, sharingRuleIds); break; }
          List<DefaultPermissionType> permTypes = accessRightsDefaultService.getPermissionType(module, level);
          result.put(module, getEntityIds(CommitteeMeeting.class, new AccessRightsCommitteeMeetingSpecification(user, permTypes, sharingRuleIds)));
          break;
        }
        case CONTACT: {
          Set<Long> permittedOwnerIds = accessRightsDefaultService.getPermittedEntitiesOwnersIds(userId, module, level);
          result.put(module, getEntityIds(Contact.class, new AccessRightsContactSpecification(permittedOwnerIds, sharingRuleIds)));
          break;
        }
        case COMPANY: {
          Set<Long> permittedOwnerIds = accessRightsDefaultService.getPermittedEntitiesOwnersIds(userId, module, level);
          result.put(module, getEntityIds(Company.class, new AccessRightsCompanySpecification(permittedOwnerIds, sharingRuleIds)));
          break;
        }
        case INVESTOR: {
          Set<Long> permittedOwnerIds = accessRightsDefaultService.getPermittedEntitiesOwnersIds(userId, module, level);
          result.put(module, getEntityIds(Investor.class, new AccessRightsInvestorSpecification(permittedOwnerIds, sharingRuleIds)));
          break;
        }
        case VEHICLE: {
          Set<Long> permittedOwnerIds = accessRightsDefaultService.getPermittedEntitiesOwnersIds(userId, module, level);
          result.put(module, getEntityIds(InvestorVehicle.class, new AccessRightsInvestorVehicleSpecification(permittedOwnerIds, sharingRuleIds)));
          break;
        }
        default:
          // ACTIVITY: access is derived from related entities, not a single entity table — sharing-rule IDs only.
          result.put(module, sharingRuleIds);
          break;
      }
    }
    return result;
  }

  private <T> Set<Long> getEntityIds(Class<T> entityClass, Specification<T> spec) {
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();
    CriteriaQuery<Long> cq = cb.createQuery(Long.class);
    Root<T> root = cq.from(entityClass);
    cq.select(root.<Long>get("id")).distinct(true);
    Predicate predicate = spec.toPredicate(root, cq, cb);
    if (predicate != null) {
      cq.where(predicate);
    }
    return new HashSet<>(entityManager.createQuery(cq).getResultList());
  }

  @Override
  public Map<Long, Map<AccessRightsModuleEnum, Set<Long>>> getEntityIdsByTypeForAllUsers(Long level) {
    Map<Long, Map<AccessRightsModuleEnum, Set<Long>>> result = new HashMap<>();
    for (AIUser user : aiUserRepository.findAllActive()) {
      result.put(user.getId(), getEntityIdsByTypeForUser(user.getId(), level));
    }
    return result;
  }

  @FunctionalInterface
  private interface SpecificationFunction<T> {

    Predicate apply(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder);
  }
}
