package com.africinvest.erp.service.accessRights;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.accessRights.specifications.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IAccessRightsSpecificationService {

  AccessRightsDealSpecification getDealSpecification(Long level);

  AccessRightsFundSpecification getFundSpecification(Long level);

  AccessRightsContactSpecification getContactSpecification(Long level);

  AccessRightsCompanySpecification getCompaniesSpecification(Long level);

  AccessRightsInvestorSpecification getInvestorSpecification(Long level);

  AccessRightsInvestorVehicleSpecification getInvestorVehicleSpecification(Long level);

  AccessRightsAfricinvestEntitySummarySpecification getAfricinvestEntitySummarySpecification(List<AfricinvestEntityEnumType> types);

  AccessRightsAfricinvestEntitySummaryAlertRelatedSpecification getAfricinvestEntitySummaryAlertedRelatedSpecification();

  AccessRightsInvestorSpecification getInvestorSpecification();

  AccessRightsLoanSpecification getLoanSpecifications();

  AccessRightsValuationSpecification getFundValuationSpecification();

  AccessRightsCashflowSpecification getPortfolioValuationSpecification();

  AccessRightsBankAcountSpecification getBankAccountSpecification();

  AccessRightsCommitteeFollowUpSpecification getCommitteeFollowUpSpecification();

  AccessRightsFundRaisingSpecification getFundraisingSpecification();

  AccessRightsEventSpecification getEventSpecification();

  AccessRightsReceivableSpecification getReceivableSpecification();

  AccessRightsCommitteeMeetingSpecification getCommitteeMeetingSpecification();

  AccessRightsCashflowSpecification getCashflowSpecification();

  AccessRightsFeesSpecification getFeesSpecification();

  AccessRightsActivitySpecification getActivityAccessRightsSpecification(boolean getNoExternalNoRelatedToActivities);

  AccessRightsInstrumentsSpecification getInstrumentSpecification();

  AccessRightsFundSpecification getAccessRightsFundSpecificationWithPortfolioManagementEditPermission();

  AccessRightsPostSpecification getPostSpecification();

  AccessRightsCapitalCallSpecification getCapitalCallSpecification();

  AccessRightsSubFundSpecification getSubFundSpecification();

  /**
   * Builds a JPA Specification for querying documents based on the given filter.
   * The specification includes access rights, search fields, and any other filter criteria.
   *
   * @param filter the filter criteria to apply when querying documents
   * @return a Specification<Document> that can be used with a JPA repository
   */
  Specification<Document> getDocumentSpecification(DocumentsFilterDto filter);

  boolean hasAccessToDealCashflow(Long dealId);

  boolean hasAccessToDealValuation(Long dealId);

  AccessRightsFundSpecification getAccessRightsFundSpecificationWithCapitalCallEditPermission();

  <T> boolean hasAccessRights(JpaSpecificationExecutor<T> repository, Specification<T> spec);

  /**
   * Asserts that the current user has list/view access to the given deal.
   * @param dealId the deal id to check
   * @throws org.springframework.security.access.AccessDeniedException if the user does not have permission to view this deal
   */
  void assertDealViewAccess(Long dealId);

  Map<AccessRightsModuleEnum, Set<Long>> getEntityIdsByTypeForUser(Long userId, Long level);

  Map<Long, Map<AccessRightsModuleEnum, Set<Long>>> getEntityIdsByTypeForAllUsers(Long level);

}
