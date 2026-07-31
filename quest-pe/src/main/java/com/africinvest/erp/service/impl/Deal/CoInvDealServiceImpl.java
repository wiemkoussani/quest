package com.africinvest.erp.service.impl.Deal;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.committee.ActionFollowUp;
import com.africinvest.erp.domain.committee.CommitteeFollowUp;
import com.africinvest.erp.domain.committee.CommitteeTopic;
import com.africinvest.erp.domain.committee.ConditionFollowUp;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.domain.company.ExpectedExitsOutlook;
import com.africinvest.erp.domain.company.TodoItem;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.repository.committee.ActionFollowUpRepository;
import com.africinvest.erp.repository.committee.CommitteeFollowUpRepository;
import com.africinvest.erp.repository.committee.CommitteeTopicRepository;
import com.africinvest.erp.repository.committee.ConditionFollowUpRepository;
import com.africinvest.erp.repository.company.ExitOutlookRepository;
import com.africinvest.erp.repository.company.TodoItemRepository;
import com.africinvest.erp.repository.complianceAlert.ComplianceAlertRepository;
import com.africinvest.erp.repository.deal.*;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.repository.formBuilder.SubmittedFormRepository;
import com.africinvest.erp.repository.forum.CommentRepository;
import com.africinvest.erp.repository.forum.PostRepository;
import com.africinvest.erp.repository.fund.FundCashflowRepository;
import com.africinvest.erp.repository.loan.LoanRepository;
import com.africinvest.erp.repository.receivable.ReceivableRepository;
import com.africinvest.erp.repository.specification.ComplianceAlertSpecification;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.Deal.ICoInvDealService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import com.africinvest.erp.threads.roleBasedAccessManagement.DynamicDealTeamRoleCreationTask;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CoInvDealServiceImpl implements ICoInvDealService {

  private final DealRepository dealRepository;
  private final WorkflowInstanceRepository workflowInstanceRepository;
  private final DynamicStatusModificationRequestRepository requestRepository;
  private final ChecklistDataRepository checklistDataRepository;
  private final TeamMemberInstanceRepository teamMemberInstanceRepository;
  @Lazy
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final InvestmentEntityRepository investmentEntityRepository;
  private final DynamicLifeCycleRepository dynamicLifeCycleRepository;
  private final DynamicDealTeamRepository dynamicDealTeamRepository;
  private final ProcessInstanceRepository processInstanceRepository;
  private final CustomChecklistMapper customChecklistMapper;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final SubmittedFormRepository submittedFormRepository;
  private final IcApprovalRepository icApprovalRepository;
  private final FeesRepository feesRepository;
  private final DealSourceMapper dealSourceMapper;
  private final DealSourceRepository dealSourceRepository;
  private final DealStakeholderMapper dealStakeholderMapper;
  private final StakeholderRepository stakeholderRepository;
  private final CommentMapper commentMapper;
  private final DocumentMapper documentMapper;
  private final DocumentRepository documentRepository;
  private final PostRepository postRepository;
  private final CommentRepository commentRepository;
  private final PostMapper postMapper;
  private final ComplianceAlertRepository complianceAlertRepository;
  @Lazy
  private final IComplianceAlertService complianceAlertService;
  private final ComplianceAlertMapper complianceAlertMapper;
  private final DealMapper dealMapper;
  private final HeldHistoryRepository heldHistoryRepository;
  private final CommitteeTopicRepository committeeTopicRepository;
  private final CommitteeMapper committeeMapper;
  private final CommitteeFollowUpRepository committeeFollowUpRepository;
  private final ConditionFollowUpRepository conditionFollowUpRepository;
  private final ActionFollowUpRepository actionFollowUpRepository;
  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final MainTermsRepository mainTermsRepository;
  private final FundCashflowRepository fundCashflowRepository;
  private final LoanRepository loanRepository;
  private final ReceivableRepository receivableRepository;
  private final ExitOutlookRepository exitOutlookRepository;
  private final ExitMapper exitMapper;
  private final TodoItemRepository todoItemRepository;
  private final ExitTermRepository exitTermRepository;


  @Override
  public void cloneCoinvDeal(Deal deal, WorkflowInstance workflowInstance, InvestmentEntity coInvestment) {
    Deal secondDeal = deal.clone();
    secondDeal = dealRepository.save(secondDeal);
    coInvestment = investmentEntityRepository.save(coInvestment);
    secondDeal.setFirstInvestment(coInvestment);
    // Dynamic deal LifeCycle Mgt
    DynamicLifeCycle secondDealDynamicLifeCycle = new DynamicLifeCycle();
    WorkflowInstance secondDealWorkflowInstance = new WorkflowInstance();
    secondDealWorkflowInstance.setCurrentStatus(workflowInstance.getCurrentStatus());
    secondDealWorkflowInstance.setHistory(new HashMap<>(workflowInstance.getHistory()));
    workflowInstanceRepository.save(secondDealWorkflowInstance);
    secondDealDynamicLifeCycle.setWorkflowInstance(secondDealWorkflowInstance);
    secondDealDynamicLifeCycle.setDeal(secondDeal);
    secondDealDynamicLifeCycle.setWorkflowDefinition(
        deal.getDynamicLifeCycle().getWorkflowDefinition());
    dynamicLifeCycleRepository.save(secondDealDynamicLifeCycle);
    DynamicDealTeam secondDynamicDealTeam = new DynamicDealTeam();
    secondDynamicDealTeam.setDeal(secondDeal);
    secondDeal.setDynamicDealTeam(secondDynamicDealTeam);
    secondDeal.setDynamicLifeCycle(secondDealDynamicLifeCycle);
    secondDynamicDealTeam
        .setTeamDefinition(
            deal
                .getDynamicLifeCycle()
                .getWorkflowDefinition()
                .getCustomWorkflow()
                .getTeamDefinition()
        );
    List<TeamMemberInstance> allTeamMemberInstanceForSecondDeal = new ArrayList<>();
    for (TeamMemberInstance firstTeamMemberInstance : deal.getDynamicDealTeam().getTeamMembers()) {
      TeamMemberInstance secondTeamMemberInstance = new TeamMemberInstance();
      secondTeamMemberInstance.setConcreteUser(firstTeamMemberInstance.getConcreteUser());
      secondTeamMemberInstance.setTeamMember(firstTeamMemberInstance.getTeamMember());
      secondTeamMemberInstance.setDynamicDealTeam(secondDynamicDealTeam);
      allTeamMemberInstanceForSecondDeal.add(secondTeamMemberInstance);
    }
    teamMemberInstanceRepository.saveAll(allTeamMemberInstanceForSecondDeal);
    secondDynamicDealTeam.addTeamMemberInstances(allTeamMemberInstanceForSecondDeal);
    dynamicDealTeamRepository.save(secondDynamicDealTeam);
    manageProcess(deal, secondDeal);
    manageIcApprovals(deal, secondDeal);
    manageFees(deal, secondDeal);
    manageCashFlows(secondDeal);
    manageLoans(secondDeal);
    manageReceivables(deal, secondDeal);
    cloneCustomFields(deal, secondDeal);
    cloneDealSources(deal, secondDeal);
    cloneStakeHolders(deal, secondDeal);
    clonePosts(deal, secondDeal);
    cloneComplianceAlerts(deal, secondDeal);
    cloneHeldHistory(deal, secondDeal);
    cloneCommitteeFollowUp(deal, secondDeal);
    cloneMainterms(deal, secondDeal);
    List<Long> clonedChecklistData = cloneStatusModificationRequests(deal, secondDeal);
    cloneExitOutLook(deal, secondDeal);
    cloneExitTerm(deal, secondDeal);
    cloneChecklistData(deal, secondDeal, clonedChecklistData);
    DynamicDealTeamRoleCreationTask dealTeamCreationTask = new DynamicDealTeamRoleCreationTask(
        secondDeal, roleBasedAccessManagementService);
    Thread dealTeamCreationThread = new Thread(dealTeamCreationTask);
    dealTeamCreationThread.run();
    dealRepository.save(secondDeal);
  }

  public void manageReceivables(Deal originalDeal, Deal secondDeal) {
    List<Receivable> receivableList = receivableRepository.findByDealIdAndFundId(originalDeal.getId(),
        secondDeal.getFirstInvestment().getInvestmentEntity().getId());
    receivableList.forEach(receivable -> receivable.setDeal(secondDeal));
    receivableRepository.saveAll(receivableList);
  }

  public void manageLoans(Deal secondDeal) {
    List<Loan> loanList = loanRepository.findAllByBeneficiaryIdAndLenderId(secondDeal.getCompany().getId(),
        secondDeal.getFirstInvestment().getInvestmentEntity().getId());
    loanList.forEach(loan -> loan.setDeal(secondDeal));
    loanRepository.saveAll(loanList);
  }


  public void manageCashFlows(Deal secondDeal) {
    List<FundCashflow> cashflowList = fundCashflowRepository.findCashflowByFundIdAndCompanyId(
        secondDeal.getFirstInvestment().getInvestmentEntity().getId(), secondDeal.getCompany().getId());
    cashflowList.forEach(cashflow -> cashflow.setDeal(secondDeal));
    fundCashflowRepository.saveAll(cashflowList);
  }

  public void manageProcess(Deal originalDeal, Deal secondDeal) {
    List<ProcessInstance> processInstances = processInstanceRepository.findProcessInstancesByDealId(originalDeal.getId());
    processInstances.forEach(processInstance -> processInstance.getCoInvDeals().add(secondDeal));
    processInstanceRepository.saveAll(processInstances);
  }

  public void cloneExitOutLook(Deal originalDeal, Deal secondDeal) {
    ExitOutlook exitOutlook = exitOutlookRepository.findByDealId(originalDeal.getId());
    if (exitOutlook == null) {
      return;
    }
    ExitOutlook clonedExitOutlook = exitMapper.copyExitOutlook(exitOutlook);
    List<TodoItem> clonedTodoItems = exitOutlook.getNextStep().stream().map(exitMapper::copyTodoItem).collect(Collectors.toList());
    todoItemRepository.saveAll(clonedTodoItems);
    clonedExitOutlook.setNextStep(clonedTodoItems);
    List<ExpectedExitsOutlook> clonedExpectedExitsOutlook = exitOutlook.getExpectedExitsOutlookList().stream()
        .map(exitMapper::copyExpectedExitsOutlook).collect(Collectors.toList());
    clonedExitOutlook.setExpectedExitsOutlookList(clonedExpectedExitsOutlook);
    if (exitOutlook.getSubmittedCustomFields() != null) {
      clonedExitOutlook.setSubmittedCustomFields(submittedFormRepository.save(exitOutlook.getSubmittedCustomFields().clone()));
    }
    clonedExitOutlook.setDeal(secondDeal);
    exitOutlookRepository.save(clonedExitOutlook);
  }

  public void cloneExitTerm(Deal originalDeal, Deal secondDeal) {
    if (originalDeal.getExitTerm() == null) {
      return;
    }
    ExitTerm clonedExitTerm = exitMapper.copyExitTerm(originalDeal.getExitTerm());
    clonedExitTerm.setDocuments(cloneDocuments(originalDeal.getExitTerm().getDocuments()));
    exitTermRepository.save(clonedExitTerm);
    secondDeal.setExitTerm(clonedExitTerm);
  }


  public void cloneChecklistData(Deal originalDeal, Deal secondDeal, List<Long> clonedChecklistDataIds) {
    clonedChecklistDataIds.add(-1L);
    List<ChecklistData> checklistDataList = checklistDataRepository.findByWorkflowInstanceIdAndIdNotIn(
        originalDeal.getDynamicLifeCycle().getWorkflowInstance().getId(), clonedChecklistDataIds);
    checklistDataRepository.saveAll(
        checklistDataList.stream().map(checklistData -> copyChecklistData(checklistData, secondDeal)).collect(Collectors.toList()));
  }

  public void cloneMainterms(Deal originalDeal, Deal secondDeal) {
    List<MainTerm> mainTerms = originalDeal.getMainTerms().stream().map(dealCompanyParametersMapper::copyMainterm)
        .collect(Collectors.toList());
    mainTerms.forEach(mainTerm -> mainTerm.setDeal(secondDeal));
    mainTermsRepository.saveAll(mainTerms);
  }

  public void cloneCommitteeFollowUp(Deal originalDeal, Deal secondDeal) {
    committeeTopicRepository.findAllByDealId(originalDeal.getId()).forEach(committeeTopic -> {
      CommitteeTopic copiedCommitteeTopic = committeeMapper.copyCommitteeTopic(committeeTopic);
      copiedCommitteeTopic.setDeal(secondDeal);
      copiedCommitteeTopic = committeeTopicRepository.save(copiedCommitteeTopic);
      CommitteeTopic finalCopiedCommitteeTopic = copiedCommitteeTopic;
      committeeTopic.getCommitteeFollowUps().forEach(committeeFollowUp -> {
            CommitteeFollowUp copiedCommitteeFollowUp = committeeMapper.copyCommitteeFollowUp(committeeFollowUp);
            copiedCommitteeFollowUp.setAttachement(cloneDocuments(committeeFollowUp.getAttachement()));
            copiedCommitteeFollowUp.setCommitteTopic(finalCopiedCommitteeTopic);
            copiedCommitteeFollowUp = committeeFollowUpRepository.save(copiedCommitteeFollowUp);
            CommitteeFollowUp finalCopiedCommitteeFollowUp = copiedCommitteeFollowUp;

            List<ConditionFollowUp> copiedConditionFollowUps = committeeTopic.getConditionsFollowUp().stream()
                .filter(conditionFollowUp -> conditionFollowUp.getCommitteeFollowUp().getId().equals(committeeFollowUp.getId()))
                .map(committeeMapper::copyConditionFollowUp).collect(Collectors.toList());
            copiedConditionFollowUps.forEach(conditionFollowUp -> {
              conditionFollowUp.setCommitteeFollowUp(finalCopiedCommitteeFollowUp);
              conditionFollowUp.setCommitteeTopic(finalCopiedCommitteeTopic);
            });
            conditionFollowUpRepository.saveAll(copiedConditionFollowUps);

            List<ActionFollowUp> copiedActionFollowUps = committeeTopic.getActionsFollowUp().stream()
                .filter(actionFollowUp -> actionFollowUp.getCommitteeFollowUp().getId().equals(committeeFollowUp.getId()))
                .map(committeeMapper::copyActionFollowUp).collect(Collectors.toList());

            copiedActionFollowUps.forEach(actionFollowUp -> {
              actionFollowUp.setCommitteeFollowUp(finalCopiedCommitteeFollowUp);
              actionFollowUp.setCommitteeTopic(finalCopiedCommitteeTopic);
            });
            actionFollowUpRepository.saveAll(copiedActionFollowUps);

          }
      );
    });
  }


  public List<Long> cloneStatusModificationRequests(Deal originalDeal, Deal secondDeal) {
    List<DynamicStatusModificationRequest> dynamicStatusModificationRequests = dynamicStatusModificationRequestRepository
        .findAllByDealIdAndValidatedIsTrue(originalDeal.getId());
    List<DynamicStatusModificationRequest> copiedDynamicStatusModificationRequests = dynamicStatusModificationRequests.stream().map(
        dynamicStatusModificationRequest -> {
          DynamicStatusModificationRequest copiedDynamicStatusModificationRequest = workflowDefinitionMapper.copyDynamicStatusModificationRequest(
              dynamicStatusModificationRequest);
          copiedDynamicStatusModificationRequest.setDeal(secondDeal);
          copiedDynamicStatusModificationRequest.setCheckListData(
              cloneChecklistData(dynamicStatusModificationRequest.getCheckListData(), secondDeal));
          return copiedDynamicStatusModificationRequest;
        }
    ).collect(Collectors.toList());
    requestRepository.saveAll(copiedDynamicStatusModificationRequests);
    return dynamicStatusModificationRequests.stream().map(DynamicStatusModificationRequest::getCheckListData).filter(Objects::nonNull)
        .map(ChecklistData::getId).collect(Collectors.toList());
  }

  public ChecklistData cloneChecklistData(ChecklistData originalChecklistData, Deal deal) {
    ChecklistData copiedChecklistData = copyChecklistData(originalChecklistData, deal);
    if (copiedChecklistData == null) {
      return null;
    }
    return checklistDataRepository.save(copiedChecklistData);
  }

  public ChecklistData copyChecklistData(ChecklistData originalChecklistData, Deal deal) {
    if (originalChecklistData == null) {
      return null;
    }
    ChecklistData copiedChecklistData = customChecklistMapper.copyChecklistData(originalChecklistData);
    copiedChecklistData.setDocuments(cloneDocuments(originalChecklistData.getDocuments()));
    copiedChecklistData.setWorkflowInstance(deal.getDynamicLifeCycle().getWorkflowInstance());
    return copiedChecklistData;
  }

  public void clonePosts(Deal originalDeal, Deal secondDeal) {
    List<Post> posts = postRepository.findByDeal_Id(originalDeal.getId());
    List<Post> copiedPosts = new ArrayList<>();
    posts.forEach(post -> {
      Post copiedPost = postMapper.copyPost(post);
      copiedPost.setDeal(secondDeal);
      copiedPost.setDocument(cloneDocument(post.getDocument()));
      copiedPost.setComments(cloneComments(post.getComments()));
      if (!copiedPost.getComments().isEmpty()) {
        List<Comment> sortedComments = copiedPost.getComments();
        sortedComments.sort(Comparator.comparing(Comment::getDateTimeCreation));
        copiedPost.setLastComment(sortedComments.get(sortedComments.size() - 1));
      }
      copiedPosts.add(copiedPost);
    });
    postRepository.saveAll(copiedPosts);
  }

  public List<Comment> cloneComments(List<Comment> comments) {
    List<Comment> clonedComments = new ArrayList<>();
    comments.forEach(comment -> {
      Comment copiedComment = commentMapper.copyComment(comment);
      copiedComment.getDocuments().forEach(document -> {
        document.setDocument(cloneDocument(document.getDocument()));
      });
      copiedComment.setReplies(cloneComments(comment.getReplies()));
      clonedComments.add(copiedComment);
    });
    return commentRepository.saveAll(clonedComments);
  }

  public List<Document> cloneDocuments(List<Document> documents) {
    List<Document> copiedDocuments = documents.stream().map(documentMapper::copyDocument).collect(Collectors.toList());
    List<Document> savedDocuments = new ArrayList<>();
    documentRepository.saveAll(copiedDocuments).forEach(savedDocuments::add);
    return savedDocuments;
  }

  public Document cloneDocument(Document document) {
    if (document == null) {
      return null;
    }
    Document copiedDocument = documentMapper.copyDocument(document);
    return documentRepository.save(copiedDocument);
  }

  public void manageIcApprovals(Deal originalDeal, Deal secondDeal) {
    List<IcApproval> icApprovals = originalDeal.getIcApprovals().stream().filter(IcApproval::isCoIcApproval).collect(Collectors.toList());
    icApprovals.forEach(icApproval -> {
      icApproval.setDeal(secondDeal);
      icApproval.setCoIcApproval(false);
    });
    icApprovalRepository.saveAll(icApprovals);
  }

  public void manageFees(Deal originalDeal, Deal secondDeal) {
    List<Fees> feesList = feesRepository.findByDealIdAndFundId(originalDeal.getId(),
        secondDeal.getFirstInvestment().getInvestmentEntity().getId());
    feesList.forEach(fees -> fees.setDeal(secondDeal));
    feesRepository.saveAll(feesList);
  }


  public void cloneCustomFields(Deal originalDeal, Deal secondDeal) {
    if (originalDeal.getSubmittedForm() != null) {
      secondDeal.setSubmittedForm(submittedFormRepository.save(originalDeal.getSubmittedForm().clone()));
    }
    if (originalDeal.getCustomDealInfo() != null) {
      secondDeal.setCustomDealInfo(submittedFormRepository.save(originalDeal.getCustomDealInfo().clone()));
    }
    if (originalDeal.getCustomKeyFigures() != null) {
      secondDeal.setCustomKeyFigures(submittedFormRepository.save(originalDeal.getCustomKeyFigures().clone()));
    }
    if (originalDeal.getCustomValuationAtEntry() != null) {
      secondDeal.setCustomValuationAtEntry(submittedFormRepository.save(originalDeal.getCustomValuationAtEntry().clone()));
    }

  }

  public void cloneDealSources(Deal originalDeal, Deal secondDeal) {
    Set<DealSource> dealSources = originalDeal.getDealSources().stream().map(dealSourceMapper::copyDealSource).collect(Collectors.toSet());
    dealSourceRepository.saveAll(dealSources);
    secondDeal.setDealSources(dealSources);
  }

  public void cloneStakeHolders(Deal originalDeal, Deal secondDeal) {
    Set<Stakeholder> stakeholders = originalDeal.getStakeholders().stream().map(dealStakeholderMapper::copyStakeholder)
        .collect(Collectors.toSet());
    stakeholders.forEach(stakeholder -> {
      stakeholder.setDeal(secondDeal);
      if (stakeholder.getSubmittedForm() != null) {
        stakeholder.setSubmittedForm(submittedFormRepository.save(stakeholder.getSubmittedForm().clone()));
      }
    });
    stakeholderRepository.saveAll(stakeholders);
  }

  public void cloneComplianceAlerts(Deal originalDeal, Deal secondDeal) {
    ComplianceAlertSpecification complianceAlertSpecification = new ComplianceAlertSpecification(Deal.class.getCanonicalName(),
        Collections.singletonList(originalDeal.getId()));

    SpecificationConfig specificationConfig = new SpecificationConfig();
    Specification<ComplianceAlert> specification = Specification.where(
        new EntitySpecification<ComplianceAlert>(complianceAlertSpecification, specificationConfig));

    List<ComplianceAlert> complianceAlerts = complianceAlertRepository.findAll(specification);
    complianceAlerts = complianceAlerts.stream().map(complianceAlertMapper::copyComplianceAlert).collect(Collectors.toList());
    complianceAlerts.forEach(complianceAlert -> {
      complianceAlert.setMonitoringTargets(Collections.singleton(secondDeal.getId()));
    });
    complianceAlerts = complianceAlertRepository.saveAll(complianceAlerts);
    complianceAlerts.stream().filter(ComplianceAlert::isActive).forEach(complianceAlertService::startRuleChecking);
  }

  public void cloneHeldHistory(Deal originalDeal, Deal secondDeal) {
    List<HeldHistory> heldHistories = originalDeal.getHeldHistories();
    heldHistories = heldHistories.stream().map(dealMapper::copyHeldHistory).collect(Collectors.toList());
    heldHistories.forEach(heldHistory -> heldHistory.setDeal(secondDeal));
    heldHistoryRepository.saveAll(heldHistories);
    secondDeal.setHeldHistories(heldHistories);
  }
}
