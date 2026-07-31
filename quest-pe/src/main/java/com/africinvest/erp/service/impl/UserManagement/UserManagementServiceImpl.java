package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.commons.UserExtraDetails;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.rbac.FundDocumentCategoryAccess;
import com.africinvest.erp.domain.rbac.RoleBasedAccessConfiguration;
import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.domain.task.*;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.AIUserLogInfo;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.committee.CommitteeOperationDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.commons.UserNotificationDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.userManagement.*;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.exception.ValidationUsernameException;
import com.africinvest.erp.repository.committee.*;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.AlertAssigneeRepository;
import com.africinvest.erp.repository.company.AffiliateRepository;
import com.africinvest.erp.repository.company.ManualAlertNotificationRepository;
import com.africinvest.erp.repository.company.MeetingRepository;
import com.africinvest.erp.repository.crm.ActivityRepository;
import com.africinvest.erp.repository.crm.ContactEmailRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.dashboard.DashboardLayoutRepository;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.deliverable.CompanyMetricResponsibleRepository;
import com.africinvest.erp.repository.deliverable.MetricTemplateInstanceReviewRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fees.FeesHistoryRepository;
import com.africinvest.erp.repository.fees.FeesRepository;
import com.africinvest.erp.repository.fund.*;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.repository.rbac.FundDocumentAccessConfigRepository;
import com.africinvest.erp.repository.rbac.FundDocumentCategoryAccessRepository;
import com.africinvest.erp.repository.rbac.RoleBasedAccessConfigurationRepository;
import com.africinvest.erp.repository.relations.UserDynamicLinkRepository;
import com.africinvest.erp.repository.savedSearch.SavedSearchRepository;
import com.africinvest.erp.repository.shared.dynamicTable.DynamicTableColumnRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingCapitalIncreaseParameterRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingSimpleParameterRepository;
import com.africinvest.erp.repository.specification.AIUserSpecification;
import com.africinvest.erp.repository.task.*;
import com.africinvest.erp.repository.userManagement.*;
import com.africinvest.erp.repository.workflow.*;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.UserManagement.IUserManagementService;
import com.africinvest.erp.service.UserManagement.IUserSecurityService;
import com.africinvest.erp.service.accessRights.ITeamMapService;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.utils.constants.RegexConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserManagementServiceImpl implements IUserManagementService {

    private final AIUserRepository aiuserRepository;
    private final RoleRepository roleRepository;
    private final DocumentRepository documentRepository;
    private final DynamicStatusModificationRequestRepository dynamicStatusModificationRequestRepository;
    private final DelegationTaskRepository delegationTaskRepository;
    private final TaskRepository taskRepository;
    private final NotificationRepository notificationRepository;
    private final DynamicValidationRequestRepository dynamicValidationRequestRepository;
    private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
    private final IAfricinvestEntityService africinvestEntityService;
    private final ActionRepository actionRepository;
    private final ActivityRepository activityRepository;
    private final EventReposiroty eventRepository;
    private final MoreInformationRequestRepository moreInformationRequestRepository;
    private final ValidationRequestRepository validationRequestRepository;
    private final StatusModificationRequestRepository statusModificationRequestRepository;
    private final AffiliateRepository affiliateRepository;
    private final ContactRepository contactRepository;
    private final TeamMemberInstanceRepository teamMemberInstanceRepository;
    private final ParameterMapper parameterMapper;
    private final ShareholdingSimpleParameterRepository shareholdingSimpleParameterRepository;
    private final ShareholdingCapitalIncreaseParameterRepository shareholdingCapitalIncreaseParameterRepository;
    private final AIUserLogInfoRepository aiUserLogInfoRepository;
    private final IInvestorPortalAccessTokenRepository accessTokenRepository;
    private final CommitteeUserMembershipRepository committeeUserMembershipRepository;
    private final ManualTaskRepository manualTaskRepository;
    private final MessageNotificationRepository messageNotificationRepository;
    private final UpdateDocumentRequestRepository updateDocumentRequestRepository;
    private final ResetPasswordRequestRepository resetPasswordRequestRepository;
    private final FundRepository fundRepository;
    private final FundMeetingRepository fundMeetingRepository;
    private final SPVRepository spvRepository;
    private final MeetingRepository meetingRepository;
    private final CompanyMetricResponsibleRepository companyMetricResponsibleRepository;
    private final ChatRepository chatEntityRepository;
    private final RoleBasedAccessConfigurationRepository roleBasedAccessConfigurationRepository;
    private final FundDocumentAccessConfigRepository fundDocumentAccessConfigRepository;
    private final FundDocumentCategoryAccessRepository fundDocumentCategoryAccessRepository;
    private final DeliverableTaskRequestRepository deliverableTaskRequestRepository;
    private final DeliverableTaskDispatchRepository deliverableTaskDispatchRepository;
    private final DeliverableTaskInstanceRepository deliverableTaskInstanceRepository;
    private final DeliverableTaskInstanceValidationRepository deliverableTaskInstanceValidationRepository;
    private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
    private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
    private final ValidationStepTaskRepository validationStepTaskRepository;
    private final FeesHistoryRepository feesHistoryRepository;
    private final FundRaisingRepository fundRaisingRepository;
    private final DashboardLayoutRepository dashboardLayoutRepository;
    private final FeesRepository feesRepository;
    private final ContactEmailRepository contactEmailRepository;
    private final ProcessCommentRepository processCommentRepository;
    private final MetricTemplateInstanceReviewRepository metricTemplateInstanceReviewRepository;
    private final ProcessCommentReplyRepository processCommentReplyRepository;
    private final AccountAccessTokenRepository accountAccessTokenRepository;
    private final HostAccessTokenRepository hostAccessTokenRepository;
    private final OperationMapper operationMapper;
    private final AIUserMapper aiUserMapper;
    private final DealCompanyParametersMapper dealCompanyParametersMapper;
    private final AfricinvestEntityMapper africinvestEntityMapper;
    private final CommitteeOperationMapper committeeOperationMapper;
    private final IConversationMembersService conversationMembersService;
    private final ITeamMapService teamMapService;
    private final IDocumentService documentService;
    private final IComplianceAlertService complianceAlertService;
    private final MetricOperationMapper metricOperationMapper;
    private final IUserSecurityService userSecurityService;
    private final MailReceiverRepository mailReceiverRepository;
    private final WorkflowDefinitionMapper workflowDefinitionMapper;
    private final UserDynamicLinkRepository userDynamicLinkRepository;
    private final IUserSessionRepository userSessionRepository;
    private final IPasswordHistoryRepository passwordHistoryRepository;
    private final CommitteeParticipantRepository committeeParticipantRepository;
    private final SavedSearchRepository savedSearchRepository;
    private final AlertAssigneeRepository alertAssigneeRepository;
    private final DynamicTableColumnRepository dynamicTableColumnRepository;
    private final ActionFollowUpRepository actionFollowUpRepository;
    private final SignatureRepository signatureRepository;
    private final ManualAlertNotificationRepository manualAlertNotificationRepository;
    private final ConditionFollowUpRepository conditionFollowUpRepository;


    //  private final OktaUserManagementService oktaUserManagementService;

    @Value("${application.rootApplicationUrl}")
    private String rootApplicationUrl;

    @Value("${multiple.subSidiary:#{null}}")
    private String multipleSubSidiary;

    @Value("${application.client}")
    private String client;
    private List<String> searchFields = new ArrayList<>(Arrays.asList("firstName", "lastName", "login", "email"));

    /**
     * return the details of the connected user to be displayed in the nav-bar
     */
    @Override
    public AIUserProfileViewDto getUser(Principal principal) throws UserNotFoundException {
        AIUser user = aiuserRepository.findByLogin(principal.getName());
        if (user == null) {
            throw new UserNotFoundException();
        }
        return aiUserMapper.aiUserToAIUserProfileViewDto(user);
    }

    @Override
    public AIUserDto getCurrentUser(Principal principal) throws UserNotFoundException {
        AIUser user = aiuserRepository.findByLogin(principal.getName());
        if (user == null) {
            throw new UserNotFoundException();
        }
        return aiUserMapper.aiUsertoAIUserDto(user);
    }

    @Override
    public AIUserListViewDto getUser(Long id) throws UserNotFoundException {
        return aiUserMapper.aiUserToAIUserListViewDto(aiuserRepository.findById(id).orElse(null));
    }

    @Override
    public AfricinvestEntityDto getUserById(long id) {

        return africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(
                africinvestEntitySummaryRepository.findByIdAndTypeInAndActiveTrue(id, AfricinvestEntityEnumType.USER));
    }

    /**
     * Update the details of the profile
     */
    @Override
    @Transactional
    public AIUserProfileViewDto updateProfile(Principal principal, AIUserProfileViewDto profile) throws UserNotFoundException {
        AIUserProfileViewDto aiUserProfileViewDto = null;
        AIUser user = aiuserRepository.findById(profile.getId()).orElse(null);
        if (user != null) {
            if (profile.getEmail() != null) {
                user.setEmail(profile.getEmail());
            }
            if (profile.getFirstName() != null) {
                user.setFirstName(profile.getFirstName());
            }
            if (profile.getLanguage() != null) {
                user.setLanguage(profile.getLanguage());
            }
            if (profile.getLastName() != null) {
                user.setLastName(profile.getLastName());
            }
            if (profile.getLogin() != null) {
                user.setLogin(profile.getLogin());
            }
            if (profile.getUserSubSidiary() != null) {
                user.setUserSubSidiary(parameterMapper.SubsidiaryParmeterDtoListToSubsidiaryParmeterList(profile.getUserSubSidiary()));
            }
            user.setBackOffice(profile.isBackOffice());
            user.setSuperAdmin(true);
            if (profile.getImageDto() != null) {
                Document image = documentRepository.findById(profile.getImageDto().getId()).orElse(null);
                documentService.removeStagingTagFromDocument(image);
                user.setImage(image);
            } else {
                user.setImage(null);
            }
            if (profile.getRoles() != null) {
                user.getRoles().clear();
                for (RoleDto role : profile.getRoles()) {
                    user.getRoles().add(roleRepository.findById(role.getId()).orElse(null));
                }
            }
            if (profile.getPosition() != null) {
                user.setPosition(parameterMapper.parameterDtoToParameter(profile.getPosition()));
            } else {
                user.setPosition(null);
            }
            if (profile.getOffice() != null) {
                user.setOffice(dealCompanyParametersMapper.officeDtoToOffice(profile.getOffice()));
            } else {
                user.setOffice(null);
            }
            user.setCustomWorkflow(workflowDefinitionMapper.customWorkflowDtoToCustomWorkflow(profile.getCustomWorkflow()));
            user.setLockScreenEnabled(profile.isLockScreenEnabled());
            user.setLockScreenInactivityDuration(profile.getLockScreenInactivityDuration());
            this.updateTemporaryAccess(profile, user);
            AIUser userSaved = aiuserRepository.save(user);
            AfricinvestEntitySummary summary = africinvestEntitySummaryRepository.findById(userSaved.getId()).get();
            summary.setName(userSaved.constructFullName());
            summary.setExtraDetails(new UserExtraDetails(userSaved));
            africinvestEntitySummaryRepository.save(summary);
            aiUserProfileViewDto = aiUserMapper.aiUserToAIUserProfileViewDto(userSaved);

        } else {
            throw new UserNotFoundException();
        }
        return aiUserProfileViewDto;
    }

    @Transactional
    public void updateTemporaryAccess(AIUserProfileViewDto profile, AIUser user) {
        user.setTemporaryAccess(profile.getTemporaryAccess());
        user.setTemporaryAccessStartDate(profile.getTemporaryAccessStartDate());
        user.setTemporaryAccessEndDate(profile.getTemporaryAccessEndDate());
    }


    /**
     * return the list of users (dto) to display in the user List view
     */
    @Override
    public ResultListWrapper<AIUserListViewDto> getUserList(int pageNumber, int itemPerPage) {
        List<AIUserListViewDto> userListDto = new ArrayList<>();
        List<AIUser> userList = aiuserRepository.findAllActiveByPage(PageRequest.of(pageNumber - 1, itemPerPage)).getContent();
        if (!(userList.isEmpty())) {
            for (AIUser user : userList) {
                userListDto.add(aiUserMapper.aiUserToAIUserListViewDto(user));
            }
        }
        Long count = aiuserRepository.countAllActive();
        return new ResultListWrapper<>(count, userListDto);
    }

    /**
     * disable list of users
     */
    @Override
    @Transactional
    public void disableUser(List<AIUserListViewDto> UsersToDisable) throws UserNotFoundException {
        List<AIUser> listToDisable = new ArrayList<>();
        for (AIUserListViewDto aiUserListViewDto : UsersToDisable) {
            AIUser user = aiuserRepository.findById(aiUserListViewDto.getId())
                    .orElseThrow(UserNotFoundException::new);

            boolean disabled = aiUserListViewDto.isDisabled();
            // Remove active access only when disabling the user.
            if (disabled) {
                userSessionRepository.deleteByUserId(user.getId());
                accessTokenRepository.deleteByUserId(user.getId());
                accountAccessTokenRepository.deleteByUser(user);
            }
            user.setDisabled(disabled);
            user.setEnabled(!disabled);

            if (user.getSummary() != null) {
                user.getSummary().setActive(!disabled);
            }
            listToDisable.add(user);
        }
        aiuserRepository.saveAll(listToDisable);
    }

    /**
     * add a new user
     */
    @Override
    @Transactional
    public AIUserProfileViewDto addUser(AIUserProfileViewDto profile) throws ValidationUsernameException {
        AIUser user = createUser(profile);
        validateUsername(user.getUsername());
        userSecurityService.handleTemporaryAccess(profile, user);
        String generatedPassword = userSecurityService.setEmailAndSendPassword(profile, user);
        AIUser savedUser = aiuserRepository.save(user);
        userSecurityService.updatePasswordHistory(savedUser, generatedPassword, this.userSecurityService.isPasswordChangeRequiredOnFirstUse());
        addUserToConversationsIfNew(profile, savedUser);
        saveUserSummary(savedUser);

        return aiUserMapper.aiUserToAIUserProfileViewDto(savedUser);
    }

    private void addUserToConversationsIfNew(AIUserProfileViewDto profile, AIUser savedUser) {
        if (profile.getId() == null) {
            conversationMembersService.addNewUserToExistingInvestorConversations(savedUser);
        }
    }

    private void saveUserSummary(AIUser savedUser) {
        AfricinvestEntitySummary userSummary = new AfricinvestEntitySummary(savedUser.getId(), savedUser.constructFullName(),
                AfricinvestEntityEnumType.USER, "USER");
        userSummary.setAfricinvestEntity(savedUser);
        africinvestEntitySummaryRepository.save(userSummary);

        MailReceiver mailReceiver = new MailReceiver(savedUser);
        mailReceiverRepository.save(mailReceiver);
    }

    private AIUser createUser(AIUserProfileViewDto profile) {
        AIUser user = aiUserMapper.aiUserProfileViewDtoToAIUser(profile);
        if (profile.getOffice() != null) {
            user.setOffice(dealCompanyParametersMapper.officeDtoToOffice(profile.getOffice()));
        }
        user.setSuperAdmin(true);
        user.setCreationDate(new Date());
        user.setType(AIUserTypeEnum.USER);
        user.setAccountStatus(UserAccountStatusEnum.ACCOUNT_CREATED);
        return user;
    }

    private void validateUsername(String username) throws ValidationUsernameException {
        if (username != null && !username.matches(RegexConstants.USERNAME_PATTERN)) {
            throw new ValidationUsernameException();
        }
    }


    @Override
    public List<AIUserListViewDto> getUsers() {
        List<AIUser> aiuser = aiuserRepository.findUsers();
        List<AIUserListViewDto> dto = new ArrayList<>();
        for (AIUser user : aiuser) {
            dto.add(aiUserMapper.aiUserToAIUserListViewDto(user));
        }
        return dto;
    }

    @Override
    public Map<String, Boolean> verifyUserExistence(Long id) {
        Map<String, Boolean> result = new HashMap<>();
        String verification = aiuserRepository.userExistence(id);
        result.put("exist", verification.equals("1"));
        return result;
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        AIUser user = aiuserRepository.findById(id).orElse(null);
        conversationMembersService.deleteUserMember(user);
        actionRepository.deleteOwner(id);
        activityRepository.deleteInternalParticipant(id);
        activityRepository.deleteIntroducer(id);
        eventRepository.deleteUser(id);
        moreInformationRequestRepository.updateApplicantOnUserDelete(id);
        notificationRepository.deleteOnUserDelete(id);
        statusModificationRequestRepository.updateOnUserDelete(id);
        validationRequestRepository.updateOnUserDelete(id);
        affiliateRepository.deleteUserRepresentative(id);
        contactRepository.updateOnUserDelete(id);
        teamMemberInstanceRepository.updateOnUserDelete(id, user.getUniqueName());
        shareholdingSimpleParameterRepository.updateOnAEDelete(id);
        shareholdingCapitalIncreaseParameterRepository.updateOnAEDelete(id);
        accessTokenRepository.deleteByUserId(id);
        updateDocumentOnDeleteUser(user);
        aiUserLogInfoRepository.deleteByLoggedUser_Id(id);
        committeeUserMembershipRepository.deleteByUser_Id(id);
        updateManualtask(user);
        updateMessageNotification(user);
        updateUpdateDocumentRequest(user);
        updateWhiteListUsersBlackListUsers(user);
        updateFundWhiteListUsersBlackListUsers(user);
        updateTasks(user);
        updateDynamicStatusModificationRequest(user);
        feesHistoryRepository.updateOnUserDelete(user);
        metricTemplateInstanceReviewRepository.updateOnUserDelete(user);
        fundRaisingRepository.findBySourceContains(user).forEach(fr -> fr.getSource().removeIf(e -> e.getId().equals(user.getId())));
        contactEmailRepository.updateOnUserDelete(user);
        dashboardLayoutRepository.updateOnDeleteUser(user);
        contactRepository.findByFollowersContains(user)
                .forEach(contact -> contact.getFollowers().removeIf(e -> e.getId().equals(user.getId())));
        processCommentRepository.updateProcessCommentOnUserDelete(user);
        processCommentReplyRepository.updateProcessCommentReplyUserOnUserDelete(user);
        processCommentReplyRepository.updateProcessCommentRepliedToOnUserDelete(user);
        accountAccessTokenRepository.deleteByUser(user);
        hostAccessTokenRepository.deleteByUser(user);
        fundMeetingRepository.findByParticipantsContains(user.getSummary())
                .forEach(fund -> fund.getParticipants().removeIf(e -> e.getId().equals(user.getId())));
        spvRepository.findByInternalManagersContains(user)
                .forEach(spv -> spv.getInternalManagers().removeIf(e -> e.getId().equals(user.getId())));
        meetingRepository.findByParticipantsContains(user.getSummary())
                .forEach(fund -> fund.getParticipants().removeIf(e -> e.getId().equals(user.getId())));
        deleteFundDependencies(user);
        updateRole(user);
        updateChatEntity(user);
        updateDeliverableTaskRequest(user);
        this.dissociateUserFromDynamicLinks(user);
        this.deleteUserRelatedUserSession(user);
        feesRepository.updateFeesProviderOnUserDelete(user);
        companyMetricResponsibleRepository.findByResponsiblesContains(user).stream()
                .forEach(cmp -> cmp.getResponsibles().removeIf(e -> e.getId().equals(user.getId())));
        resetPasswordRequestRepository.deleteByUser_Id(id);
        complianceAlertService.deleteComplianceAlert(user.getId(), AfricinvestEntityEnumType.USER);
        passwordHistoryRepository.deleteJoinTableByUserId(id);
        passwordHistoryRepository.deleteByUser(user);
        committeeParticipantRepository.deleteByUser(user);
        savedSearchRepository.deleteByOfUser(user);
        alertAssigneeRepository.deleteByAssignee(id);
        dynamicTableColumnRepository.deleteTableColumnsByUserId(id);
        dynamicTableColumnRepository.deleteByUserId(id);
        if (user.getSummary() != null) {
            contactRepository.clearContactOwnerShortcut(user.getSummary().getId());
        }
        actionFollowUpRepository.deleteByUserId(id);
        signatureRepository.updateOnUserDelete(id);
        manualTaskRepository.deleteUserAssignments(id);
        aiuserRepository.clearUserFromRevisions(id);
        manualAlertNotificationRepository.updateOnUserDelete(id);
        conditionFollowUpRepository.deleteByAiUserId(id);
        africinvestEntityService.deleteAfricinvestEntity(user);
        teamMapService.updateTeammateMap();
    }

    public void dissociateUserFromDynamicLinks(AIUser user) {
        List<UserDynamicLink> userDynamicLinks = userDynamicLinkRepository.findDynamicLinkByUserId(user.getId());
        userDynamicLinks.forEach(dynamicLink -> {
            dynamicLink.setUser(null);
        });
        userDynamicLinkRepository.saveAll(userDynamicLinks);
    }

    public void deleteUserRelatedUserSession(AIUser user) {
        userSessionRepository.deleteByUserId(user.getId());
    }

    public void updateDeliverableTaskRequest(AIUser user) {
        deliverableTaskRequestRepository.findByIncludedUsersContains(user)
                .forEach(task -> task.getIncludedUsers().removeIf(e -> e.getId().equals(user.getId())));
        deliverableTaskRequestRepository.findByExcludedUsersContains(user)
                .forEach(task -> task.getExcludedUsers().removeIf(e -> e.getId().equals(user.getId())));
        deliverableTaskRequestRepository.findByIncludedUsersAfterSendingContains(user)
                .forEach(task -> task.getIncludedUsersAfterSending().removeIf(e -> e.getId().equals(user.getId())));
        deliverableTaskRequestRepository.findByIncludedUsersBeforeSendingContains(user)
                .forEach(task -> task.getIncludedUsersBeforeSending().removeIf(e -> e.getId().equals(user.getId())));
    }

    public void deleteFundDependencies(AIUser user) {
        fundRepository.findByLegalRepresentativeContains(user)
                .forEach(fund -> fund.getLegalRepresentative().removeIf(e -> e.getId().equals(user.getId())));
        fundRepository.findByKeyPersonContains(user).forEach(fund -> fund.getKeyPerson().removeIf(e -> e.getId().equals(user.getId())));
        fundRepository.findByAcCompositionContains(user).forEach(fund -> fund.getAcComposition().removeIf(e -> e.getId().equals(user.getId())));
        fundRepository.findByIcCompositionContains(user).forEach(fund -> fund.getIcComposition().removeIf(e -> e.getId().equals(user.getId())));
    }

    private void updateChatEntity(AIUser user) {
        chatEntityRepository.updateSenderOnUserDelete(user);
        List<ChatEntity> msgs = chatEntityRepository.findByReceiversContains(user);
        AfricinvestEntitySummary ae = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(user.getId());
        msgs.addAll(chatEntityRepository.findByRelatedToContains(ae));
        msgs.forEach(msg -> {
            msg.getReceivers().removeIf(e -> e.getId().equals(user.getId()));
            msg.getRelatedTo().removeIf(e -> e.getId().equals(ae.getId()));
        });
        chatEntityRepository.saveAll(msgs);
    }

    private void updateDocumentOnDeleteUser(AIUser user) {
        documentRepository.findByBlackListedUsersContains(user)
                .forEach(doc -> doc.getBlackListedUsers().removeIf(e -> e.getId().equals(user.getId())));
        documentRepository.findByAuthorizedUsersContains(user)
                .forEach(doc -> doc.getAuthorizedUsers().removeIf(e -> e.getId().equals(user.getId())));
        documentRepository.updateOwnerOnUserDelete(user, user.getUniqueName());
    }

    @Transactional
    public void updateDynamicStatusModificationRequest(AIUser user) {
        List<DynamicStatusModificationRequest> requestList = dynamicStatusModificationRequestRepository.findByApplicant(user);
        requestList.forEach(request -> request.setApplicant(null));
    }

    private void updateRole(AIUser user) {
        List<Role> roles = roleRepository.findByEmailBlacklistContainsOrPhoneBlacklistContainsOrDocumentBlacklistContains(user, user, user);
        roles.forEach(role -> {
            role.getEmailBlacklist().removeIf(e -> e.getId().equals(user.getId()));
            role.getPhoneBlacklist().removeIf(e -> e.getId().equals(user.getId()));
            role.getDocumentBlacklist().removeIf(e -> e.getId().equals(user.getId()));
        });
        roleRepository.saveAll(roles);
    }

    @Transactional
    public void updateTasks(AIUser user) {
        // DeliverableTaskInstance
        List<DeliverableTaskInstance> deliverableTaskInstances = deliverableTaskInstanceRepository.findByUserValidatorsContainsAndStatusNotLike(
                user, TaskStatusEnum.NOT_ANSWERED);
        deliverableTaskInstances.addAll(
                deliverableTaskInstanceRepository.findByArchivedByUsersContainsAndStatusNotLike(user, TaskStatusEnum.NOT_ANSWERED));
        deliverableTaskInstances.forEach(task -> {
            task.getUserValidators().removeIf(e -> e.getId().equals(user.getId()));
            task.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId()));
        });
        deliverableTaskInstanceRepository.saveAll(deliverableTaskInstances);
        // DeliverableTaskinstanceValidation
        List<DeliverableTaskInstanceValidation> deliverableTaskInstanceValidations = deliverableTaskInstanceValidationRepository.findByConcernedUserAndStatusNotLike(
                user, TaskStatusEnum.NOT_ANSWERED);
        deliverableTaskInstanceValidations.addAll(
                deliverableTaskInstanceValidationRepository.findByArchivedByUsersContainsAndStatusNotLike(user, TaskStatusEnum.NOT_ANSWERED));
        deliverableTaskInstanceValidationRepository.deleteAll(deliverableTaskInstanceValidations);
        // DeliverableTaskDispatch
        List<DeliverableTaskDispatch> deliverableTaskDispatches = deliverableTaskDispatchRepository.findByUsersValidatorsContainsAndStatusNotLike(
                user, TaskStatusEnum.NOT_ANSWERED);
        deliverableTaskDispatches.addAll(
                deliverableTaskDispatchRepository.findByArchivedByUsersContainsAndStatusNotLike(user, TaskStatusEnum.NOT_ANSWERED));
        deliverableTaskDispatches.addAll(
                deliverableTaskDispatchRepository.findByTaskOwnersContainsAndStatusNotLike(user, TaskStatusEnum.NOT_ANSWERED));
        deliverableTaskDispatches.forEach(task -> {
            task.getUsersValidators().removeIf(e -> e.getId().equals(user.getId()));
            task.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId()));
            task.getTaskOwners().removeIf(e -> e.getId().equals(user.getId()));
        });
        deliverableTaskDispatchRepository.saveAll(deliverableTaskDispatches);
        // DynamicMoreInformationRequest
        List<DynamicMoreInformationRequest> dynamicMoreInformationRequests = dynamicMoreInformationRequestRepository.findByConcernedAndAnswerIsNotNull(
                user);
        dynamicMoreInformationRequests.addAll(
                dynamicMoreInformationRequestRepository.findByCreatedByAndAnswerIsNotNullAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatus(
                        user, TaskStatusEnum.NOT_ANSWERED));
        dynamicMoreInformationRequests.forEach(task -> {
            if (Objects.equals(task.getConcerned().getId(), user.getId())) {
                task.setConcerned(null);
            }
            if (Objects.equals(task.getCreatedBy().getId(), user.getId())) {
                task.setCreatedBy(null);
            }
        });
        dynamicMoreInformationRequestRepository.saveAll(dynamicMoreInformationRequests);
        // DynamicValidationRequest
        List<DynamicValidationRequest> dynamicValidationRequests = dynamicValidationRequestRepository.findByValidatorAndStatusNotLike(user,
                TaskStatusEnum.NOT_ANSWERED);
        dynamicValidationRequests.forEach(task -> task.setValidator(null));
        dynamicValidationRequestRepository.saveAll(dynamicValidationRequests);
        // UploadArtifactTask
        uploadArtifactTaskRepository.updateByDelegateUser(user);
        uploadArtifactTaskRepository.findByArchivedByUsersContainsAndStatusNotLike(user, TaskStatusEnum.NOT_ANSWERED)
                .forEach(task -> task.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId())));
        // ValidationArtifactTask
        validationArtifactTaskRepository.updateByDelegateUser(user);
        List<ValidationArtifactTask> validationArtifactTasks = validationArtifactTaskRepository.findByArchivedByUsersContainsAndStatusNotLike(
                user, TaskStatusEnum.NOT_ANSWERED);
        validationArtifactTasks.forEach(task -> task.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId())));
        validationArtifactTaskRepository.saveAll(validationArtifactTasks);
        // ValidationStepTask
        List<ValidationStepTask> validationStepTasks = validationStepTaskRepository.findByArchivedByUsersContainsAndStatusNotLike(user,
                TaskStatusEnum.NOT_ANSWERED);
        validationStepTasks.forEach(task -> task.getArchivedByUsers().removeIf(e -> e.getId().equals(user.getId())));
        validationStepTaskRepository.saveAll(validationStepTasks);
        validationStepTaskRepository.updateByDelegateUser(user);

        delegationTaskRepository.findBySender(user).forEach(task -> task.setSender(null));
        delegationTaskRepository.findByDelegate(user).forEach(task -> task.setDelegate(null));

        taskRepository.updateByCreatedBy(user.getId());
    }

    private void updateManualtask(AIUser assignee) {
        List<ManualTask> manualTasks = manualTaskRepository.findByAssigneesAndStatusNotLike(assignee, TaskStatusEnum.NOT_ANSWERED);
        manualTasks.forEach(manualTask -> manualTask.getAssignees().removeIf(e -> e.getId().equals(assignee.getId())));
        manualTaskRepository.saveAll(manualTasks);
        manualTaskRepository.findByCreatedBy(assignee).forEach(task -> task.setCreatedBy(null));
    }

    private void updateMessageNotification(AIUser receiver) {
        List<MessageNotification> messageNotifications = messageNotificationRepository.findMessageNotificationsByReceiver(receiver);
        messageNotifications.forEach(messageNotification -> messageNotification.setReceiver(null));
        messageNotificationRepository.saveAll(messageNotifications);
    }

    private void updateUpdateDocumentRequest(AIUser concernedUser) {
        List<UpdateDocumentRequest> updateDocumentRequests = updateDocumentRequestRepository.findUpdateDocumentRequestsByConcernedUsersAndValidatedIsNotNull(
                concernedUser);
        updateDocumentRequests.forEach(
                updateDocumentRequest -> updateDocumentRequest.getConcernedUsers().removeIf(e -> e.getId().equals(concernedUser.getId())));
        updateDocumentRequestRepository.saveAll(updateDocumentRequests);
        updateDocumentRequestRepository.findUpdateDocumentRequestsByRequestedBy(concernedUser).forEach(task -> task.setRequestedBy(null));
        updateDocumentRequestRepository.findByArchivedByUsersContainsAndStatusNotLike(concernedUser, TaskStatusEnum.NOT_ANSWERED)
                .forEach(task -> task.getArchivedByUsers().removeIf(e -> e.getId().equals(concernedUser.getId())));
    }

    private void updateWhiteListUsersBlackListUsers(AIUser user) {
        List<RoleBasedAccessConfiguration> roleBasedAccessConfigurations = roleBasedAccessConfigurationRepository.findByWhiteListUsersContainsOrBlackListUsersContains(
                user, user);
        roleBasedAccessConfigurations.forEach(role -> {
            role.getWhiteListUsers().removeIf(e -> e.getId().equals(user.getId()));
            role.getBlackListUsers().removeIf(e -> e.getId().equals(user.getId()));
        });
        roleBasedAccessConfigurationRepository.saveAll(roleBasedAccessConfigurations);
    }

    private void updateFundWhiteListUsersBlackListUsers(AIUser user) {
        List<FundDocumentAccessConfig> configurations = fundDocumentAccessConfigRepository.findByWhiteListContainsOrBlackListContains(user,
                user);
        configurations.forEach(role -> {
            role.getWhiteList().removeIf(e -> e.getId().equals(user.getId()));
            role.getBlackList().removeIf(e -> e.getId().equals(user.getId()));
        });
        fundDocumentAccessConfigRepository.saveAll(configurations);

        List<FundDocumentCategoryAccess> fundDocumentCategoryAccesses = fundDocumentCategoryAccessRepository.findByWhiteListUsersContainsOrBlackListUsersContainsOrAuthorizedUsersContains(
                user, user, user);
        fundDocumentCategoryAccesses.forEach(role -> {
            role.getWhiteListUsers().removeIf(e -> e.getId().equals(user.getId()));
            role.getBlackListUsers().removeIf(e -> e.getId().equals(user.getId()));
            role.getAuthorizedUsers().removeIf(e -> e.getId().equals(user.getId()));
        });
        fundDocumentCategoryAccessRepository.saveAll(fundDocumentCategoryAccesses);
    }

    @Override
    @Transactional(readOnly = true)
    public AIUserConfigurationDto getUserConfiguration(Principal principal) throws UserNotFoundException {
        AIUserConfigurationDto userConfiguration = new AIUserConfigurationDto();
        AIUser user = aiuserRepository.findByLoginWithRolesAndOperations(principal.getName());
        if (user == null) {
            throw new UserNotFoundException();
        }
        userConfiguration.setUser(aiUserMapper.aiUserToAIUserProfileViewDto(user));
        List<OperationDto> userOperations = new ArrayList<>();
        List<CommitteeOperationDto> userCommitteeOperations = new ArrayList<>();
        Set<MetricOperationDto> userMetricOperations = new HashSet<>();
        List<Role> staticUserRoles = user.getRoles().stream().filter(role -> role.getRoleType().equals(RoleTypeEnum.STATIC))
                .collect(Collectors.toList());
        for (Role role : staticUserRoles) {
            userOperations.addAll(
                    role.getOperations().stream().map(operation -> operationMapper.operationToOperationDto(operation)).collect(Collectors.toList()));
            userOperations.addAll(
                    role.getCommitteeOperations().stream().map(operation -> committeeOperationMapper.committeeOperationToOperationDto(operation))
                            .collect(Collectors.toList()));
            userCommitteeOperations.addAll(role.getCommitteeOperations().stream()
                    .map(operation -> committeeOperationMapper.committeeOperationToCommitteeOperationDto(operation)).collect(Collectors.toList()));
            userMetricOperations.addAll(metricOperationMapper.metricOperationSetToMetricOperationDtoSet(role.getMetricOperations()));
        }
        userConfiguration.setOperations(userOperations);
        userConfiguration.setCommitteeOperations(userCommitteeOperations);
        userConfiguration.setMetricOperations(userMetricOperations);
        UserNotificationDto notificationDto = new UserNotificationDto();
        notificationDto.setSize(notificationRepository.countAllBySeenFalseAndUser(user));
        userConfiguration.setNotifications(notificationDto);
        Long validationRequestSize = dynamicValidationRequestRepository.countByValidatorAndStatusAndHasMoreInformationRequestFalseAndArchivedFalseOrderByCreationDateDesc(
                user, TaskStatusEnum.NOT_ANSWERED);
        Long moreInformationRequest = dynamicMoreInformationRequestRepository.countByCreatedByAndCurrentMoreInformationRequestTrueAndDynamicValidationRequestStatusAndArchivedFalseOrderByCreationDateDesc(
                user, TaskStatusEnum.NOT_ANSWERED);

        userConfiguration.setTasksSize(validationRequestSize + moreInformationRequest);
        return userConfiguration;
    }

    @Override
    public List<AIUser> extractUsersByRole(RoleDto roleDto) {
        List<AIUser> usersByRole = new ArrayList<>();
        if (roleDto.getRoleType().equals(RoleTypeEnum.STATIC)) {
            usersByRole = aiuserRepository.findAllActiveUsersByStaticRole(roleDto.getId());
        } else {
            Role dynamicRole = roleRepository.findById(roleDto.getId()).orElse(null);
            List<Long> officeIds = dynamicRole.getOffices().stream().mapToLong(Office::getId).boxed().collect(Collectors.toList());
            List<Long> roleIds = dynamicRole.getRoles().stream().mapToLong(Role::getId).boxed().collect(Collectors.toList());
            List<Long> fundIds = dynamicRole.getFunds().stream().mapToLong(AfricinvestEntity::getId).boxed().collect(Collectors.toList());
            List<Long> dealIds = dynamicRole.getDeals().stream().mapToLong(Deal::getId).boxed().collect(Collectors.toList());
            List<Long> positionIds = dynamicRole.getPositions().stream().mapToLong(Parameter::getId).boxed().collect(Collectors.toList());
            if (!officeIds.isEmpty() || !fundIds.isEmpty() || !roleIds.isEmpty() || !dealIds.isEmpty() || !positionIds.isEmpty()) {
                usersByRole = (List<AIUser>) aiuserRepository.findAuthorizedUsersByRoleCriteria(officeIds, fundIds, roleIds, dealIds, positionIds)
                        .getResults();
            }
        }
        return usersByRole;
    }

    @Override
    public ResultListWrapper<AIUserLogInfoDto> getUserLogInfo(Long userId, int page, int itemPerPage) {
        List<AIUserLogInfoDto> userLogsDto;
        List<AIUserLogInfo> logList = aiUserLogInfoRepository.findLogInfoPageByUser(userId, PageRequest.of(page - 1, itemPerPage)).getContent();
        userLogsDto = logList.stream().map(log -> aiUserMapper.aiUserLogInfoToAIUserLogInfoDto(log)).collect(Collectors.toList());
        Long count = aiUserLogInfoRepository.countByUser(userId);
        return new ResultListWrapper<>(count, userLogsDto);
    }

    @Override
    @Transactional
    public ResultListWrapper<AIUserListViewDto> getUserPage(PageRequest pageRequest, SpecificationConfig specificationConfig) {
        specificationConfig.setSearchFields(searchFields);
        Specification<AIUser> specification = Specification.where(
                new EntitySpecification<AIUser>(new AIUserSpecification(), specificationConfig));
        if (specificationConfig.getSearchTerm() != null
                && !specificationConfig.getSearchTerm().trim().isEmpty()) {

            specification = specification.and(
                    (root, query, criteriaBuilder) ->
                            criteriaBuilder.isFalse(root.get("disabled"))
            );
        }
        List<AIUser> users = aiuserRepository.findAll(specification, pageRequest).getContent();
        List<AIUserListViewDto> usersDto = users.stream().map(user -> aiUserMapper.aiUserToAIUserListViewDto(user))
                .collect(Collectors.toList());
        Long count = aiuserRepository.count(specification);
        return new ResultListWrapper<>(count, usersDto);
    }

    @Override
    public String getClient() {
        return client;
    }

    @Override
    public List<AIUserDto> getAllActiveUsers() {
        List<AIUser> users = aiuserRepository.findAllActive();
        return aiUserMapper.aiUserListToAIUserDtoList(users);
    }

    @Override
    public Boolean isMultipleSubSidiary() {
        return multipleSubSidiary != null && multipleSubSidiary.equals("true");
    }

//  @Transactional
//  @Override
//  public AIUserProfileViewDto addOktaUser(AIUserProfileViewDto profile) {
//    AIUser addedUser = oktaUserManagementService.createOktaUser(profile);
//    return aiUserMapper.aiUserToAIUserProfileViewDto(addedUser);
//  }
}
