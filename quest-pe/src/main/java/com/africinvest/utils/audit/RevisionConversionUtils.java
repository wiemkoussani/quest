package com.africinvest.utils.audit;


import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.converters.mappers.dynamicLink.DynamicLinkMapper;
import com.africinvest.erp.converters.mappers.financialInstrument.InstrumentInfoMapper;
import com.africinvest.erp.converters.mappers.followUp.FollowUpMapper;
import com.africinvest.erp.converters.revision.RevisionConverter;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.dto.audit.RevisionDto;
import com.africinvest.erp.enumerations.EntityAuditEnum;
import com.africinvest.erp.service.Crm.IContactService;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RevisionConversionUtils {


  final ProfileMapper profileMapper;
  final FundCashflowMapper fundCashflowMapper;
  private final IContactService contactService;
  private final InvestorMapper investorMapper;
  private final FundContactsMapper fundContactsMapper;
  private final ActivityMapper activityMapper;
  private final RevisionConverter revisionConverter;
  private final RelationMapper relationMapper;
  private final FundRaisingMapper fundRaisingMapper;
  private final FundMapper fundMapper;
  private final FundDocumentMapper fundDocumentMapper;
  private final VisitMapper visitMapper;
  private final ParameterMapper parameterMapper;
  private final MeetingCategoryMapper meetingCategoryMapper;
  private final InvestementCashflowTypeMapper investementCashflowTypeMapper;
  private final ICApprovalMapper icApprovalMapper;
  private final InvestorCashflowTypeMapper investorCashflowTypeMapper;
  private final OverviewConfigurationMapper overviewConfigurationMapper;
  private final FundMeetingMapper fundMeetingMapper;
  private final NoticeMapper noticeMapper;
  private final RoleMapper roleMapper;
  private final RoleBasedAccessConfigurationMapper roleBasedAccessConfigurationMapper;
  private final ImpactDataMapper impactDataMapper;
  private final WorkflowDefinitionMapper workflowDefinitionMapper;
  private final OtherTeamMapper otherTeamMapper;
  private final LoanMapper loanMapper;
  private final RiskRatingMapper riskRatingMapper;
  private final IncidentMapper incidentMapper;
  private final MetricTemplateInstanceMapper metricTemplateInstanceMapper;
  private final ProcessMapper processMapper;
  private final ProcessDefinitionMapper processDefinitionMapper;
  private final SPVMapper spvMapper;
  private final ShareholdingMapper shareholdingMapper;
  private final AffiliateMapper affiliateMapper;
  private final AIUserMapper aiUserMapper;
  private final BankAccountMapper bankAccountMapper;
  private final CapitalCallAndDistMapper capitalCallAndDistMapper;
  private final CashflowConfigurationParametersMapper cashflowConfigurationParametersMapper;
  private final CertificationMapper certificationMapper;
  private final CommitteeMapper committeeMapper;
  private final CompanyMapper companyMapper;
  private final ContactMapper contactMapper;
  private final AddressMapper addressMapper;
  private final CustomChecklistMapper customChecklistMapper;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;
  private final DealStakeholderMapper dealStakeholderMapper;
  private final EnhancementMapper enhancementMapper;
  private final ExitMapper exitMapper;
  private final FeesMapper feesMapper;
  private final FicheESGMapper ficheESGMapper;
  private final FinancialStatementMapper financialStatementMapper;
  private final DocumentMapper documentMapper;
  private final ContactInfoMapper contactInfoMapper;
  private final CountryMapper countryMapper;
  private final CurrencyMapper currencyMapper;
  private final RatesMapper ratesMapper;
  private final SubIndustryMapper subIndustryMapper;
  private final IndustryMapper industryMapper;
  private final GroupIndustryMapper groupIndustryMapper;
  private final SectorMapper sectorMapper;
  private final SubRegionMapper subRegionMapper;
  private final RegionMapper regionMapper;
  private final InvestorVehicleMapper investorVehicleMapper;
  private final DealCompanyMapper dealCompanyMapper;
  private final DynamicLinkMapper dynamicLinkMapper;
  private final SharingRuleMapper sharingRuleMapper;
  private final AccessRightsMapper accessRightsMapper;
  private final InstrumentInfoMapper instrumentInfoMapper;
  private final IPasswordPolicySettingsMapper passwordPolicySettingsMapper;
  private final FollowUpMapper followUpMapper;

  public RevisionDto convertToRevision(Revision revision, String entityName) {
    Map<String, Function<Revision, RevisionDto>> entityConverters = new HashMap<>();
    entityConverters.put(EntityAuditEnum.Activity.toString(),
        rev -> convert(rev, (Activity activity) -> activityMapper.activityToActivityDto(activity)));
    entityConverters.put(EntityAuditEnum.Contact.toString(), rev -> convert(rev, contactService::getContactRevision));
    entityConverters.put(EntityAuditEnum.Investor.toString(), rev -> convert(rev, investorMapper::investorToInvestorGridDto));
    entityConverters.put(EntityAuditEnum.BankAccount.toString(), rev -> convert(rev, bankAccountMapper::bankAccountToBankAccountDto));
    entityConverters.put(EntityAuditEnum.FundContact.toString(), rev -> convert(rev, fundContactsMapper::fundContactsToFundContactsDto));
    entityConverters.put(EntityAuditEnum.Vehicle.toString(),
        rev -> convert(rev, investorVehicleMapper::investorVehicleToInvestorVehicleDto));
    entityConverters.put(EntityAuditEnum.Relation.toString(), rev -> convert(rev, relationMapper::relationToRelationDto));
    entityConverters.put(EntityAuditEnum.ContactRelation.toString(), rev -> convert(rev, relationMapper::relationToRelationDto));
    entityConverters.put(EntityAuditEnum.Kyc.toString(), rev -> convert(rev, investorMapper::kycInvestorToKYCInvestorDto));
    entityConverters.put(EntityAuditEnum.FundRaising.toString(), rev -> convert(rev, fundRaisingMapper::fundRaisingToFundRaisingDto));
    entityConverters.put(EntityAuditEnum.Event.toString(), rev -> convert(rev, fundRaisingMapper::eventToEventDto));
    entityConverters.put(EntityAuditEnum.Deal.toString(), rev -> convert(rev, dealCompanyMapper::dealToDealGridDto));
    entityConverters.put(EntityAuditEnum.Portfolio.toString(), rev -> convert(rev, dealCompanyMapper::dealToDealGridDto));
    entityConverters.put(EntityAuditEnum.Meeting.toString(), rev -> convert(rev, companyMapper::meetingToMeetingDto));
    entityConverters.put(EntityAuditEnum.Document.toString(),
        rev -> convert(rev, (Document doc) -> fundDocumentMapper.documentToFundDocumentDto(doc)));
    entityConverters.put(EntityAuditEnum.CoInvestor.toString(), rev -> convert(rev, companyMapper::coInvestorToCoInvestorDto));
    entityConverters.put(EntityAuditEnum.Fund.toString(), rev -> convert(rev, fundMapper::fundToFundDto));
    entityConverters.put(EntityAuditEnum.Action.toString(), rev -> convert(rev, companyMapper::actionToActionDto));
    entityConverters.put(EntityAuditEnum.FundShareholding.toString(),
        rev -> convert(rev, fundMapper::fundShareholdingToFundShareholdingDto));
    entityConverters.put(EntityAuditEnum.CapitalCallAndDist.toString(),
        rev -> convert(rev, capitalCallAndDistMapper::capitalCallAndDistToCapitalCallAndDistDto));
    entityConverters.put(EntityAuditEnum.FundValuation.toString(), rev -> convert(rev, fundMapper::valuationHistoryToValuationHistoryDto));
    entityConverters.put(EntityAuditEnum.Cashflow.toString(), rev -> convert(rev, fundCashflowMapper::fundCashflowToFundCashflowDto));
    entityConverters.put(EntityAuditEnum.DealValuation.toString(), rev -> convert(rev, fundCashflowMapper::fundCashflowToFundCashflowDto));
    entityConverters.put(EntityAuditEnum.Fees.toString(), rev -> convert(rev, feesMapper::feesToFeesDto));
    entityConverters.put(EntityAuditEnum.Alert.toString(), rev -> convert(rev, companyMapper::alertToAlertDto));
    entityConverters.put(EntityAuditEnum.FundMeeting.toString(), rev -> convert(rev, fundMeetingMapper::fundMeetingToFundMeetingDto));
    entityConverters.put(EntityAuditEnum.Notice.toString(), rev -> convert(rev, noticeMapper::noticeToNoticeDto));
    entityConverters.put(EntityAuditEnum.Receivable.toString(), rev -> convert(rev, companyMapper::receivableToReceivableDto));
    entityConverters.put(EntityAuditEnum.actionPlan.toString(), rev -> convert(rev, companyMapper::esgActionPlanToESGActionPlanDto));
    entityConverters.put(EntityAuditEnum.enhancement.toString(), rev -> convert(rev, enhancementMapper::enhancementToEnhancementDTo));
    entityConverters.put(EntityAuditEnum.DynamicRoleBasedAccessConfiguration.toString(), rev -> convert(rev,
        roleBasedAccessConfigurationMapper::dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto));
    entityConverters.put(EntityAuditEnum.FundDocumentAccessConfig.toString(),
        rev -> convert(rev, fundDocumentMapper::fundDocumentAccessConfigToFundDocumentAccessConfigDto));
    entityConverters.put(EntityAuditEnum.ExitOutlook.toString(), rev -> convert(rev, exitMapper::exitOutlookToExitOutlookDto));
    entityConverters.put(EntityAuditEnum.FinancialPositionStatement.toString(),
        rev -> convert(rev, financialStatementMapper::financialPositionStatementToFinancialPositionStatementDto));
    entityConverters.put(EntityAuditEnum.CashflowsStatement.toString(),
        rev -> convert(rev, financialStatementMapper::cashflowsStatementToCashflowsStatementDto));
    entityConverters.put(EntityAuditEnum.ComprehensiveIncomeStatement.toString(),
        rev -> convert(rev, financialStatementMapper::comprehensiveIncomeStatementToComprehensiveIncomeStatementDto));
    entityConverters.put(EntityAuditEnum.ChangesInNetAssetsStatement.toString(),
        rev -> convert(rev, financialStatementMapper::changesInNetAssetsStatementToChangesInNetAssetsStatementDto));
    entityConverters.put(EntityAuditEnum.DynamicDealTeam.toString(),
        rev -> convert(rev, workflowDefinitionMapper::dynamicDealTeamToDynamicDealTeamDto));
    entityConverters.put(EntityAuditEnum.Loan.toString(), rev -> convert(rev, loanMapper::loanToLoanDto));
    entityConverters.put(EntityAuditEnum.visitHistory.toString(), rev -> convert(rev, visitMapper::visitToVisitDto));
    entityConverters.put(EntityAuditEnum.certification.toString(),
        rev -> convert(rev, certificationMapper::certificationToCertificationDto));
    entityConverters.put(EntityAuditEnum.riskRating.toString(), rev -> convert(rev, riskRatingMapper::riskRatingToRiskRatingDto));
    entityConverters.put(EntityAuditEnum.incident.toString(), rev -> convert(rev, incidentMapper::incidentToIncidentDto));
    entityConverters.put(EntityAuditEnum.DynamicFundTeam.toString(),
        rev -> convert(rev, workflowDefinitionMapper::dynamicFundTeamToDynamicFundTeamDto));
    entityConverters.put(EntityAuditEnum.MetricTemplateInstance.toString(),
        rev -> convert(rev, metricTemplateInstanceMapper::metricTemplateInstanceToMetricTemplateInstanceDto));
    entityConverters.put(EntityAuditEnum.ProcessInstance.toString(),
        rev -> convert(rev, processMapper::processInstanceToProcessLaunchedInstanceRevisionDto));
    entityConverters.put(EntityAuditEnum.spv.toString(), rev -> convert(rev, spvMapper::spvToSPVDetailsDto));
    entityConverters.put(EntityAuditEnum.financialSpv.toString(), rev -> convert(rev, spvMapper::financialSPVToFinancialSPVDto));
    entityConverters.put(EntityAuditEnum.shareholderSpv.toString(), rev -> convert(rev, spvMapper::shareholdingSPVToShareHolderDto));
    entityConverters.put(EntityAuditEnum.shareholdingStats.toString(),
        rev -> convert(rev, spvMapper::shareholdingSPVStatsToShareholdingSpvStatsDto));
    entityConverters.put(EntityAuditEnum.capTable.toString(), rev -> convert(rev, shareholdingMapper::captableToCapTableDto));
    entityConverters.put(EntityAuditEnum.company.toString(), rev -> convert(rev, companyMapper::companyToCompanySummaryGridDto));
    entityConverters.put(EntityAuditEnum.committeeMember.toString(),
        rev -> convert(rev, companyMapper::committeMembershipToCommitteeMembershipDto));
    entityConverters.put(EntityAuditEnum.Affiliate.toString(), rev -> convert(rev, affiliateMapper::affiliateToAffiliateDto));
    entityConverters.put(EntityAuditEnum.FicheESG.toString(), rev -> convert(rev, ficheESGMapper::ficheESGToFicheESGDto));
    entityConverters.put(EntityAuditEnum.QuestDocument.toString(),
        rev -> convert(rev, (Document doc) -> documentMapper.documentToDocumentDto(doc)));
    entityConverters.put(EntityAuditEnum.Roles.toString(), rev -> convert(rev, roleMapper::roleToRoleDto));
    entityConverters.put(EntityAuditEnum.User.toString(), rev -> convert(rev, aiUserMapper::aiUserToAIUserListViewDto));
    entityConverters.put(EntityAuditEnum.InvestorPortalUser.toString(),
        rev -> convert(rev, aiUserMapper::investorPortalUserToInvestorPortalUserDto));
    entityConverters.put(EntityAuditEnum.CompanyPortalUser.toString(),
        rev -> convert(rev, aiUserMapper::companyPortalUserToCompanyPortalUserDto));
    entityConverters.put(EntityAuditEnum.CompanyProfile.toString(), rev -> convert(rev, profileMapper::companyProfileToCompanyProfileDto));
    entityConverters.put(EntityAuditEnum.UserProfile.toString(), rev -> convert(rev, profileMapper::userProfileToUserProfileDto));
    entityConverters.put(EntityAuditEnum.TeamGroup.toString(), rev -> convert(rev, workflowDefinitionMapper::teamGroupToTeamGroupDto));
    entityConverters.put(EntityAuditEnum.TeamMember.toString(), rev -> convert(rev, workflowDefinitionMapper::teamMemberToTeamMemberDto));
    entityConverters.put(EntityAuditEnum.OtherTeam.toString(), rev -> convert(rev, otherTeamMapper::otherTeamToOtherTeamDto));
    entityConverters.put(EntityAuditEnum.ProcessDefinition.toString(),
        rev -> convert(rev, processDefinitionMapper::processDefinitionToProcessDefinitionDto));
    entityConverters.put(EntityAuditEnum.ProcessStepDefinition.toString(),
        rev -> convert(rev, processDefinitionMapper::processStepDefinitionToProcessStepDto));
    entityConverters.put(EntityAuditEnum.customWorkflow.toString(),
        rev -> convert(rev, workflowDefinitionMapper::customWorkflowToCustomWorkflowDto));
    entityConverters.put(EntityAuditEnum.CompanyStatusDefinition.toString(),
        rev -> convert(rev, workflowDefinitionMapper::companyStatusDefinitionToCompanyStatusDefinitionDto));
    entityConverters.put(EntityAuditEnum.DealStatus.toString(), rev -> convert(rev, workflowDefinitionMapper::statusToStatusDto));
    entityConverters.put(EntityAuditEnum.TransitionSnapshot.toString(),
        rev -> convert(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.Validators.toString(),
        rev -> convert(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.MandatoryField.toString(),
        rev -> convert(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.PlannedProcess.toString(),
        rev -> convert(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.Checklist.toString(),
        rev -> convert(rev, customChecklistMapper::customChecklistToCustomChecklistAuditDTO));
    entityConverters.put(EntityAuditEnum.UserRole.toString(), rev -> convert(rev, aiUserMapper::aiUserToAIUserRoleViewDto));
    entityConverters.put(EntityAuditEnum.EntityConfiguration.toString(),
        rev -> convert(rev, parameterMapper::entityConfigurationToEntityConfigurationDto));
    entityConverters.put(EntityAuditEnum.OverviewFields.toString(),
        rev -> convert(rev, overviewConfigurationMapper::overviewFieldsToOverviewFieldsDto));
    entityConverters.put(EntityAuditEnum.CashflowFields.toString(),
        rev -> convert(rev, cashflowConfigurationParametersMapper::cashflowFieldsToCashflowFieldsDto));
    entityConverters.put(EntityAuditEnum.ShareholdingEvent.toString(),
        rev -> convert(rev, shareholdingMapper::shareholdingEventToShareholdingEventDto));
    entityConverters.put(EntityAuditEnum.Committee.toString(), rev -> convert(rev, committeeMapper::committeeMeetingToCommitteeDetailDto));
    entityConverters.put(EntityAuditEnum.CommitteeFollowUp.toString(),
        rev -> convert(rev, committeeMapper::committeeFollowUpToCommitteeFollowUpDto));
    entityConverters.put(EntityAuditEnum.CommitteeSignature.toString(), rev -> convert(rev, committeeMapper::signatureToSignatureDto));
    entityConverters.put(EntityAuditEnum.CommitteePresenceForm.toString(),
        rev -> convert(rev, committeeMapper::presenceFormToPresenceFormDto));
    entityConverters.put(EntityAuditEnum.FollowUpDecision.toString(),
        rev -> convert(rev, committeeMapper::actionFollowUpToActionFollowUpDto));
    entityConverters.put(EntityAuditEnum.CommitteeMemberShip.toString(),
        rev -> convert(rev, committeeMapper::committeeMembershipToCommitteeMembershipDto));
    entityConverters.put(EntityAuditEnum.LoanConfiguration.toString(),
        rev -> convert(rev, loanMapper::loanConfigurationToLoanConfigurationDto));
    entityConverters.put(EntityAuditEnum.Governerance.toString(), rev -> convert(rev, companyMapper::companyToGovernanceViewDto));
    entityConverters.put(EntityAuditEnum.Parameter.toString(), rev -> convert(rev, parameterMapper::parameterToParameterDto));
    entityConverters.put(EntityAuditEnum.PayableType.toString(), rev -> convert(rev, parameterMapper::parameterToParameterDto));
    entityConverters.put(EntityAuditEnum.ReceivableType.toString(), rev -> convert(rev, parameterMapper::parameterToParameterDto));
    entityConverters.put(EntityAuditEnum.CurrencyParameter.toString(), rev -> convert(rev, currencyMapper::currencyToCurrencyDto));
    entityConverters.put(EntityAuditEnum.Forex.toString(), rev -> convert(rev, ratesMapper::ratesToRatesDto));
    entityConverters.put(EntityAuditEnum.CompanyKeyDate.toString(),
        rev -> convert(rev, dealCompanyParametersMapper::companyKeyDateParameterToCompanyKeyDateParameterDto));
    entityConverters.put(EntityAuditEnum.CashflowType.toString(),
        rev -> convert(rev, investementCashflowTypeMapper::investementCashflowTypeToInvestementCashflowTypeDto));
    entityConverters.put(EntityAuditEnum.MeetingCategory.toString(),
        rev -> convert(rev, meetingCategoryMapper::meetingCategoryToMeetingCategoryDto));
    entityConverters.put(EntityAuditEnum.InstrumentType.toString(),
        rev -> convert(rev, icApprovalMapper::icApprovalInstrumentTypeToICApprovalInstrumentTypeDto));
    entityConverters.put(EntityAuditEnum.InvestorCashflowType.toString(),
        rev -> convert(rev, investorCashflowTypeMapper::investorCashflowTypeToInvestorCashflowTypeDto));
    entityConverters.put(EntityAuditEnum.DocumentCategory.toString(),
        rev -> convert(rev, (EdmCategory doc) -> fundDocumentMapper.edmCategoryToEdmCategoryDto(doc)));
    entityConverters.put(EntityAuditEnum.Region.toString(), rev -> convert(rev, regionMapper::regionToRegionDto));
    entityConverters.put(EntityAuditEnum.SubRegion.toString(), rev -> convert(rev, subRegionMapper::subRegionToSubRegionDto));
    entityConverters.put(EntityAuditEnum.Country.toString(), rev -> convert(rev, countryMapper::countryToCountryDto));
    entityConverters.put(EntityAuditEnum.Office.toString(), rev -> convert(rev, dealCompanyParametersMapper::officeToOfficeDto));
    entityConverters.put(EntityAuditEnum.Sector.toString(), rev -> convert(rev, sectorMapper::sectorToSectorDto));
    entityConverters.put(EntityAuditEnum.GroupIndustry.toString(),
        rev -> convert(rev, groupIndustryMapper::groupIndustryToGroupIndustryDto));
    entityConverters.put(EntityAuditEnum.Industry.toString(), rev -> convert(rev, industryMapper::industryToIndustryDto));
    entityConverters.put(EntityAuditEnum.SubIndustry.toString(), rev -> convert(rev, subIndustryMapper::subIndustryToSubIndustryDto));
    entityConverters.put(EntityAuditEnum.FinancialType.toString(),
        rev -> convert(rev, dealCompanyParametersMapper::financialTypeToFinancialTypeDto));
    entityConverters.put(EntityAuditEnum.ExitTerm.toString(), rev -> convert(rev, exitMapper::exitTermToExitTermDto));
    entityConverters.put(EntityAuditEnum.ImpactData.toString(), rev -> convert(rev, impactDataMapper::impactClassicToImpactClassicDto));
    entityConverters.put(EntityAuditEnum.FeesHistory.toString(), rev -> convert(rev, feesMapper::feesHistoryToFeesHistoryDto));
    entityConverters.put(EntityAuditEnum.KycContact.toString(), rev -> convert(rev, contactMapper::kycContactToKycContactDto));
    entityConverters.put(EntityAuditEnum.Address.toString(), rev -> convert(rev, addressMapper::addressToAddressDto));
    entityConverters.put(EntityAuditEnum.Email.toString(), rev -> convert(rev, contactInfoMapper::contactInfoToContactInfoDto));
    entityConverters.put(EntityAuditEnum.Phone.toString(), rev -> convert(rev, contactInfoMapper::contactInfoToContactInfoDto));
    entityConverters.put(EntityAuditEnum.Stakeholder.toString(),
        rev -> convert(rev, dealStakeholderMapper::stakeholderToDealStakeholderDto));
    entityConverters.put(EntityAuditEnum.CompanyShareholding.toString(), rev -> convert(rev, companyMapper::shareholdingToShareHolderDto));
    entityConverters.put(EntityAuditEnum.WorkflowDefinition.toString(),
        rev -> convert(rev, workflowDefinitionMapper::workflowDefinitionToHistoryConfigItemDto));
    entityConverters.put(EntityAuditEnum.TeamDefinition.toString(),
        rev -> convert(rev, workflowDefinitionMapper::teamDefinitionToTeamDefinitionDto));
    entityConverters.put(EntityAuditEnum.BidirectionalRelation.toString(),
        rev -> convert(rev, parameterMapper::bidirectionalRelationToAuditDynamicLinkDto));
    entityConverters.put(EntityAuditEnum.BidirectionalRelationParameter.toString(),
        rev -> convert(rev, parameterMapper::bidirectionalRelationParameterToBidirectionalRelationParameterDto));
    entityConverters.put(EntityAuditEnum.DynamicLink.toString(), rev -> convert(rev, dynamicLinkMapper::dynamicLinkToDynamicRelationDto));
    entityConverters.put(EntityAuditEnum.UserDynamicLink.toString(),
        rev -> convert(rev, dynamicLinkMapper::userDynamicLinkToDynamicRelationDto));
    entityConverters.put(EntityAuditEnum.Privilege.toString(), rev -> convert(rev, accessRightsMapper::privilegeToPrivilegeDto));
    entityConverters.put(EntityAuditEnum.Module.toString(), rev -> convert(rev, accessRightsMapper::moduleToModuleDTO));
    entityConverters.put(EntityAuditEnum.SharingRule.toString(), rev -> convert(rev, sharingRuleMapper::sharingRuleToSharingRuleDto));
    entityConverters.put(EntityAuditEnum.Instrument.toString(),
        rev -> convert(rev, instrumentInfoMapper::instrumentInfoToInstrumentInfoDto));
    entityConverters.put(EntityAuditEnum.PasswordPolicySettings.toString(),
        rev -> convert(rev, passwordPolicySettingsMapper::passwordPolicySettingsToPasswordPolicySettingsDto));
    entityConverters.put(EntityAuditEnum.FollowUp.toString(),
        rev -> convert(rev, followUpMapper::followUpToFollowUpDto));

    Function<Revision, RevisionDto> converter = entityConverters.get(entityName);
    if (converter != null) {
      return converter.apply(revision);
    }
    return null;
  }

  public RevisionDto convertToRevisionModel(Revision revision, String entityName) {
    Map<String, Function<Revision, RevisionDto>> entityConverters = new HashMap<>();
    entityConverters.put(EntityAuditEnum.Activity.toString(),
            rev -> convertModel(rev, (Activity activity) -> activityMapper.activityToActivityDto(activity)));
    entityConverters.put(EntityAuditEnum.Contact.toString(), rev -> convertModel(rev, contactService::getContactRevision));
    entityConverters.put(EntityAuditEnum.Investor.toString(), rev -> convertModel(rev, investorMapper::investorToInvestorGridDto));
    entityConverters.put(EntityAuditEnum.BankAccount.toString(), rev -> convertModel(rev, bankAccountMapper::bankAccountToBankAccountDto));
    entityConverters.put(EntityAuditEnum.FundContact.toString(), rev -> convertModel(rev, fundContactsMapper::fundContactsToFundContactsDto));
    entityConverters.put(EntityAuditEnum.Vehicle.toString(),
            rev -> convertModel(rev, investorVehicleMapper::investorVehicleToInvestorVehicleDto));
    entityConverters.put(EntityAuditEnum.Relation.toString(), rev -> convertModel(rev, relationMapper::relationToRelationDto));
    entityConverters.put(EntityAuditEnum.ContactRelation.toString(), rev -> convertModel(rev, relationMapper::relationToRelationDto));
    entityConverters.put(EntityAuditEnum.Kyc.toString(), rev -> convertModel(rev, investorMapper::kycInvestorToKYCInvestorDto));
    entityConverters.put(EntityAuditEnum.FundRaising.toString(), rev -> convertModel(rev, fundRaisingMapper::fundRaisingToFundRaisingDto));
    entityConverters.put(EntityAuditEnum.Event.toString(), rev -> convertModel(rev, fundRaisingMapper::eventToEventDto));
    entityConverters.put(EntityAuditEnum.Deal.toString(), rev -> convertModel(rev, dealCompanyMapper::dealToDealGridDto));
    entityConverters.put(EntityAuditEnum.Portfolio.toString(), rev -> convertModel(rev, dealCompanyMapper::dealToDealGridDto));
    entityConverters.put(EntityAuditEnum.Meeting.toString(), rev -> convertModel(rev, companyMapper::meetingToMeetingDto));
    entityConverters.put(EntityAuditEnum.Document.toString(),
            rev -> convertModel(rev, (Document doc) -> fundDocumentMapper.documentToFundDocumentDto(doc)));
    entityConverters.put(EntityAuditEnum.CoInvestor.toString(), rev -> convertModel(rev, companyMapper::coInvestorToCoInvestorDto));
    entityConverters.put(EntityAuditEnum.Fund.toString(), rev -> convertModel(rev, fundMapper::fundToFundDto));
    entityConverters.put(EntityAuditEnum.Action.toString(), rev -> convertModel(rev, companyMapper::actionToActionDto));
    entityConverters.put(EntityAuditEnum.FundShareholding.toString(),
            rev -> convertModel(rev, fundMapper::fundShareholdingToFundShareholdingDto));
    entityConverters.put(EntityAuditEnum.CapitalCallAndDist.toString(),
            rev -> convertModel(rev, capitalCallAndDistMapper::capitalCallAndDistToCapitalCallAndDistDto));
    entityConverters.put(EntityAuditEnum.FundValuation.toString(), rev -> convertModel(rev, fundMapper::valuationHistoryToValuationHistoryDto));
    entityConverters.put(EntityAuditEnum.Cashflow.toString(), rev -> convertModel(rev, fundCashflowMapper::fundCashflowToFundCashflowDto));
    entityConverters.put(EntityAuditEnum.DealValuation.toString(), rev -> convertModel(rev, fundCashflowMapper::fundCashflowToFundCashflowDto));
    entityConverters.put(EntityAuditEnum.Fees.toString(), rev -> convertModel(rev, feesMapper::feesToFeesDto));
    entityConverters.put(EntityAuditEnum.Alert.toString(), rev -> convertModel(rev, companyMapper::alertToAlertDto));
    entityConverters.put(EntityAuditEnum.FundMeeting.toString(), rev -> convertModel(rev, fundMeetingMapper::fundMeetingToFundMeetingDto));
    entityConverters.put(EntityAuditEnum.Notice.toString(), rev -> convertModel(rev, noticeMapper::noticeToNoticeDto));
    entityConverters.put(EntityAuditEnum.Receivable.toString(), rev -> convertModel(rev, companyMapper::receivableToReceivableDto));
    entityConverters.put(EntityAuditEnum.actionPlan.toString(), rev -> convertModel(rev, companyMapper::esgActionPlanToESGActionPlanDto));
    entityConverters.put(EntityAuditEnum.enhancement.toString(), rev -> convertModel(rev, enhancementMapper::enhancementToEnhancementDTo));
    entityConverters.put(EntityAuditEnum.DynamicRoleBasedAccessConfiguration.toString(), rev -> convertModel(rev,
            roleBasedAccessConfigurationMapper::dynamicRoleBasedAccessConfigurationToDynamicRoleBasedAccessConfigurationDto));
    entityConverters.put(EntityAuditEnum.FundDocumentAccessConfig.toString(),
            rev -> convertModel(rev, fundDocumentMapper::fundDocumentAccessConfigToFundDocumentAccessConfigDto));
    entityConverters.put(EntityAuditEnum.ExitOutlook.toString(), rev -> convertModel(rev, exitMapper::exitOutlookToExitOutlookDto));
    entityConverters.put(EntityAuditEnum.FinancialPositionStatement.toString(),
            rev -> convertModel(rev, financialStatementMapper::financialPositionStatementToFinancialPositionStatementDto));
    entityConverters.put(EntityAuditEnum.CashflowsStatement.toString(),
            rev -> convertModel(rev, financialStatementMapper::cashflowsStatementToCashflowsStatementDto));
    entityConverters.put(EntityAuditEnum.ComprehensiveIncomeStatement.toString(),
            rev -> convertModel(rev, financialStatementMapper::comprehensiveIncomeStatementToComprehensiveIncomeStatementDto));
    entityConverters.put(EntityAuditEnum.ChangesInNetAssetsStatement.toString(),
            rev -> convertModel(rev, financialStatementMapper::changesInNetAssetsStatementToChangesInNetAssetsStatementDto));
    entityConverters.put(EntityAuditEnum.DynamicDealTeam.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::dynamicDealTeamToDynamicDealTeamDto));
    entityConverters.put(EntityAuditEnum.Loan.toString(), rev -> convertModel(rev, loanMapper::loanToLoanDto));
    entityConverters.put(EntityAuditEnum.visitHistory.toString(), rev -> convertModel(rev, visitMapper::visitToVisitDto));
    entityConverters.put(EntityAuditEnum.certification.toString(),
            rev -> convertModel(rev, certificationMapper::certificationToCertificationDto));
    entityConverters.put(EntityAuditEnum.riskRating.toString(), rev -> convertModel(rev, riskRatingMapper::riskRatingToRiskRatingDto));
    entityConverters.put(EntityAuditEnum.incident.toString(), rev -> convertModel(rev, incidentMapper::incidentToIncidentDto));
    entityConverters.put(EntityAuditEnum.DynamicFundTeam.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::dynamicFundTeamToDynamicFundTeamDto));
    entityConverters.put(EntityAuditEnum.MetricTemplateInstance.toString(),
            rev -> convertModel(rev, metricTemplateInstanceMapper::metricTemplateInstanceToMetricTemplateInstanceDto));
    entityConverters.put(EntityAuditEnum.ProcessInstance.toString(),
            rev -> convertModel(rev, processMapper::processInstanceToProcessLaunchedInstanceRevisionDto));
    entityConverters.put(EntityAuditEnum.spv.toString(), rev -> convertModel(rev, spvMapper::spvToSPVDetailsDto));
    entityConverters.put(EntityAuditEnum.financialSpv.toString(), rev -> convertModel(rev, spvMapper::financialSPVToFinancialSPVDto));
    entityConverters.put(EntityAuditEnum.shareholderSpv.toString(), rev -> convertModel(rev, spvMapper::shareholdingSPVToShareHolderDto));
    entityConverters.put(EntityAuditEnum.shareholdingStats.toString(),
            rev -> convertModel(rev, spvMapper::shareholdingSPVStatsToShareholdingSpvStatsDto));
    entityConverters.put(EntityAuditEnum.capTable.toString(), rev -> convertModel(rev, shareholdingMapper::captableToCapTableDto));
    entityConverters.put(EntityAuditEnum.company.toString(), rev -> convertModel(rev, companyMapper::companyToCompanySummaryGridDto));
    entityConverters.put(EntityAuditEnum.committeeMember.toString(),
            rev -> convertModel(rev, companyMapper::committeMembershipToCommitteeMembershipDto));
    entityConverters.put(EntityAuditEnum.Affiliate.toString(), rev -> convertModel(rev, affiliateMapper::affiliateToAffiliateDto));
    entityConverters.put(EntityAuditEnum.FicheESG.toString(), rev -> convertModel(rev, ficheESGMapper::ficheESGToFicheESGDto));
    entityConverters.put(EntityAuditEnum.QuestDocument.toString(),
            rev -> convertModel(rev, (Document doc) -> documentMapper.documentToDocumentDto(doc)));
    entityConverters.put(EntityAuditEnum.Roles.toString(), rev -> convertModel(rev, roleMapper::roleToRoleDto));
    entityConverters.put(EntityAuditEnum.User.toString(), rev -> convertModel(rev, aiUserMapper::aiUserToAIUserListViewDto));
    entityConverters.put(EntityAuditEnum.InvestorPortalUser.toString(),
            rev -> convertModel(rev, aiUserMapper::investorPortalUserToInvestorPortalUserDto));
    entityConverters.put(EntityAuditEnum.CompanyPortalUser.toString(),
            rev -> convertModel(rev, aiUserMapper::companyPortalUserToCompanyPortalUserDto));
    entityConverters.put(EntityAuditEnum.CompanyProfile.toString(), rev -> convertModel(rev, profileMapper::companyProfileToCompanyProfileDto));
    entityConverters.put(EntityAuditEnum.UserProfile.toString(), rev -> convertModel(rev, profileMapper::userProfileToUserProfileDto));
    entityConverters.put(EntityAuditEnum.TeamGroup.toString(), rev -> convertModel(rev, workflowDefinitionMapper::teamGroupToTeamGroupDto));
    entityConverters.put(EntityAuditEnum.TeamMember.toString(), rev -> convertModel(rev, workflowDefinitionMapper::teamMemberToTeamMemberDto));
    entityConverters.put(EntityAuditEnum.OtherTeam.toString(), rev -> convertModel(rev, otherTeamMapper::otherTeamToOtherTeamDto));
    entityConverters.put(EntityAuditEnum.ProcessDefinition.toString(),
            rev -> convertModel(rev, processDefinitionMapper::processDefinitionToProcessDefinitionDto));
    entityConverters.put(EntityAuditEnum.ProcessStepDefinition.toString(),
            rev -> convertModel(rev, processDefinitionMapper::processStepDefinitionToProcessStepDto));
    entityConverters.put(EntityAuditEnum.customWorkflow.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::customWorkflowToCustomWorkflowDto));
    entityConverters.put(EntityAuditEnum.CompanyStatusDefinition.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::companyStatusDefinitionToCompanyStatusDefinitionDto));
    entityConverters.put(EntityAuditEnum.DealStatus.toString(), rev -> convertModel(rev, workflowDefinitionMapper::statusToStatusDto));
    entityConverters.put(EntityAuditEnum.TransitionSnapshot.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.Validators.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.MandatoryField.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.PlannedProcess.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::transitionSnapshotToTransitionSnapshotDto));
    entityConverters.put(EntityAuditEnum.Checklist.toString(),
            rev -> convertModel(rev, customChecklistMapper::customChecklistToCustomChecklistAuditDTO));
    entityConverters.put(EntityAuditEnum.UserRole.toString(), rev -> convertModel(rev, aiUserMapper::aiUserToAIUserRoleViewDto));
    entityConverters.put(EntityAuditEnum.EntityConfiguration.toString(),
            rev -> convertModel(rev, parameterMapper::entityConfigurationToEntityConfigurationDto));
    entityConverters.put(EntityAuditEnum.OverviewFields.toString(),
            rev -> convertModel(rev, overviewConfigurationMapper::overviewFieldsToOverviewFieldsDto));
    entityConverters.put(EntityAuditEnum.CashflowFields.toString(),
            rev -> convertModel(rev, cashflowConfigurationParametersMapper::cashflowFieldsToCashflowFieldsDto));
    entityConverters.put(EntityAuditEnum.ShareholdingEvent.toString(),
            rev -> convertModel(rev, shareholdingMapper::shareholdingEventToShareholdingEventDto));
    entityConverters.put(EntityAuditEnum.Committee.toString(), rev -> convertModel(rev, committeeMapper::committeeMeetingToCommitteeDetailDto));
    entityConverters.put(EntityAuditEnum.CommitteeFollowUp.toString(),
            rev -> convertModel(rev, committeeMapper::committeeFollowUpToCommitteeFollowUpDto));
    entityConverters.put(EntityAuditEnum.CommitteeSignature.toString(), rev -> convertModel(rev, committeeMapper::signatureToSignatureDto));
    entityConverters.put(EntityAuditEnum.CommitteePresenceForm.toString(),
            rev -> convertModel(rev, committeeMapper::presenceFormToPresenceFormDto));
    entityConverters.put(EntityAuditEnum.FollowUpDecision.toString(),
            rev -> convertModel(rev, committeeMapper::actionFollowUpToActionFollowUpDto));
    entityConverters.put(EntityAuditEnum.CommitteeMemberShip.toString(),
            rev -> convertModel(rev, committeeMapper::committeeMembershipToCommitteeMembershipDto));
    entityConverters.put(EntityAuditEnum.LoanConfiguration.toString(),
            rev -> convertModel(rev, loanMapper::loanConfigurationToLoanConfigurationDto));
    entityConverters.put(EntityAuditEnum.Governerance.toString(), rev -> convertModel(rev, companyMapper::companyToGovernanceViewDto));
    entityConverters.put(EntityAuditEnum.Parameter.toString(), rev -> convertModel(rev, parameterMapper::parameterToParameterDto));
    entityConverters.put(EntityAuditEnum.PayableType.toString(), rev -> convertModel(rev, parameterMapper::parameterToParameterDto));
    entityConverters.put(EntityAuditEnum.ReceivableType.toString(), rev -> convertModel(rev, parameterMapper::parameterToParameterDto));
    entityConverters.put(EntityAuditEnum.CurrencyParameter.toString(), rev -> convertModel(rev, currencyMapper::currencyToCurrencyDto));
    entityConverters.put(EntityAuditEnum.Forex.toString(), rev -> convertModel(rev, ratesMapper::ratesToRatesDto));
    entityConverters.put(EntityAuditEnum.CompanyKeyDate.toString(),
            rev -> convertModel(rev, dealCompanyParametersMapper::companyKeyDateParameterToCompanyKeyDateParameterDto));
    entityConverters.put(EntityAuditEnum.CashflowType.toString(),
            rev -> convertModel(rev, investementCashflowTypeMapper::investementCashflowTypeToInvestementCashflowTypeDto));
    entityConverters.put(EntityAuditEnum.MeetingCategory.toString(),
            rev -> convertModel(rev, meetingCategoryMapper::meetingCategoryToMeetingCategoryDto));
    entityConverters.put(EntityAuditEnum.InstrumentType.toString(),
            rev -> convertModel(rev, icApprovalMapper::icApprovalInstrumentTypeToICApprovalInstrumentTypeDto));
    entityConverters.put(EntityAuditEnum.InvestorCashflowType.toString(),
            rev -> convertModel(rev, investorCashflowTypeMapper::investorCashflowTypeToInvestorCashflowTypeDto));
    entityConverters.put(EntityAuditEnum.DocumentCategory.toString(),
            rev -> convertModel(rev, (EdmCategory doc) -> fundDocumentMapper.edmCategoryToEdmCategoryDto(doc)));
    entityConverters.put(EntityAuditEnum.Region.toString(), rev -> convertModel(rev, regionMapper::regionToRegionDto));
    entityConverters.put(EntityAuditEnum.SubRegion.toString(), rev -> convertModel(rev, subRegionMapper::subRegionToSubRegionDto));
    entityConverters.put(EntityAuditEnum.Country.toString(), rev -> convertModel(rev, countryMapper::countryToCountryDto));
    entityConverters.put(EntityAuditEnum.Office.toString(), rev -> convertModel(rev, dealCompanyParametersMapper::officeToOfficeDto));
    entityConverters.put(EntityAuditEnum.Sector.toString(), rev -> convertModel(rev, sectorMapper::sectorToSectorDto));
    entityConverters.put(EntityAuditEnum.GroupIndustry.toString(),
            rev -> convertModel(rev, groupIndustryMapper::groupIndustryToGroupIndustryDto));
    entityConverters.put(EntityAuditEnum.Industry.toString(), rev -> convertModel(rev, industryMapper::industryToIndustryDto));
    entityConverters.put(EntityAuditEnum.SubIndustry.toString(), rev -> convertModel(rev, subIndustryMapper::subIndustryToSubIndustryDto));
    entityConverters.put(EntityAuditEnum.FinancialType.toString(),
            rev -> convertModel(rev, dealCompanyParametersMapper::financialTypeToFinancialTypeDto));
    entityConverters.put(EntityAuditEnum.ExitTerm.toString(), rev -> convertModel(rev, exitMapper::exitTermToExitTermDto));
    entityConverters.put(EntityAuditEnum.ImpactData.toString(), rev -> convertModel(rev, impactDataMapper::impactClassicToImpactClassicDto));
    entityConverters.put(EntityAuditEnum.FeesHistory.toString(), rev -> convertModel(rev, feesMapper::feesHistoryToFeesHistoryDto));
    entityConverters.put(EntityAuditEnum.KycContact.toString(), rev -> convertModel(rev, contactMapper::kycContactToKycContactDto));
    entityConverters.put(EntityAuditEnum.Address.toString(), rev -> convertModel(rev, addressMapper::addressToAddressDto));
    entityConverters.put(EntityAuditEnum.Email.toString(), rev -> convertModel(rev, contactInfoMapper::contactInfoToContactInfoDto));
    entityConverters.put(EntityAuditEnum.Phone.toString(), rev -> convertModel(rev, contactInfoMapper::contactInfoToContactInfoDto));
    entityConverters.put(EntityAuditEnum.Stakeholder.toString(),
            rev -> convertModel(rev, dealStakeholderMapper::stakeholderToDealStakeholderDto));
    entityConverters.put(EntityAuditEnum.CompanyShareholding.toString(), rev -> convertModel(rev, companyMapper::shareholdingToShareHolderDto));
    entityConverters.put(EntityAuditEnum.WorkflowDefinition.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::workflowDefinitionToHistoryConfigItemDto));
    entityConverters.put(EntityAuditEnum.TeamDefinition.toString(),
            rev -> convertModel(rev, workflowDefinitionMapper::teamDefinitionToTeamDefinitionDto));
    entityConverters.put(EntityAuditEnum.BidirectionalRelation.toString(),
            rev -> convertModel(rev, parameterMapper::bidirectionalRelationToAuditDynamicLinkDto));
    entityConverters.put(EntityAuditEnum.BidirectionalRelationParameter.toString(),
            rev -> convertModel(rev, parameterMapper::bidirectionalRelationParameterToBidirectionalRelationParameterDto));
    entityConverters.put(EntityAuditEnum.DynamicLink.toString(), rev -> convertModel(rev, dynamicLinkMapper::dynamicLinkToDynamicRelationDto));
    entityConverters.put(EntityAuditEnum.UserDynamicLink.toString(),
            rev -> convertModel(rev, dynamicLinkMapper::userDynamicLinkToDynamicRelationDto));
    entityConverters.put(EntityAuditEnum.Privilege.toString(), rev -> convertModel(rev, accessRightsMapper::privilegeToPrivilegeDto));
    entityConverters.put(EntityAuditEnum.Module.toString(), rev -> convertModel(rev, accessRightsMapper::moduleToModuleDTO));
    entityConverters.put(EntityAuditEnum.SharingRule.toString(), rev -> convertModel(rev, sharingRuleMapper::sharingRuleToSharingRuleDto));
    entityConverters.put(EntityAuditEnum.Instrument.toString(),
            rev -> convertModel(rev, instrumentInfoMapper::instrumentInfoToInstrumentInfoDto));
    entityConverters.put(EntityAuditEnum.PasswordPolicySettings.toString(),
            rev -> convertModel(rev, passwordPolicySettingsMapper::passwordPolicySettingsToPasswordPolicySettingsDto));
    entityConverters.put(EntityAuditEnum.FollowUp.toString(),
            rev -> convertModel(rev, followUpMapper::followUpToFollowUpDto));

    Function<Revision, RevisionDto> converter = entityConverters.get(entityName);
    if (converter != null) {
      return converter.apply(revision);
    }
    return null;
  }


  private <T, D> RevisionDto convert(Revision revision, Function<T, D> mapper) {
    return ((RevisionConverter<T, D>) revisionConverter).toRevisionDto(revision, rev -> mapper.apply(rev.getEntity()));
  }
  private <T, D> RevisionDto convertModel(Revision revision, Function<T, D> mapper) {
    return ((RevisionConverter<T, D>) revisionConverter).toRevisionModelDto(revision, rev -> mapper.apply(rev.getEntity()));
  }
}
