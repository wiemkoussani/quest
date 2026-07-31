package com.africinvest.erp.migration;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.task.MoreInformationRequest;
import com.africinvest.erp.domain.task.ValidationRequest;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.TaskStatusEnum;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.deal.DynamicDealTeamRepository;
import com.africinvest.erp.repository.deal.DynamicLifeCycleRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.task.MoreInformationRequestRepository;
import com.africinvest.erp.repository.task.ValidationRequestRepository;
import com.africinvest.erp.repository.workflow.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MigrationService implements IMigrationService {

  public static final long WORKFLOW_DEFINITION_ID = 31;

  private final DealRepository dealRepository;

  private final StatusRepository statusRepository;

  private final StatusModificationRequestRepository statusRequestRepository;

  private final TransitionItemRepository transitionItemRepository;

  private final ComplianceCheckListRepository complianceChecklistRepository;

  private final DisbursementCheckListRepository disbursementChecklistRepository;

  private final SigingCheckListRepository signingChecklistRepository;

  private final ExitCheckListRepository exitChecklistRepository;

  private final WorkflowInstanceRepository workflowInstanceRepository;

  private final ChecklistDataRepository checklistDataRepository;

  private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;

  private final DynamicLifeCycleRepository dynamicLifeCycleRepository;

  private final WorkflowDefinitionRepository workflowDefinitionRepository;

  private final TeamMemberRepository teamMemberRepository;

  private final TeamMemberInstanceRepository teamMemberInstanceRepository;

  private final DynamicDealTeamRepository dynamicDealTeamRepository;

  private final ValidationRequestRepository validationRequestRepository;
  private final MoreInformationRequestRepository moreInformationRequestRepository;
  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
  private final DocumentRepository documentRepository;
  private final CompanyRepository companyRepository;
  private DynamicValidationRequestRepository dynamicValidationRequestRepository;

  @Override
  @Transactional
  // TODO: 11/12/21 no longer needed to be deleted TBV with Omar
  public void migrateToRecentWorkflowStructure() {
    List<Deal> deals = dealRepository.findAllDeals();
    WorkflowDefinition workflowDefinition = workflowDefinitionRepository.findById(WORKFLOW_DEFINITION_ID)
        .orElse(null);
    for (Deal deal : deals) {
      System.out.println(deal.getDealName());
      // Deal deal = dealRepository.findById((long) 514);
      DynamicLifeCycle dynamicLifeCycle = new DynamicLifeCycle();
      dynamicLifeCycle.setDeal(deal);
      dynamicLifeCycle.setWorkflowDefinition(workflowDefinition);
      handleCompanyStatusMigration(deal.getCompany());
      WorkflowInstance workflowInstance = new WorkflowInstance();
      DealLifeCycle process = deal.getProcess();
      if (process != null) {
        // setting history
        HashMap<String, Date> history = new HashMap<String, Date>();
        if (process.getHistory() != null) {
          for (Entry<DealStatusEnum, Date> e : process.getHistory().entrySet()) {
            history.put(e.getKey().toString(), e.getValue());
          }
        }
        workflowInstance.setHistory(history);
        // setting current status
        DealStatus currentStatus = process.getCurrentStatus();
        Status status = new Status();
        if (currentStatus.isDead()) {
          status = statusRepository.findByLabel("Dead");
        } else if (currentStatus.getOnHold()) {
          status = statusRepository.findByLabel("On Hold");
        } else {
          status = statusRepository.findByLabel(
              generateStatusLabel(currentStatus.getName().name()));
        }
        workflowInstance.setCurrentStatus(status);
        workflowInstance = workflowInstanceRepository.save(workflowInstance);
        // setting DynamicStatusModificationRequests
        List<StatusModificationRequest> statusRequests = statusRequestRepository.findByDeal(deal);
        List<ChecklistData> checklistDataList = new ArrayList<ChecklistData>();
        for (StatusModificationRequest statusModificationRequest : statusRequests) {
          DynamicStatusModificationRequest dynamicStatusModificationRequest = new DynamicStatusModificationRequest();
          dynamicStatusModificationRequest.setApplicant(statusModificationRequest.getApplicant());
          dynamicStatusModificationRequest.setDate(statusModificationRequest.getDate());
          dynamicStatusModificationRequest.setDeal(deal);
          Status requestedStatus = statusRepository
              .findByLabel(
                  generateStatusLabel(statusModificationRequest.getRequestedStatus().name()));
          dynamicStatusModificationRequest.setRequestedStatus(requestedStatus);
          TransitionSnapshot transitionSnapshot = workflowDefinition.getTransitionSnapshot();
          TransitionItem transitionItem = transitionItemRepository
              .findByTransitionSnapshotAndSourceIdAndDestinationId(transitionSnapshot,
                  requestedStatus.getId() - 1, requestedStatus.getId());
          dynamicStatusModificationRequest.setTransitionItem(transitionItem);
          if (statusModificationRequest.getCheckList() != null) {
            ChecklistData checklistData = generateCheckListData(
                transitionItem.getChecklistInstance(),
                statusModificationRequest.getCheckList());
            checklistData.setWorkflowInstance(workflowInstance);
            checklistData = checklistDataRepository.save(checklistData);
            checklistDataList.add(checklistData);
            dynamicStatusModificationRequest.setCheckListData(checklistData);
          } else {
            dynamicStatusModificationRequest.setCheckListData(null);
          }
          dynamicStatusModificationRequest.setValidated(statusModificationRequest.getValidated());
          dynamicStatusModificationRequestRepository.save(dynamicStatusModificationRequest);
          List<ValidationRequest> validationRequestList = validationRequestRepository
              .findByStatusModificationRequest(statusModificationRequest);
          for (ValidationRequest validationRequest : validationRequestList) {
            DynamicValidationRequest dynamicValidationRequest = new DynamicValidationRequest();
            dynamicValidationRequest.setDynamicStatusModificationRequest(
                dynamicStatusModificationRequest);
            dynamicValidationRequest.setWorkflowInstance(workflowInstance);
            // dynamicValidationRequest.setValidated(validationRequest.getValidated());
            dynamicValidationRequest
                .setStatus((validationRequest.getValidated() == null) ? TaskStatusEnum.NOT_ANSWERED
                    : ((validationRequest.getValidated()) ? TaskStatusEnum.VALIDATED
                        : TaskStatusEnum.REJECTED));
            dynamicValidationRequest.setCreatedBy(validationRequest.getApplicant());
            dynamicValidationRequest.setCreationDate(validationRequest.getDate());
            dynamicValidationRequest
                .setHasMoreInformationRequest(validationRequest.isHasMoreInformationRequest());
            dynamicValidationRequest.setRejectionMessage(validationRequest.getRejectionMessage());
            dynamicValidationRequest
                .setRequestedStatus(dynamicStatusModificationRequest.getRequestedStatus());
            dynamicValidationRequest.setValidator(validationRequest.getValidator());
            dynamicValidationRequest.setArchived(validationRequest.getArchived());
            dynamicValidationRequestRepository.save(dynamicValidationRequest);
            List<MoreInformationRequest> moreInformationRequestList = moreInformationRequestRepository
                .findByValidationRequest(validationRequest);
            for (MoreInformationRequest moreInformationRequest : moreInformationRequestList) {
              DynamicMoreInformationRequest dynamicMoreInformationRequest = new DynamicMoreInformationRequest();
              dynamicMoreInformationRequest.setAnswer(moreInformationRequest.getAnswer());
              dynamicMoreInformationRequest.setRequestText(moreInformationRequest.getRequestText());
              dynamicMoreInformationRequest.setConcerned(moreInformationRequest.getConcerned());
              dynamicMoreInformationRequest.setCreatedBy(moreInformationRequest.getApplicant());
              dynamicMoreInformationRequest.setDynamicValidationRequest(dynamicValidationRequest);
              dynamicMoreInformationRequest.setCreationDate(moreInformationRequest.getDate());
              dynamicMoreInformationRequest.setCurrentMoreInformationRequest(
                  moreInformationRequest.isCurrentMoreInformationRequest());
              dynamicMoreInformationRequest.setArchived(moreInformationRequest.getArchived());
              dynamicMoreInformationRequestRepository.save(dynamicMoreInformationRequest);
            }

          }
        }
        workflowInstance.setChecklists(checklistDataList);
        workflowInstance = workflowInstanceRepository.save(workflowInstance);
        dynamicLifeCycle.setWorkflowInstance(workflowInstance);
        dynamicLifeCycle = dynamicLifeCycleRepository.save(dynamicLifeCycle);
        deal.setDynamicLifeCycle(dynamicLifeCycle);
        DynamicDealTeam dynamicDealTeam = new DynamicDealTeam();
        dynamicDealTeam.setTeamDefinition(workflowDefinition.getTeamDefinition());
        List<TeamMemberInstance> teamMemberInstanceList = new ArrayList<>();
        DealTeam dealTeam = deal.getTeam();
        if (dealTeam != null) {
          createTeamMemberInstance(dealTeam.getExecutiveManager(),
              teamMemberRepository.findFirstByLabelOrderByIdDesc("Executive manager"),
              dynamicDealTeam,
              teamMemberInstanceList);

          createTeamMemberInstance(dealTeam.getTeamLead(),
              teamMemberRepository.findFirstByLabelOrderByIdDesc("Team lead"), dynamicDealTeam,
              teamMemberInstanceList);

          for (AIUser concreteUser : dealTeam.getInvestmentOfficers()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Investment Officers"),
                dynamicDealTeam, teamMemberInstanceList);
          }

          createTeamMemberInstance(dealTeam.getLegalOfficer(),
              teamMemberRepository.findFirstByLabelOrderByIdDesc("Legal officer"), dynamicDealTeam,
              teamMemberInstanceList);

          createTeamMemberInstance(dealTeam.getEsgOfficer(),
              teamMemberRepository.findFirstByLabelOrderByIdDesc("ESG officer"), dynamicDealTeam,
              teamMemberInstanceList);

          createTeamMemberInstance(dealTeam.getFundOfficer(),
              teamMemberRepository.findFirstByLabelOrderByIdDesc("Fund officer"), dynamicDealTeam,
              teamMemberInstanceList);

          createTeamMemberInstance(dealTeam.getComplianceOfficer(),
              teamMemberRepository.findFirstByLabelOrderByIdDesc("Compliance officer"),
              dynamicDealTeam,
              teamMemberInstanceList);

          for (AIUser concreteUser : dealTeam.getSourcing()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Sourcing"), dynamicDealTeam,
                teamMemberInstanceList);
          }

          for (AIUser concreteUser : dealTeam.getDueDiligence()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Due diligence"),
                dynamicDealTeam,
                teamMemberInstanceList);
          }

          for (AIUser concreteUser : dealTeam.getExecution()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Execution"), dynamicDealTeam,
                teamMemberInstanceList);
          }

          for (AIUser concreteUser : dealTeam.getExit()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Exit"), dynamicDealTeam,
                teamMemberInstanceList);
          }

          for (AIUser concreteUser : dealTeam.getMonitoring()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Monitoring"), dynamicDealTeam,
                teamMemberInstanceList);
          }

          for (AIUser concreteUser : dealTeam.getBoardRepresentatives()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc("Board representatives"),
                dynamicDealTeam, teamMemberInstanceList);
          }

          for (AIUser concreteUser : dealTeam.getBoardRepresentativesBackup()) {
            createTeamMemberInstance(concreteUser,
                teamMemberRepository.findFirstByLabelOrderByIdDesc(
                    "Board representatives (Backup)"),
                dynamicDealTeam, teamMemberInstanceList);
          }

        }
        teamMemberInstanceRepository.saveAll(teamMemberInstanceList);
        dynamicDealTeam.setTeamMembers(teamMemberInstanceList);
        dynamicDealTeamRepository.save(dynamicDealTeam);
        deal.setDynamicDealTeam(dynamicDealTeam);
        dealRepository.save(deal);
      } else {
        System.out.println("deaaaaaaaal" + deal.getId());
      }
    }
    List<Company> companyNotRelatedToDeal = companyRepository.findAllByDynamicCompanyStatusIsNull();
    for (Company company : companyNotRelatedToDeal) {
      handleCompanyStatusMigration(company);
    }
  }

  private void handleCompanyStatusMigration(Company company) {
    if (company.getCompanyStatus() != null) {
      switch (company.getCompanyStatus()) {
        case DEAD:
          company.setDynamicCompanyStatus(CompanyDynamicStatusEnum.PIPELINE);
          break;
        case EXITED:
          company.setDynamicCompanyStatus(CompanyDynamicStatusEnum.EXITED);
          break;
        case IN_PORTFOLIO:
          company.setDynamicCompanyStatus(CompanyDynamicStatusEnum.IN_PORTFOLIO);
          break;
        case PIPELINE:
          company.setDynamicCompanyStatus(CompanyDynamicStatusEnum.PIPELINE);
          break;
        default:
          break;
      }
      companyRepository.save(company);
    }

  }

  private ChecklistData generateCheckListData(ChecklistInstance checklistInstance,
      CheckList checkList) {
    ChecklistData checklistData = new ChecklistData();
    checklistData.setChecklistInstance(checklistInstance);
    switch (checkList.getType()) {
      case COMPLIANCECHECKLIST:
        ComplianceCheckList complCheckList = complianceChecklistRepository.findById(
            checkList.getId()).orElse(null);
        List<String> complianceItemsData = generateComplianceStringData(complCheckList);
        checklistData.setSubmission(generateComplianceSubmission(complianceItemsData));
        List<Document> cdocs = new ArrayList<>();
        for (Document doc : complCheckList.getDocuments()) {
          cdocs.add(new Document(doc.getName(), doc.getUniqueName(), doc.getPath()));
        }
        cdocs = (List<Document>) documentRepository.saveAll(cdocs);
        checklistData.setDocuments(cdocs);
        break;
      case DISBURSEMENTCHECKLIST:
        DisbursementCheckList disbCheckList = disbursementChecklistRepository.findById(
            checkList.getId()).orElse(null);
        List<String> disbursementItemsData = generateDisbursementStringData(disbCheckList);
        checklistData.setSubmission(generateDisbursementSubmission(disbursementItemsData));
        List<Document> ddocs = new ArrayList<>();
        for (Document doc : disbCheckList.getDocuments()) {
          ddocs.add(new Document(doc.getName(), doc.getUniqueName(), doc.getPath()));
        }
        ddocs = (List<Document>) documentRepository.saveAll(ddocs);
        checklistData.setDocuments(ddocs);
        break;
      case EXITCHECKLIST:
        ExitCheckList exitCheckList = exitChecklistRepository.findById(checkList.getId())
            .orElse(null);
        List<String> exitItemsData = generateExitStringData(exitCheckList);
        checklistData.setSubmission(generateExitSubmission(exitItemsData));
        List<Document> edocs = new ArrayList<>();
        for (Document doc : exitCheckList.getDocuments()) {
          edocs.add(new Document(doc.getName(), doc.getUniqueName(), doc.getPath()));
        }
        edocs = (List<Document>) documentRepository.saveAll(edocs);
        checklistData.setDocuments(edocs);
        break;
      case SIGINGCHECKLIST:
        SigingCheckList signCheckList = signingChecklistRepository.findById(checkList.getId())
            .orElse(null);
        List<String> signingItemsData = generateSigningStringData(signCheckList);
        checklistData.setSubmission(generateSigningSubmission(signingItemsData));
        List<Document> sdocs = new ArrayList<>();
        for (Document doc : signCheckList.getDocuments()) {
          sdocs.add(new Document(doc.getName(), doc.getUniqueName(), doc.getPath()));
        }
        sdocs = (List<Document>) documentRepository.saveAll(sdocs);
        checklistData.setDocuments(sdocs);
        break;
    }
    checklistData.setSubmissionTime(new Date());
    return checklistData;
  }

  private List<String> generateComplianceStringData(ComplianceCheckList complCheckList) {
    List<String> data = new ArrayList<>();
    data.add(new Response(
        complCheckList.getConflictsOfInterestsWithOtherFundsUnderManagement()).toString());
    data.add(new Response(
        complCheckList.getConflictsOfInterestsWithOtherInvesteeCompanies()).toString());
    data.add(
        new Response(complCheckList.getConflictsOfInterestsWithMembersOfTheStaff()).toString());
    data.add(new Response(
        complCheckList.getConflictsOfInterestsWithLPsOfFundsUnderManagement()).toString());
    data.add(new Response(complCheckList.getConflictsOfInterestsWithOther()).toString());
    data.add(generateCommaString(
        (complCheckList.getKycRisk() != null) ? complCheckList.getKycRisk().name() : ""));
    data.add(new Response(complCheckList.getWasAnInternetResearchMade()).toString());
    data.add(new Response(complCheckList.getWasWorldComplianceResearchMade()).toString());
    data.add(new Response(
        complCheckList.getComplianceRiskAssessmentWithReputationOfSponsors()).toString());
    data.add(new Response(
        complCheckList.getComplianceRiskAssessmentWithReputationOfManagers()).toString());
    data.add(new Response(
        complCheckList.getComplianceRiskAssessmentWithProperIdentification()).toString());
    data.add(
        new Response(complCheckList.getComplianceRiskAssessmentWithExistenceOfPEP()).toString());
    data.add(new Response(complCheckList.getComplianceRiskAssessmentWithOther()).toString());
    data.add(
        generateCommaString(complCheckList.getElaborateOnNatureOfPotentialConflictsOfInterest()));
    data.add(generateCommaString(
        complCheckList.getProposedWaysToDealWithPotentialConflictOfInterests()));
    data.add(generateCommaString(complCheckList.getNameOfUBOsOwningMoreThan10PercentOfCapital()));
    data.add(generateCommaString(complCheckList.getFindingsAboutCompany()));
    data.add(generateCommaString(complCheckList.getReputationalKYCIssues()));
    data.add(generateCommaString(complCheckList.getPepIssues()));
    data.add(generateCommaString(
        complCheckList.getComplianceIssuesMustBeAddressedBeforeTheFinalClearance()));
    data.add(generateCommaString(complCheckList.getWhatAreTheFundCountryLimits()));
    data.add(generateCommaString(complCheckList.getWhatIsTheFundSectorLimit()));
    data.add(generateCommaString(complCheckList.getWhatAreTheFundMinimumAndMaximumTickets()));
    data.add(generateCommaString(
        complCheckList.getMaximumAllowedPercentForSingleInvestmentPerTotalFundsSize()));
    data.add(
        generateCommaString(complCheckList.getWhatAreTheRulesForCoCrossInvestmentForTheFund()));
    data.add(generateCommaString(
        complCheckList.getDoesInvestmentImplyDirectlyOrIndirectlyAnyProhibitedActivity()));
    data.add(generateCommaString((complCheckList.getEnvironmentalClassification() != null)
        ? complCheckList.getEnvironmentalClassification().name()
        : ""));
    data.add(generateCommaString((complCheckList.getGovernanceClassification() != null)
        ? complCheckList.getGovernanceClassification().name()
        : ""));
    data.add(
        generateCommaString(complCheckList.getClearanceMustBeAddressedBeforeTheFinalClearance()));
    if (complCheckList.getClearanceDate() != null) {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
      sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
      Calendar c = Calendar.getInstance();
      c.setTime(complCheckList.getClearanceDate());
      c.set(Calendar.HOUR_OF_DAY, 12);
      data.add(generateCommaString(sdf.format(c.getTime())));
    } else {
      data.add("\" \"");
    }
    data.add(generateCommaString(
        (complCheckList.getClearance() != null) ? complCheckList.getClearance().name() : ""));
    data.add(generateCommaString(complCheckList.getComplianceOfficerName()));
    data.add(generateCommaString(complCheckList.getInvestmentOfficerName()));
    return data;
  }

  private String generateComplianceSubmission(List<String> itemsData) {
    return "{\"ChecklistItem1581416892606\" : " + itemsData.get(0)
        + ",\"ChecklistItem1581416907074\" : "
        + itemsData.get(1) + ",\"ChecklistItem1581416918809\" : " + itemsData.get(2)
        + ",\"ChecklistItem1581416938346\" : " + itemsData.get(3)
        + ",\"ChecklistItem1581416949776\" : "
        + itemsData.get(4) + ",\"Dropdown1581416974825\" : " + itemsData.get(5)
        + ",\"ChecklistItem1581417023105\" : " + itemsData.get(6)
        + ",\"ChecklistItem1581417027799\" : "
        + itemsData.get(7) + ",\"ChecklistItem1581417043349\" : " + itemsData.get(8)
        + ",\"ChecklistItem1581417066040\" : " + itemsData.get(9)
        + ",\"ChecklistItem1581417077880\" : "
        + itemsData.get(10) + ",\"ChecklistItem1581417088686\" : " + itemsData.get(11)
        + ",\"ChecklistItem1581417099210\" : " + itemsData.get(12)
        + ",\"FroalaTextarea1581417118863\" : "
        + itemsData.get(13) + ",\"FroalaTextarea1581417141505\" : " + itemsData.get(14)
        + ",\"FroalaTextarea1581417211951\" : " + itemsData.get(15)
        + ",\"FroalaTextarea1581417217195\" : "
        + itemsData.get(16) + ",\"FroalaTextarea1581417234387\" : " + itemsData.get(17)
        + ",\"FroalaTextarea1581417239207\" : " + itemsData.get(18)
        + ",\"FroalaTextarea1581417261227\" : "
        + itemsData.get(19) + ",\"FroalaTextarea1581417305909\" : " + itemsData.get(20)
        + ",\"FroalaTextarea1581417312387\" : " + itemsData.get(21)
        + ",\"FroalaTextarea1581417334737\" : "
        + itemsData.get(22) + ",\"FroalaTextarea1581417349900\" : " + itemsData.get(23)
        + ",\"FroalaTextarea1581417369765\" : " + itemsData.get(24)
        + ",\"FroalaTextarea1581417385487\" : "
        + itemsData.get(25) + ",\"Dropdown1581417456854\" : " + itemsData.get(26)
        + ",\"Dropdown1581417488151\" : " + itemsData.get(27)
        + ",\"FroalaTextarea1581417585734\" : "
        + itemsData.get(28) + ",\"Date1581417612916\" : " + itemsData.get(29)
        + ",\"Dropdown1581417627937\" : "
        + itemsData.get(30) + ",\"InputTextComponent1581417740413\" : " + itemsData.get(31)
        + ",\"InputTextComponent1581417752571\" : " + itemsData.get(32) + "}";
  }

  private List<String> generateDisbursementStringData(DisbursementCheckList disbCheckList) {
    List<String> data = new ArrayList<>();
    data.add(new Response(disbCheckList.getSigningCheckList()).toString());
    data.add(new Response(disbCheckList.getIndexOriginals()).toString());
    data.add(new Response(disbCheckList.getMostRecentSignedAnnualAuditCheckList()).toString());
    data.add(new Response(disbCheckList.getScannedCopiesOfSignedAgreementsMentioned()).toString());
    data.add(new Response(disbCheckList.getBankStampOnShareholderLoanAgreement()).toString());
    data.add(new Response(disbCheckList.getOriginalLetterFromBank()).toString());
    data.add(
        new Response(disbCheckList.getFundOfficerBankVerifyBankAccountDetailsPhone()).toString());
    data.add(new Response(disbCheckList.getOriginalLetterFromShareholder()).toString());
    data.add(new Response(
        disbCheckList.getMinutesOfExtraordinaryGeneralMeetingOfShareholders()).toString());
    data.add(new Response(disbCheckList.getMinutesOfBoardOfDirectorsMeetings()).toString());
    data.add(new Response(disbCheckList.getSpecialReportOfAuditor()).toString());
    data.add(new Response(
        disbCheckList.getMinutesOfBoardOfDirectorsMeetingShareholdersMeeting()).toString());
    data.add(new Response(disbCheckList.getDocumentShowingThatPreEmptiveRightClause()).toString());
    data.add(new Response(
        disbCheckList.getMinutesOfBoardOfApprovingTheBondsPrefSharesIssue()).toString());
    data.add(new Response(
        disbCheckList.getCopyOfMemorandumOrArticlesOfAssociationOfCompany()).toString());
    data.add(new Response(
        disbCheckList.getOrganizationalChartOrLegalStructureOfCompanyPrinted()).toString());
    data.add(new Response(
        disbCheckList.getOwnershipStructureOfCompanyPrintedOnItsLetterhead()).toString());
    data.add(new Response(disbCheckList.getListOfDirectorsAndSignatories()).toString());
    data.add(new Response(
        disbCheckList.getCopyOfMemorandumOrArticlesOfAssociationOfShareholder()).toString());
    data.add(new Response(
        disbCheckList.getOrganizationalChartOrLegalStructureOfShareholder()).toString());
    data.add(new Response(
        disbCheckList.getOwnershipStructureOfShareholderPrintedOnItsLetterhead()).toString());
    data.add(
        new Response(disbCheckList.getOriginalCertifiedCopyOfCurrentValidPassport()).toString());
    data.add(
        new Response(disbCheckList.getApplicableToSignatoriesLegalRepresentativesOfProjectCompany())
            .toString());
    data.add(new Response(
        disbCheckList.getOriginalCertifiedCopyOfCurrentValidPassportForDicrector()).toString());
    data.add(
        new Response(disbCheckList.getProofOfAddressRecentUtilityBillOrBankStatement()).toString());
    data.add(
        new Response(disbCheckList.getApplicableToSignatoriesLegalRepresentatives()).toString());
    data.add(new Response(
        disbCheckList.getCpAttachedAsScheduleOneHaveBeenAllClearedListOfCPs()).toString());
    data.add(new Response(disbCheckList.getListOfCPs()).toString());
    if (disbCheckList.getDropDeadDate() != null) {
      SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
      sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
      Calendar c = Calendar.getInstance();
      c.setTime(disbCheckList.getDropDeadDate());
      c.set(Calendar.HOUR_OF_DAY, 12);
      data.add(generateCommaString(sdf.format(c.getTime())));
    } else {
      data.add("\" \"");
    }
    data.add(
        new Response(disbCheckList.getIsDisbursementAmountEqualToAmountApprovedByIC()).toString());
    data.add(new Response(
        disbCheckList.getDisbursementSheetPrintedFromInformationSystemProvingPortfolio())
        .toString());
    data.add(new Response(disbCheckList.getHasThereBeenAnyMaterialAdverseEvent()).toString());
    data.add(new Response(
        disbCheckList.getCheckThatSecondOrSubsequentRoundInvestmentAmountIsCovered()).toString());
    return data;
  }

  private String generateDisbursementSubmission(List<String> disbursementItemsData) {
    return "{\"ChecklistItem1581409856568\" : " + disbursementItemsData.get(0)
        + ",\"ChecklistItem1581409859349\" : " + disbursementItemsData.get(1)
        + ",\"ChecklistItem1581409864997\" : " + disbursementItemsData.get(2)
        + ",\"ChecklistItem1581409943225\" : " + disbursementItemsData.get(3)
        + ",\"ChecklistItem1581409948351\" : " + disbursementItemsData.get(4)
        + ",\"ChecklistItem1581409969366\" : " + disbursementItemsData.get(5)
        + ",\"ChecklistItem1581409984565\" : " + disbursementItemsData.get(6)
        + ",\"ChecklistItem1581409996398\" : " + disbursementItemsData.get(7)
        + ",\"ChecklistItem1581410058249\" : " + disbursementItemsData.get(8)
        + ",\"ChecklistItem1581410071159\" : " + disbursementItemsData.get(9)
        + ",\"ChecklistItem1581410082479\" : " + disbursementItemsData.get(10)
        + ",\"ChecklistItem1581410103222\" : " + disbursementItemsData.get(11)
        + ",\"ChecklistItem1581410124752\" : " + disbursementItemsData.get(12)
        + ",\"ChecklistItem1581410137071\" : " + disbursementItemsData.get(13)
        + ",\"ChecklistItem1581416144069\" : " + disbursementItemsData.get(14)
        + ",\"ChecklistItem1581416186735\" : " + disbursementItemsData.get(15)
        + ",\"ChecklistItem1581416199893\" : " + disbursementItemsData.get(16)
        + ",\"ChecklistItem1581416230668\" : " + disbursementItemsData.get(17)
        + ",\"ChecklistItem1581416256956\" : " + disbursementItemsData.get(18)
        + ",\"ChecklistItem1581416281196\" : " + disbursementItemsData.get(19)
        + ",\"ChecklistItem1581416296561\" : " + disbursementItemsData.get(20)
        + ",\"ChecklistItem1581416312355\" : " + disbursementItemsData.get(21)
        + ",\"ChecklistItem1581416340255\" : " + disbursementItemsData.get(22)
        + ",\"ChecklistItem1581416362437\" : " + disbursementItemsData.get(23)
        + ",\"ChecklistItem1581416384004\" : " + disbursementItemsData.get(24)
        + ",\"ChecklistItem1581416456794\" : " + disbursementItemsData.get(25)
        + ",\"ChecklistItem1581416487264\" : " + disbursementItemsData.get(26)
        + ",\"ChecklistItem1581416506908\" : " + disbursementItemsData.get(27)
        + ",\"Date1581416524766\" : "
        + disbursementItemsData.get(28) + ",\"ChecklistItem1581416539949\" : "
        + disbursementItemsData.get(29)
        + ",\"ChecklistItem1581416552556\" : " + disbursementItemsData.get(30)
        + ",\"ChecklistItem1581416567663\" : " + disbursementItemsData.get(31)
        + ",\"ChecklistItem1581416593037\" : " + disbursementItemsData.get(32) + "}";
  }

  private List<String> generateExitStringData(ExitCheckList exitCheckList) {
    List<String> data = new ArrayList<>();
    data.add(new Response(exitCheckList.getSignedAndClearedSigningCheckList()).toString());
    data.add(new Response(exitCheckList.getSignedAndClearedDisbursementCheckList()).toString());
    data.add(new Response(exitCheckList.getSignedPreviousAuditCheckList()).toString());
    data.add(new Response(exitCheckList.getIndexOfFiledPaperOriginals()).toString());
    data.add(new Response(exitCheckList.getExitTermSheetLetterOfIntent()).toString());
    data.add(new Response(exitCheckList.getExitAgreement()).toString());
    data.add(new Response(exitCheckList.getLetterOfResignationFromTheBoard()).toString());
    data.add(new Response(exitCheckList.getTerminationLetterForShareholdersAgreement()).toString());
    data.add(new Response(exitCheckList.getExternalLegalAndFinancialDDReport()).toString());
    data.add(new Response(exitCheckList.getLegalOpinion()).toString());
    data.add(new Response(
        exitCheckList.getSignedInvestmentCommitteeMinutesApprovingTheExit()).toString());
    data.add(new Response(
        exitCheckList.getSignedMinutesOfBoardOfDirectorsOfFundApprovingTheExit()).toString());
    data.add(new Response(
        exitCheckList.getApprovalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest()).toString());
    data.add(
        new Response(exitCheckList.getApprovalOfLegalDepartmentOnFinalWordVersions()).toString());
    data.add(
        new Response(exitCheckList.getKycAndComplianceCheckListOnTheBuyerOfOurShares()).toString());
    data.add(
        new Response(exitCheckList.getCopyOfMemorandumOrArticlesOfAssociationOfBuyer()).toString());
    data.add(
        new Response(exitCheckList.getOrganizationalChartOrLegalStructureOfBuyer()).toString());
    data.add(new Response(
        exitCheckList.getOwnershipStructureOfBuyerPrintedOnItsLetterhead()).toString());
    data.add(
        new Response(exitCheckList.getOriginalCertifiedCopyOfCurrentValidPassport()).toString());
    data.add(
        new Response(exitCheckList.getProofOfAddressRecentUtilityBillOrBankStatement()).toString());
    data.add(generateStringFromList(exitCheckList.getConditionsPrecedent()));
    data.add(generateStringFromList(exitCheckList.getConditionsSubsequent()));
    data.add(generateStringFromList(exitCheckList.getEarnOut()));
    return data;
  }

  private String generateExitSubmission(List<String> exitItemsData) {
    return "{\"ChecklistItem1581419919890\" : " + exitItemsData.get(0)
        + ",\"ChecklistItem1581419929162\" : "
        + exitItemsData.get(1) + ",\"ChecklistItem1581419960892\" : " + exitItemsData.get(2)
        + ",\"ChecklistItem1581419976205\" : " + exitItemsData.get(3)
        + ",\"ChecklistItem1581419990766\" : "
        + exitItemsData.get(4) + ",\"ChecklistItem1581420003631\" : " + exitItemsData.get(5)
        + ",\"ChecklistItem1581420008115\" : " + exitItemsData.get(6)
        + ",\"ChecklistItem1581420021027\" : "
        + exitItemsData.get(7) + ",\"ChecklistItem1581420042521\" : " + exitItemsData.get(8)
        + ",\"ChecklistItem1581420064415\" : " + exitItemsData.get(9)
        + ",\"ChecklistItem1581420091732\" : "
        + exitItemsData.get(10) + ",\"ChecklistItem1581420096778\" : " + exitItemsData.get(11)
        + ",\"ChecklistItem1581420108259\" : " + exitItemsData.get(12)
        + ",\"ChecklistItem1581420124547\" : "
        + exitItemsData.get(13) + ",\"ChecklistItem1581420141385\" : " + exitItemsData.get(14)
        + ",\"ChecklistItem1581420154510\" : " + exitItemsData.get(15)
        + ",\"ChecklistItem1581420159800\" : "
        + exitItemsData.get(16) + ",\"ChecklistItem1581420172713\" : " + exitItemsData.get(17)
        + ",\"ChecklistItem1581420191272\" : " + exitItemsData.get(18)
        + ",\"ChecklistItem1581420201874\" : "
        + exitItemsData.get(19) + ",\"MultiInputTextComponent1581420218725\" : "
        + exitItemsData.get(20)
        + ",\"MultiInputTextComponent1581420247388\" : " + exitItemsData.get(21)
        + ",\"MultiInputTextComponent1581420262430\" : " + exitItemsData.get(22) + "}";
  }

  private List<String> generateSigningStringData(SigingCheckList signCheckList) {
    List<String> data = new ArrayList<>();
    data.add(new Response(signCheckList.getComplianceCheckList()).toString());
    data.add(new Response(signCheckList.getDdRequestList()).toString());
    data.add(new Response(signCheckList.getCertificateOfIncorporation()).toString());
    data.add(new Response(signCheckList.getCertificateOfNonBankruptcy()).toString());
    data.add(new Response(signCheckList.getBylaws()).toString());
    data.add(
        new Response(signCheckList.getShareholdersRegisterAndHistoryOfCapitalChanges()).toString());
    data.add(new Response(signCheckList.getCertificateOfGoodStanding()).toString());
    data.add(new Response(signCheckList.getTaxRegistration()).toString());
    data.add(new Response(signCheckList.getCertificateFromAPI()).toString());
    data.add(new Response(signCheckList.getExistingShareholdersAgreement()).toString());
    data.add(new Response(signCheckList.getRegulatoryLicenses()).toString());
    data.add(new Response(
        signCheckList.getMinutesOfTheConstitutiveFirstShareholdersMeeting()).toString());
    data.add(new Response(
        signCheckList.getMinutesOfOrdinaryGeneralMeetingsForTheLastTreeYears()).toString());
    data.add(new Response(
        signCheckList.getMinutesOfExtraordinaryGeneralMeetingsForTheLastTreeYears()).toString());
    data.add(new Response(signCheckList.getBoardMinutesForTheLastTreeYears()).toString());
    data.add(new Response(signCheckList.getMaterialCommercialAgreements()).toString());
    data.add(new Response(signCheckList.getMaterialFinancingAgreement()).toString());
    data.add(new Response(signCheckList.getSignedAuditorsReportsForTheLastTreeYears()).toString());
    data.add(new Response(signCheckList.getExternalLegalAndFinancialDDReport()).toString());
    data.add(new Response(signCheckList.getNda()).toString());
    data.add(new Response(signCheckList.getTermSheetLetterOfIntent()).toString());
    data.add(new Response(signCheckList.getInvestmentAgreement()).toString());
    data.add(new Response(signCheckList.getShareholdersAgreement()).toString());
    data.add(new Response(signCheckList.getShareSubscriptionAgreement()).toString());
    data.add(new Response(signCheckList.getShareholderLoanAgreement()).toString());
    data.add(new Response(signCheckList.getSharePurchaseAgreement()).toString());
    data.add(
        new Response(signCheckList.getAssetsAndLiabilityGuaranteeIndemnityAgreement()).toString());
    data.add(new Response(signCheckList.getPutOptionAgreement()).toString());
    data.add(new Response(signCheckList.getSharePledgeAgreement()).toString());
    data.add(
        new Response(signCheckList.getProxiesAndPowerOfAttorneyForSigningParties()).toString());
    data.add(new Response(signCheckList.getOtherImportantAgreement()).toString());
    data.add(new Response(
        signCheckList.getLegalOpinionCoveringRepatriationOfProceedsOfTheInvestment()).toString());
    data.add(new Response(signCheckList.getScreeningMemo()).toString());
    data.add(new Response(signCheckList.getInvestmentProposal()).toString());
    data.add(new Response(
        signCheckList.getInvestmentCommitteeMinutesApprovingTheInvestment()).toString());
    data.add(new Response(signCheckList.getInvestmentDecisionAndAuthorization()).toString());
    data.add(new Response(signCheckList.getMinutesOfTheBoardOfDirectorsOfTheFund()).toString());
    data.add(new Response(
        signCheckList.getApprovalOfTheAdvisoryCommitteeInCaseOfConflictOfInterest()).toString());
    data.add(new Response(
        signCheckList.getEmailOfApprovalOfLegalDepartmentOnfinalWordVersions()).toString());
    data.add(new Response(signCheckList.getConformityWithTermSheetAndICApproval()).toString());
    data.add(new Response(signCheckList.getIntegrityDueDiligenceQuestionnaire()).toString());
    data.add(new Response(signCheckList.getRiskAssessment()).toString());
    data.add(new Response(signCheckList.getHarmfulTaxRegime()).toString());
    data.add(new Response(signCheckList.getEAndSQuestionnaireAndDDReport()).toString());
    data.add(new Response(signCheckList.getCorporateGovernanceQuestionnaire()).toString());
    data.add(new Response(signCheckList.getCppQuestionnaire()).toString());
    data.add(new Response(signCheckList.getEsgDDReport()).toString());
    data.add(new Response(signCheckList.getEsgRequirementsAnnex()).toString());
    data.add(new Response(signCheckList.getKycFormForALegalEntity()).toString());
    data.add(new Response(signCheckList.getCertificateOfIncorporationPostInvestment()).toString());
    data.add(new Response(
        signCheckList.getCopyOfTheMemorandumOrArticlesOfAssociationOfTheCompany()).toString());
    data.add(new Response(signCheckList.getCopyOfTheLatestAuditedReport()).toString());
    data.add(new Response(signCheckList.getTheOwnershipStructureOfTheCompanySigned()).toString());
    data.add(new Response(
        signCheckList.getAChartThatDescribesTheLegalStructureOfTheProject()).toString());
    data.add(new Response(
        signCheckList.getCertificateOfIncorporationOfEachLegalEntityHolding()).toString());
    data.add(new Response(signCheckList.getCopyOfTheWrittenAuthorization()).toString());
    data.add(new Response(signCheckList.getTheUltimateBeneficiaryOwners()).toString());
    data.add(new Response(signCheckList.getTheLegalRepresentatives()).toString());
    return data;
  }

  private String generateSigningSubmission(List<String> signingItemsData) {
    return "{\"ChecklistItem1581418007004\" : " + signingItemsData.get(0)
        + ",\"ChecklistItem1581418046151\" : "
        + signingItemsData.get(1) + ",\"ChecklistItem1581418086495\" : " + signingItemsData.get(2)
        + ",\"ChecklistItem1581418106859\" : " + signingItemsData.get(3)
        + ",\"ChecklistItem1581418110832\" : "
        + signingItemsData.get(4) + ",\"ChecklistItem1581418122210\" : " + signingItemsData.get(5)
        + ",\"ChecklistItem1581418133247\" : " + signingItemsData.get(6)
        + ",\"ChecklistItem1581418144756\" : "
        + signingItemsData.get(7) + ",\"ChecklistItem1581418160706\" : " + signingItemsData.get(8)
        + ",\"ChecklistItem1581418171815\" : " + signingItemsData.get(9)
        + ",\"ChecklistItem1581418192740\" : "
        + signingItemsData.get(10) + ",\"ChecklistItem1581418203815\" : " + signingItemsData.get(11)
        + ",\"ChecklistItem1581418214627\" : " + signingItemsData.get(12)
        + ",\"ChecklistItem1581418227466\" : "
        + signingItemsData.get(13) + ",\"ChecklistItem1581418240860\" : " + signingItemsData.get(14)
        + ",\"ChecklistItem1581418253689\" : " + signingItemsData.get(15)
        + ",\"ChecklistItem1581418261064\" : "
        + signingItemsData.get(16) + ",\"ChecklistItem1581418273631\" : " + signingItemsData.get(17)
        + ",\"ChecklistItem1581418288508\" : " + signingItemsData.get(18)
        + ",\"ChecklistItem1581418400625\" : "
        + signingItemsData.get(19) + ",\"ChecklistItem1581418405460\" : " + signingItemsData.get(20)
        + ",\"ChecklistItem1581418424149\" : " + signingItemsData.get(21)
        + ",\"ChecklistItem1581418435071\" : "
        + signingItemsData.get(22) + ",\"ChecklistItem1581418451597\" : " + signingItemsData.get(23)
        + ",\"ChecklistItem1581418521320\" : " + signingItemsData.get(24)
        + ",\"ChecklistItem1581418538256\" : "
        + signingItemsData.get(25) + ",\"ChecklistItem1581418551553\" : " + signingItemsData.get(26)
        + ",\"ChecklistItem1581418570966\" : " + signingItemsData.get(27)
        + ",\"ChecklistItem1581418582778\" : "
        + signingItemsData.get(28) + ",\"ChecklistItem1581418592939\" : " + signingItemsData.get(29)
        + ",\"ChecklistItem1581418605006\" : " + signingItemsData.get(30)
        + ",\"ChecklistItem1581418617779\" : "
        + signingItemsData.get(31) + ",\"ChecklistItem1581418758548\" : " + signingItemsData.get(32)
        + ",\"ChecklistItem1581418764115\" : " + signingItemsData.get(33)
        + ",\"ChecklistItem1581418782318\" : "
        + signingItemsData.get(34) + ",\"ChecklistItem1581418795331\" : " + signingItemsData.get(35)
        + ",\"ChecklistItem1581418808013\" : " + signingItemsData.get(36)
        + ",\"ChecklistItem1581418825795\" : "
        + signingItemsData.get(37) + ",\"ChecklistItem1581418838772\" : " + signingItemsData.get(38)
        + ",\"ChecklistItem1581418848773\" : " + signingItemsData.get(39)
        + ",\"ChecklistItem1581418934318\" : "
        + signingItemsData.get(40) + ",\"ChecklistItem1581418938492\" : " + signingItemsData.get(41)
        + ",\"ChecklistItem1581418957850\" : " + signingItemsData.get(42)
        + ",\"ChecklistItem1581418982922\" : "
        + signingItemsData.get(43) + ",\"ChecklistItem1581418987889\" : " + signingItemsData.get(44)
        + ",\"ChecklistItem1581419000579\" : " + signingItemsData.get(45)
        + ",\"ChecklistItem1581419018195\" : "
        + signingItemsData.get(46) + ",\"ChecklistItem1581419023045\" : " + signingItemsData.get(47)
        + ",\"ChecklistItem1581419071856\" : " + signingItemsData.get(48)
        + ",\"ChecklistItem1581419076638\" : "
        + signingItemsData.get(49) + ",\"ChecklistItem1581419284457\" : " + signingItemsData.get(50)
        + ",\"ChecklistItem1581419308883\" : " + signingItemsData.get(51)
        + ",\"ChecklistItem1581419321366\" : "
        + signingItemsData.get(52) + ",\"ChecklistItem1581419336355\" : " + signingItemsData.get(53)
        + ",\"ChecklistItem1581419341555\" : " + signingItemsData.get(54)
        + ",\"ChecklistItem1581419366433\" : "
        + signingItemsData.get(55) + ",\"ChecklistItem1581419378776\" : " + signingItemsData.get(56)
        + ",\"ChecklistItem1581419456830\" : " + signingItemsData.get(57) + "}";
  }

  private String generateStatusLabel(String label) {
    String res = null;
    String[] words = label.split("_");
    for (String word : words) {
      String lowerCaseWord = word.toLowerCase();
      word = lowerCaseWord.substring(0, 1).toUpperCase() + lowerCaseWord.substring(1);
    }
    res = StringUtils.join(words, " ");
    return res;
  }

  private String generateCommaString(String string) {
    return string != null ? "\"" + string + "\"" : "\"\"";
  }

  private String generateStringFromList(List<String> list) {
    String res = "[";
    List<String> resList = new ArrayList<>();
    for (String string : list) {
      resList.add(generateCommaString(string));
    }
    res = res + StringUtils.join(resList, ",") + "]";
    return res;
  }

  private void createTeamMemberInstance(AIUser concreteUser, TeamMember teamMember,
      DynamicDealTeam dynamicDealTeam,
      List<TeamMemberInstance> teamMemberInstanceList) {
    if (concreteUser != null) {
      TeamMemberInstance result = new TeamMemberInstance();
      result.setDynamicDealTeam(dynamicDealTeam);
      result.setTeamMember(teamMember);
      result.setConcreteUser(concreteUser);
      teamMemberInstanceList.add(result);
    }
  }

  private static class Response {

    String response;
    String comment;

    public Response(CheckListItem item) {
      if (item != null) {
        this.response = item.getResponse().name();
        this.comment = item.getComment();
      } else {
        this.response = "YES";
        this.comment = "";
      }
    }

    public String getResponse() {
      return response;
    }

    public void setResponse(String response) {
      this.response = response;
    }

    public String getComment() {
      return comment;
    }

    public void setComment(String comment) {
      this.comment = comment;
    }

    @Override
    public String toString() {
      return String.format(
          "{\"response\":\"" + this.response + "\",\"comment\":\"" + this.comment + "\"}");
    }
  }
}
