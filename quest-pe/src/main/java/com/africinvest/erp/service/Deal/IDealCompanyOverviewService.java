package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.deal.overview.*;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import org.springframework.transaction.annotation.Transactional;

public interface IDealCompanyOverviewService {

  OverviewCompanyProfileDto saveCompanyProfile(Long dealId, OverviewCompanyProfileDto dto);

  @Transactional
  CompanySizeDto saveCompanySizeAndUpdateDealLastChangeDateForGptInsight(Long dealId, CompanySizeDto dto);

  CompanySizeDto saveCompanySize(Long companyId, CompanySizeDto dto);

  @Transactional
  DealInfoDto saveDealInfo(Long companyId, Long dealId, DealInfoDto dto);

  @Transactional
  OverviewMainTermsDto saveOverviewMainTerms(Long companyId, Long dealId, OverviewMainTermsDto dto);

  @Transactional
  OverviewIcApprovalDto saveOverviewIcApprovalAndUpdateDealLastChangeDateForGptInsight(Long dealId, OverviewIcApprovalDto dto);

  @Transactional
  OverviewIcApprovalDto saveOverviewIcApproval(Long dealId, OverviewIcApprovalDto dto);

  @Transactional
  MultiplesDto saveOverviewMultiplesAndUpdateDealLastChangeDateForGptInsight(Long dealId, MultiplesDto dto);

  @Transactional
  MultiplesDto saveOverviewMultiples(Long dealId, MultiplesDto dto);

  @Transactional
  MainInformationsDto saveOverviewMainInformations(Long dealId, MainInformationsDto dto);

  @Transactional
  CashInOutDto saveOverviewCashInCashOut(Long dealId, CashInOutDto dto, Boolean importFlag);

  @Transactional
  CashInOutDto saveOverviewCashInCashOut(Long dealId, CashInOutDto dto);

  @Transactional
  SubmittedFormDto saveOverviewCustomFields(Long dealId, SubmittedFormDto dto);


}
