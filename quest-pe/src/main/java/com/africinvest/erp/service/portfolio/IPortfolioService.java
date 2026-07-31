package com.africinvest.erp.service.portfolio;

import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.deal.*;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.portfolio.*;
import com.africinvest.erp.agentic.model.deal.FicheESGModelDTO;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.checklist.BriefChecklistInstanceDto;

import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import com.africinvest.erp.dto.deal.DealPortfolioWithPerformanceSimulationDto;
import com.africinvest.erp.dto.document.DisbursementSheetAttachement;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.esg.ESGActionPlanDto;
import com.africinvest.erp.agentic.model.deal.FollowUpSummaryModelDTO;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.dto.deal.RelatedDealsDto;



import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

public interface IPortfolioService {

  @Transactional
  List<Deal> findPortfolioByFundId(Long fundId);

  @Transactional
  Page<Deal> findPortfolioByInvestor(Long investorId, int pageNumber, int itemPerPage);

  @Transactional
  Long countPortfolioByInvestor(Long investorId);

  @Transactional
  List<Deal> findAllPortfoliosByInvestor(Long investorId);

  @Transactional
  List<Deal> findPortfolioByFundId(Long fundId, AIUser user);

  @Transactional
  List<Deal> findPortfolioByInvestor(Long investorId);

  @Transactional
  List<Deal> findPortfolioByInvestorAndFund(Long investorId, Long fundId, String searchTerm);

  List<String> getAllPortfolioDealNamesForModel() ;

  /**
   * Session-independent variant of {@link #getAllPortfolioDealNamesForModel()} — does not
   * filter by the current user's fund access rights. For background jobs (e.g. scheduled
   * tasks) that run with no HTTP session and must see the full portfolio.
   */
  List<String> getAllPortfolioDealNamesSystemWide();

  /**
   * Session-independent KPI fetch for a single, already-resolved deal — for background jobs
   * that run with no HTTP session. Computes the same performance simulation as the interactive
   * portfolio screen, without the access-rights-filtered pagination query.
   */
  List<PortfolioPerformanceMetricsDto> getPortfolioPerformanceKpisSystemWide(Deal deal);

  /**
   * Session-independent value-creation-plan fetch for a single, already-resolved deal — for
   * background jobs that run with no HTTP session. Returns all of the deal's company's action
   * plans (ESG and OTHER); does not populate {@code permissionLevel} (UI-only field, not needed
   * by non-interactive callers).
   */
  List<ESGActionPlanDto> getPortfolioDealValueCreationPlanSystemWide(Deal deal);

  List<String> getAllPortfolioAfricinvestSectors() ;

  List<String> getAllPortfolioOffices() ;

  List<String> getAllPortfolioCountries() ;

  List<String> getAllPortfolioSectors() ;
  @Transactional
  Long countPortfolioByInvestorAndFund(Long investorId, Long fundId);

  @Transactional
  List<DealPortfolioWithPerformanceSimulationDto> findPortfolioByFilterWithMetrics(
      DealPortfolioFilterDto filter,
      int lfcy,
      java.util.Date calculationDate);

  DealPortfolioFilterDto buildPortfolioFilter(
          List<String> sectors,
          List<String> countries,
          List<String> offices,
          List<String> africinvestSectors,
          String startInvestDate,
          String endInvestDate,
          String startExitDate,
          String endExitDate);

  boolean hasAnyFilter(
          List<String> sectors,
          List<String> countries,
          List<String> offices,
          List<String> africinvestSectors,
          String startInvestDate,
          String endInvestDate,
          String startExitDate,
          String endExitDate);

  public DocumentDto getDealDisbursementSheet(Long dealId, DisbursementSheetAttachement attachement)
      throws DealNotFoundException;

  @Transactional
  List<PortfolioTransactionSlimDto> getDealPortfolioTransactions(String dealName);

  @Transactional
  List<PortfolioLoanSlimDto> getDealPortfolioLoans(String dealName);

  @Transactional
  PortfolioPositionSlimDto getDealPortfolioPosition(String dealName);

  @Transactional
  List<PortfolioTransactionSlimDto> getDealPortfolioValuation(String dealName);

  /**
   * Resolves a Deal from a portfolio deal name in getDealName() format (e.g. "Agrid_Suminà").
   * Handles exact match, space/underscore normalization, and accent-insensitive matching.
   */
  Deal resolvePortfolioDealByName(String portfolioDealName);

  List<TeamMemberModelDTO> getPortfolioDealTeam(String dealName);

  List<ProcessInstanceSummaryModelDTO> getPortfolioDealProcesses(String dealName);

  List<FeesModelDTO> getPortfolioDealFees(String dealName);

  List<InstrumentModelDTO> getPortfolioDealInstruments(String dealName);

  List<CommitteeMeetingModelDTO> getPortfolioDealCommittee(String dealName);

  FicheESGModelDTO getPortfolioDealEsg(String dealName);

  List<FollowUpSummaryModelDTO> getPortfolioDealFollowUps(String dealName);

  List<BriefChecklistInstanceDto> getPortfolioDealChecklists(String dealName);

  List<PostDto> getPortfolioDealForumPosts(String dealName);

  List<ESGActionPlanDto> getPortfolioDealValueCreationPlan(String dealName, String category);

  @Transactional
  List<PortfolioReceivableSlimDto> getDealPortfolioReceivables(String dealName);

  @Transactional
  List<PortfolioReminderSlimDto> getDealPortfolioReminders(String dealName);

  @Transactional
  List<PortfolioComplianceAlertSlimDto> getDealPortfolioComplianceAlerts(String dealName);

  @Transactional
  PortfolioStatusDto getPortfolioDealStatus(String dealName);

  // ── Profile section: mirrors DealTool methods using resolveDealByDealName ──
  EntityResponseModelDTO<Deal, CompanyOverviewData>  getPortfolioDealCompanyOverview(String dealName);

  List<ActivityDealModelDTO> getPortfolioDealActivities(String dealName);

  List<MeetingModelDTO> getPortfolioDealMeetings(String dealName);

  List<StakeholdersByRoleModelDTO> getPortfolioDealStakeholders(String dealName);

  RelatedDealsDto getPortfolioDealRelatedDeals(String dealName);

  GovernanceViewModelDTO getPortfolioDealGovernance(String dealName);

  List<DocumentModelDTO> getPortfolioDealShareholderDocuments(String dealName);

  EntityResponseModelDTO<Deal, ShareholdingModelDTO> getPortfolioDealShareholding(String dealName);

  Set<CoInvestorModelDTO> getPortfolioDealCoInvestors(String dealName);

  EntityResponseModelDTO<Deal, PortfolioDealHistory>  getPortfolioDealHistory(String dealName);

  List<DocumentModelDTO> getPortfolioDealDocuments(String dealName, String documentType);

  List<PortfolioDealAffiliateSimpleDto> getPortfolioDealAffiliates(String dealName);

  List<ActionModelDTO> getPortfolioDealActions(String dealName);

  /**
   * Check if a deal is in "In Portfolio" status
   * @param deal the deal to check
   * @return true if deal is in portfolio status, false otherwise
   */
  boolean isActivePortfolioDeal(Deal deal);

  /**
   * Calculates percentage metrics for an InvestmentDivestmentIndicatorDto.
   * Computes percentHolding and percentRealized based on total invested and divested amounts.
   *
   * @param indicator the indicator to calculate percentages for
   */
  void calculatePercentages(com.africinvest.erp.dto.deal.InvestmentDivestmentIndicatorDto indicator);

  /**
   * Populates additional fields in a DealPortfolioSummaryDto from RelatedDealsDto.
   * Extracts deal information (size, status, funds, office, investments) from related deals.
   *
   * @param relatedDeals the source related deals data
   * @param summary the target summary DTO to populate
   */
  void populateDealPortfolioSummaryFromRelatedDeals(RelatedDealsDto relatedDeals, com.africinvest.erp.agentic.model.portfolio.DealPortfolioSummaryDto summary);
}
