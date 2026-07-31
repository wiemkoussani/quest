package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.domain.workflow.WorkflowInstance;
import com.africinvest.erp.dto.company.CompanyDealTeamWrapperDto;
import com.africinvest.erp.dto.company.CompanySummaryDto;
import com.africinvest.erp.dto.deal.DealDto;
import com.africinvest.erp.dto.workflow.WorkflowDefinitionDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.exception.WorkflowDefinitionIsNotComplete;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.service.Deal.*;
import com.africinvest.erp.service.Workflow.IWorkflowService;
import com.africinvest.erp.service.dealAndCompany.ICompanyDealService;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FollowOnDealServiceImpl implements IFollowOnDealService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final CompanyRepository companyRepository;
  private final DealRepository dealRepository;
  private final FollowOnDealRepository followOnDealRepository;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final DealLifeCycleRepository dealLifeCycleRepository;
  private final SPVRepository spvRepository;
  private final IDealLifeCycleMailSenderFacadeService iMailSender;
  private final FundRepository fundRepository;
  private final ParameterMapper parameterMapper;
  private final IWorkflowService workflowService;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final IcApprovalRepository icApprovalRepository;
  private final IDynamicDealLifeCycleService dynamicDealLifeCycleService;
  private final ICApprovalMapper icApprovalMapper;
  private final ICompanyDealService companyDealService;
  private final CompanyMapper companyMapper;
  private final InvestmentEntityMapper investmentEntityMapper;
  private final DealOverviewMapper dealOverviewMapper;
  private final FollowOnDealMapper followOnDealMapper;
  private final DocumentMapper documentMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final IDealTeamService dealTeamService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final IDealStatusService dealStatusService;
  private final IDealSourceService dealSourceService;
  private final DealWorkflowServiceImpl dealWorkflowService;

  private Long summaryIdToEntityId(Long summaryId) {
    AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(summaryId)
        .orElse(null);
    return summary.getAfricinvestEntity().getId();
  }

  @Transactional
  @Override
  public Deal saveFollowOnDeal(CompanyDealTeamWrapperDto companyAndDeal)
      throws IllegalStatementException, WorkflowDefinitionIsNotComplete {
    if (companyAndDeal.getDeal().getInvestments().getFirstInvestment() == null
        || companyAndDeal.getDeal().getInvestments().getFirstInvestment().getInvestmentEntity()
        == null) {
      throw new IllegalStatementException();
    }
    Deal deal = dealRepository.findDealByFundIdAndCompanyId(
        companyAndDeal.getDeal().getInvestments().getFirstInvestment().getInvestmentEntity()
            .getId(),
        companyAndDeal.getCompanySummary().getId());
    DealDto dealDto = companyAndDeal.getDeal();
    CompanySummaryDto companyDto = companyAndDeal.getCompanySummary();
    FollowOnDeal dealDom = null;
    if (deal != null) {
      Company company = companyRepository.findById(summaryIdToEntityId(companyDto.getId()))
          .orElse(null);
      dealDom = followOnDealMapper.dealDtoToFollowOnDeal(dealDto);
      dealDom.setParentDeal(deal);
      dealDom.setCreationDate(new Date());
      dealDom.setCompany(company);
      dealDom.setDealOwners(new HashSet<>(deal.getDealOwners()));
      if (dealDto.getSubStatus() != null) {
        dealDom.setSubStatus(parameterMapper.parameterDtoToParameter(dealDto.getSubStatus()));
      }
      dealSourceService.saveDealSources(dealDom, dealDto.getDealSources());
      FollowOnDeal followOnDeal = followOnDealRepository.save(dealDom);

      // deal LifeCycle Mgt
      DealLifeCycle process = new DealLifeCycle();
      process.setDeal(followOnDeal);
      process.setDefaultStaus();
      process.getHistory().put(process.getCurrentStatus().getName(), new Date());
      dealLifeCycleRepository.save(process);

      // dynamic LifeCycle Mgt
      initWorkflowData(deal, dealDto, followOnDeal);

      company = companyDealService.save(company);
      // save investing entities
      InvestmentEntity firstInvestment;

      if (dealDto.getInvestments().getFirstInvestment() != null) {
        firstInvestment =
            investmentEntityMapper.investmentEntityDtoToInvestmentEntity(
                dealDto.getInvestments().getFirstInvestment());
        firstInvestment = investmentEntityRepository.save(firstInvestment);
        followOnDeal.setFirstInvestment(firstInvestment);
        Fund fund = fundRepository.findById(firstInvestment.getInvestmentEntity().getId())
            .orElse(null);
        List<String> emails = new ArrayList<>();
        if (fund.getTeam() != null) {
          emails.add(fund.getTeam().getEmail());
          iMailSender.sendEmailCreationDeal(companyMapper.companyToCompanyDto(company),
              fund.getShortName(), emails);
        }
      }

      if (companyAndDeal.getTeam() != null) {
        try {
          dealTeamService.saveDealTeam(followOnDeal.getId(), companyAndDeal.getTeam());
        } catch (DealNotFoundException e) {
          // TODO Auto-generated catch block
          logger.error("An error occurred", e);
        }
      }
      dealTeamService.saveDynamicDealTeamWithoutDynamicLinks(companyAndDeal.getTeamMemberInstanceList(), followOnDeal);
      dynamicDealLifeCycleService.manageDealFollowOn(deal,
          deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus());
    }
    return dealDom;
  }

  public void initWorkflowData(Deal deal, DealDto dealDto, FollowOnDeal followOnDeal) {
    WorkflowDefinitionDto workflowDefinitionDto = workflowService.getLastDefinitionByCustomWorkflow(
        deal.getDynamicLifeCycle().getWorkflowDefinition().getFollowOnCustomWorkflow()
            .getId());
    WorkflowDefinition lastWorkflowDefinition = workflowDefinitionMapper.workflowDefinitionDtoToWorkflowDefinition(
        workflowDefinitionDto);
    if (!workflowService.hasCompleteDefinition(lastWorkflowDefinition)) {
      throw new WorkflowDefinitionIsNotComplete();
    }
    Status initStat = dealStatusService.getStatus(dealDto, lastWorkflowDefinition);
    DynamicLifeCycle dynamicLifeCycle = new DynamicLifeCycle();
    WorkflowInstance workflowInstance = new WorkflowInstance();
    DynamicDealTeam dynamicDealTeam = new DynamicDealTeam();

    dealWorkflowService.initWorkflowData(followOnDeal, workflowInstance, initStat, dynamicLifeCycle, lastWorkflowDefinition,
        dynamicDealTeam);
  }


}
