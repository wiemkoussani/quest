package com.africinvest.utils.audit;

import com.africinvest.erp.converters.mappers.FundCashflowMapper;
import com.africinvest.erp.converters.mappers.ProfileMapper;
import com.africinvest.erp.enumerations.EntityAuditEnum;
import com.africinvest.erp.repository.committee.CommitteeMeetingRepository;
import com.africinvest.erp.repository.company.AlertRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.crm.OtherCompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.deal.StakeholderRepository;
import com.africinvest.erp.repository.document.DocumentRepositoryCustom;
import com.africinvest.erp.repository.esg.ESGActionPlanRepository;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentInfoRepository;
import com.africinvest.erp.repository.financialInstrument.InstrumentRepositoryCustom;
import com.africinvest.erp.repository.fund.*;
import com.africinvest.erp.repository.investor.BankAccountRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.loan.LoanRepositoryCustom;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.repository.workflow.TeamDefinitionRepository;
import com.africinvest.erp.service.Commons.IReceivableService;
import com.africinvest.erp.service.Company.IAlertService;
import com.africinvest.erp.service.Company.ICompanyActionService;
import com.africinvest.erp.service.Company.ICompanyMeetingService;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.Crm.IContactService;
import com.africinvest.erp.service.ESG.IESGActionPlanService;
import com.africinvest.erp.service.ESG.IESGService;
import com.africinvest.erp.service.Financial.IFinancialChangesInNetAssetsStatementService;
import com.africinvest.erp.service.Financial.IFinancialComprehensiveIncomeStatementsService;
import com.africinvest.erp.service.Financial.IFinancialStatementsCashFlowService;
import com.africinvest.erp.service.Financial.IFinancialStatementsPositionsService;
import com.africinvest.erp.service.Fund.IFundContactsService;
import com.africinvest.erp.service.Fund.IFundRaisingEventsService;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Investor.IInvestorKYCService;
import com.africinvest.erp.service.Investor.IInvestorService;
import com.africinvest.erp.service.Investor.IInvestorVehicleService;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteeMembershipService;
import com.africinvest.erp.service.impl.Fund.*;
import com.africinvest.erp.service.impl.notice.NoticeServiceImpl;
import com.africinvest.erp.service.impl.spv.SPVServiceImpl;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuditEntitiesUtils {

  final StakeholderRepository stakeholderRepository;
  final TeamDefinitionRepository teamDefinitionRepository;
  final ProfileMapper profileMapper;
  final FundCashflowMapper fundCashflowMapper;
  private final ActivityRepository activityRepository;
  private final ContactRepository contactRepository;
  private final InvestorRepository investorRepository;
  private final BankAccountRepository bankAccountRepository;
  private final FundRaisingRepository fundRaisingRepository;
  private final EventRepositoryCustom eventRepositoryCustom;
  private final DealRepository dealRepository;
  private final DocumentRepositoryCustom documentRepositoryCustom;
  private final FundRepository fundRepository;
  private final FeesRepository feesRepository;
  private final AlertRepository alertRepository;
  private final ReceivableRepository receivableRepository;
  private final ESGActionPlanRepository esgActionPlanRepository;
  private final AIUserRepository aiUserRepository;
  private final LoanRepositoryCustom loanRepositoryCustom;
  private final InstrumentRepositoryCustom instrumentRepositoryCustom;
  private final OtherCompanyRepository otherCompanyRepository;
  private final CompanyRepository companyRepository;
  private final IContactService contactService;
  private final IFundRaisingService fundRaisingService;
  private final IFundRaisingEventsService fundRaisingEventsService;
  private final IInvestorService investorService;
  private final IInvestorVehicleService investorVehicleService;
  private final IInvestorKYCService investorKYCService;
  private final IFundContactsService fundContactsService;
  private final IFundService fundService;
  private final ICompanyMeetingService companyMeetingService;
  private final ICompanyActionService companyActionService;
  private final IAlertService alertService;
  private final FundShareholdingServiceImpl fundShareholdingService;
  private final IReceivableService receivableService;
  private final IESGActionPlanService esgActionPlanService;
  private final IESGService esgService;
  private final CapitalCallAndDistRepository capitalCallAndDistRepository;
  private final CapitalCallAndDistServiceImpl capitalCallAndDistService;
  private final FundCashflowRepository fundCashflowRepository;
  private final FundCashflowServiceImpl fundCashflowService;
  private final FundPerformanceSimulatorImpl fundPerformanceSimulator;
  private final ValuationHistoryRepository valuationHistoryRepository;
  private final FundMeetingServiceImpl fundMeetingService;
  private final NoticeServiceImpl noticeService;
  private final IFinancialStatementsPositionsService financialStatementsPositionsService;
  private final IFinancialStatementsCashFlowService financialStatementsCashFlowService;
  private final IFinancialComprehensiveIncomeStatementsService financialComprehensiveIncomeStatementsService;
  private final IFinancialChangesInNetAssetsStatementService financialChangesInNetAssetsStatementService;
  private final SPVRepository spvRepository;
  private final SPVServiceImpl spvServiceImplSpvService;
  private final ICommitteeMembershipService committeeMembershipService;
  private final IActivityService activityService;
  private final ICommitteeMeetingService committeeMeetingService;
  private final CommitteeMeetingRepository committeeMeetingRepository;
  private final InstrumentInfoRepository instrumentInfoRepository;

  public Object getEntityByRevision(String entityName, Long entityId, Integer revisionNumber)
      throws Exception {
    Map<String, BiFunction<Long, Integer, Object>> entityHandlers = new HashMap<>();
    entityHandlers.put(EntityAuditEnum.Activity.toString(), ThrowingBiFunction.wrap(activityService::getActivity));
    entityHandlers.put(EntityAuditEnum.Contact.toString(), ThrowingBiFunction.wrap(contactService::getContact));
    entityHandlers.put(EntityAuditEnum.Investor.toString(), ThrowingBiFunction.wrap(investorService::getInvestorById));
    entityHandlers.put(EntityAuditEnum.BankAccount.toString(), ThrowingBiFunction.wrap(investorService::getBankAccountById));
    entityHandlers.put(EntityAuditEnum.FundContact.toString(), fundContactsService::getFundContactsById);
    entityHandlers.put(EntityAuditEnum.Vehicle.toString(), ThrowingBiFunction.wrap(investorVehicleService::getVehicleById));
    entityHandlers.put(EntityAuditEnum.Relation.toString(), ThrowingBiFunction.wrap(investorService::getRelationById));
    entityHandlers.put(EntityAuditEnum.Kyc.toString(), ThrowingBiFunction.wrap(investorKYCService::getKYCInvestor));
    entityHandlers.put(EntityAuditEnum.FundRaising.toString(), fundRaisingService::getFundRaisingByFundId);
    entityHandlers.put(EntityAuditEnum.Event.toString(), ThrowingBiFunction.wrap(fundRaisingEventsService::getEvent));
    entityHandlers.put(EntityAuditEnum.Fund.toString(), fundService::getFundById);
    entityHandlers.put(EntityAuditEnum.Deal.toString(), fundService::getFundById);
    entityHandlers.put(EntityAuditEnum.Meeting.toString(), companyMeetingService::getMeetingById);
    entityHandlers.put(EntityAuditEnum.Action.toString(), companyActionService::getActionById);
    entityHandlers.put(EntityAuditEnum.FundShareholding.toString(), fundShareholdingService::getFundShareholdingById);
    entityHandlers.put(EntityAuditEnum.CapitalCallAndDist.toString(), capitalCallAndDistService::getCapitalCallAndDistRevisionById);
    entityHandlers.put(EntityAuditEnum.FundValuation.toString(), fundPerformanceSimulator::getValuationHistoryRevisionById);
    entityHandlers.put(EntityAuditEnum.Cashflow.toString(), fundCashflowService::getFundCashflowReviewById);
    entityHandlers.put(EntityAuditEnum.DealValuation.toString(), fundCashflowService::getFundCashflowReviewById);
    entityHandlers.put(EntityAuditEnum.Alert.toString(), ThrowingBiFunction.wrap(alertService::getAlert));
    entityHandlers.put(EntityAuditEnum.FundMeeting.toString(), fundMeetingService::getFundMeetingRevisionById);
    entityHandlers.put(EntityAuditEnum.Notice.toString(), noticeService::getNoticeRevisionById);
    entityHandlers.put(EntityAuditEnum.Receivable.toString(), ThrowingBiFunction.wrap(receivableService::getReceivable));
    entityHandlers.put(EntityAuditEnum.actionPlan.toString(), ThrowingBiFunction.wrap(esgActionPlanService::getEsgActionPlan));
    entityHandlers.put(EntityAuditEnum.enhancement.toString(), ThrowingBiFunction.wrap(esgService::getEnhancement));
    entityHandlers.put(EntityAuditEnum.FinancialPositionStatement.toString(),
        financialStatementsPositionsService::getFinancialPositionStatementRevision);
    entityHandlers.put(EntityAuditEnum.ComprehensiveIncomeStatement.toString(),
        financialComprehensiveIncomeStatementsService::getComprehensiveIncomeStatementRevision);
    entityHandlers.put(EntityAuditEnum.ChangesInNetAssetsStatement.toString(),
        financialChangesInNetAssetsStatementService::getChangesInNetAssetsStatementRevision);
    entityHandlers.put(EntityAuditEnum.CashflowsStatement.toString(), financialStatementsCashFlowService::getCashflowsStatementRevision);
    entityHandlers.put(EntityAuditEnum.spv.toString(), spvServiceImplSpvService::getSpvRevisionDetails);
    entityHandlers.put(EntityAuditEnum.financialSpv.toString(), spvServiceImplSpvService::getFinancialSpvRevisionDetails);
    entityHandlers.put(EntityAuditEnum.shareholderSpv.toString(), spvServiceImplSpvService::getShareholdingSpvRevisionDetails);
    entityHandlers.put(EntityAuditEnum.shareholdingStats.toString(), spvServiceImplSpvService::getShareholdingStatsRevisionDetails);
    entityHandlers.put(EntityAuditEnum.Committee.toString(), committeeMembershipService::getCommitteeMeetingRevisionById);
    entityHandlers.put(EntityAuditEnum.CommitteeFollowUp.toString(), committeeMeetingService::getCommitteeFollowUpRevisionById);
    entityHandlers.put(EntityAuditEnum.CommitteeSignature.toString(), committeeMeetingService::getCommitteeSignatureRevisionById);
    entityHandlers.put(EntityAuditEnum.CommitteePresenceForm.toString(),
        committeeMeetingService::getCommitteePresenceFormMeetingRevisionByI);
    entityHandlers.put(EntityAuditEnum.CommitteeMemberShip.toString(), committeeMeetingService::getCommitteeMembershipRevisionById);
    entityHandlers.put(EntityAuditEnum.incident.toString(), ThrowingBiFunction.wrap(esgService::getCertification));
    entityHandlers.put(EntityAuditEnum.visitHistory.toString(), ThrowingBiFunction.wrap(esgService::getVisit));
    entityHandlers.put(EntityAuditEnum.certification.toString(), ThrowingBiFunction.wrap(esgService::getCertification));
    entityHandlers.put(EntityAuditEnum.riskRating.toString(), ThrowingBiFunction.wrap(esgService::getRiskRating));
    return entityHandlers.getOrDefault(entityName, (id, rev) -> null).apply(entityId, revisionNumber);
  }


  public Page getDeletedEntities(int page, int itemPerPage, String entityName) {

    Map<String, BiFunction<Integer, Integer, Page>> entityMethods = new HashMap<>();
    entityMethods.put(EntityAuditEnum.Contact.toString(), contactRepository::getRemovedContacts);
    entityMethods.put(EntityAuditEnum.Activity.toString(), activityRepository::getRemovedActivities);
    entityMethods.put(EntityAuditEnum.otherCompany.toString(), otherCompanyRepository::getRemovedOtherCompanies);
    entityMethods.put(EntityAuditEnum.Deal.toString(), dealRepository::getRemovedDeals);
    entityMethods.put(EntityAuditEnum.spv.toString(), spvRepository::getRemovedSPV);
    entityMethods.put(EntityAuditEnum.Fees.toString(), feesRepository::getRemovedFees);
    entityMethods.put(EntityAuditEnum.company.toString(), companyRepository::getRemovedCompanies);
    entityMethods.put(EntityAuditEnum.Fund.toString(), fundRepository::getRemovedFunds);
    entityMethods.put(EntityAuditEnum.Loan.toString(), loanRepositoryCustom::getRemovedLoans);
    entityMethods.put(EntityAuditEnum.Cashflow.toString(), fundCashflowRepository::getRemovedNonValuationCashflows);
    entityMethods.put(EntityAuditEnum.FundRaising.toString(), fundRaisingRepository::getRemovedFundRaisings);
    entityMethods.put(EntityAuditEnum.Event.toString(), eventRepositoryCustom::getRemovedEvents);
    entityMethods.put(EntityAuditEnum.Investor.toString(), investorRepository::getRemovedInvestors);
    entityMethods.put(EntityAuditEnum.Document.toString(), documentRepositoryCustom::getRemovedDocuments);
    entityMethods.put(EntityAuditEnum.actionPlan.toString(), esgActionPlanRepository::getRemovedESGs);
    entityMethods.put(EntityAuditEnum.Alert.toString(), alertRepository::getRemovedAlerts);
    entityMethods.put(EntityAuditEnum.Receivable.toString(), receivableRepository::getRemovedReceivables);
    entityMethods.put(EntityAuditEnum.DealValuation.toString(), fundCashflowRepository::getRemovedValuationCashflows);
    entityMethods.put(EntityAuditEnum.CapitalCallAndDist.toString(), capitalCallAndDistRepository::getRemovedCapitalCalls);
    entityMethods.put(EntityAuditEnum.FundValuation.toString(), valuationHistoryRepository::getRemovedValuations);
    entityMethods.put(EntityAuditEnum.BankAccount.toString(), bankAccountRepository::getRemovedBankAccounts);
    entityMethods.put(EntityAuditEnum.User.toString(), aiUserRepository::getRemovedUsers);
    entityMethods.put(EntityAuditEnum.Roles.toString(), aiUserRepository::getRemovedRoles);
    entityMethods.put(EntityAuditEnum.Committee.toString(), committeeMeetingRepository::getRemovedCommittees);
    entityMethods.put(EntityAuditEnum.Instrument.toString(), instrumentRepositoryCustom::getRemovedInstruments);
    return entityMethods.getOrDefault(entityName, (id, rev) -> null).apply(page, itemPerPage);

  }

  public Revision getDeletedEntityByRevision(String entityName, Long entityId) {
    if (entityName.equals(EntityAuditEnum.Deal.toString())) {
      return dealRepository.getLastUpdatedDeal(entityId);
    }
    return null;
  }

  @FunctionalInterface
  public interface ThrowingBiFunction<T, U, R, E extends Exception> {

    static <T, U, R> BiFunction<T, U, R> wrap(ThrowingBiFunction<T, U, R, Exception> throwingBiFunction) {
      return (t, u) -> {
        try {
          return throwingBiFunction.apply(t, u);
        } catch (Exception e) {
          throw new RuntimeException(e);
        }
      };
    }

    R apply(T t, U u) throws E;
  }


}
