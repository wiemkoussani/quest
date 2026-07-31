package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.InvestorPortalSession;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.investor.InvestorPortailLockedDto;
import com.africinvest.erp.dto.userManagement.AIUserPasswordDto;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.InvestorPortalUserDto;
import com.africinvest.erp.enumerations.*;
import com.africinvest.erp.exception.ActiveInvestorNotFoundException;
import com.africinvest.erp.exception.PasswordNotMatchedException;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.financial.PortalComparatorConfigurationRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.repository.specification.IPUserSpecification;
import com.africinvest.erp.repository.userManagement.IInvestorPortalAccessTokenRepository;
import com.africinvest.erp.repository.userManagement.InvestorPortalUserRepository;
import com.africinvest.erp.repository.userManagement.ResetPasswordRequestRepository;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.UserManagement.IInvestorPortalManagementService;
import com.africinvest.erp.service.UserManagement.IUserSecurityService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.erp.service.quartzMail.IMailObjectAssociatorService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorPortalManagementServiceImpl implements IInvestorPortalManagementService {

  private final InvestorPortalUserRepository ipUserRepository;
  private final IUserSecurityService userSecurityService;
  private final IEmailService emailService;
  private final IMailSender mailSender;
  private final IInvestorPortalAccessTokenRepository accessTokenRepository;
  private final ResetPasswordRequestRepository resetPasswordRequestRepository;
  private final PortalComparatorConfigurationRepository portalComparatorConfigurationRepository;
  private final InvestorPortalSession investorPortalSession;
  private final InvestorMapper investorMapper;
  private final AIUserMapper aiUserMapper;
  private final MailReceiverRepository mailReceiverRepository;
  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final IMailObjectAssociatorService mailObjectAssociator;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Value("${application.client}")
  private String client;

  @Value("${application.investorPortalRootApplicationUrl}")
  private String investorPortalRootApplicationUrl;

  private final InvestorPortalSession sessionBean;

  private List<String> searchFields =
      new ArrayList<>(Arrays.asList("firstName", "lastName", "login", "email"));

  @Override
  public InvestorPortalUserDto addInvestorPortalUser(InvestorPortalUserDto profile) {
    MailReceiver mailReceiver;
    InvestorPortalUser user = aiUserMapper.investorPortalUserDtoToInvestorPortalUser(profile);
    setUserInvestors(profile.getInvestors(), user);
    if (profile.getId() == null && profile.getEmail() != null) {
      user.setEmail(profile.getEmail());
      String password = userSecurityService.generateDefaultPasswordForUserAccount();
      emailService.sendNow(
          "Add User",
          () ->
              sendInvestorPortalDefaultPassword(user, password, sessionBean.getInvestorPortalRootApplicationUrl()));
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      String encodedPwd = encoder.encode(password);
      user.setPassword(encodedPwd);
      user.setCreationDate(new Date());
      user.setMustChangedPassword(true);
      user.setPasswordStatus(PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED);
      user.setAccountStatus(UserAccountStatusEnum.ACCOUNT_ACTIVATED);
      user.setEnabled(true);
    } else {
      InvestorPortalUser userDom = ipUserRepository.findById(user.getId()).get();
      user.setMustChangedPassword(userDom.isMustChangedPassword());
      user.setPassword(userDom.getPassword());
      user.setPasswordStatus(userDom.getPasswordStatus());
      user.setAccountStatus(userDom.getAccountStatus());
    }

    InvestorPortalUser userSaved = ipUserRepository.save(user);

    InvestorPortalUserDto aiUserDto =
        aiUserMapper.investorPortalUserToInvestorPortalUserDto(userSaved);
    if (user.getId() == null) {
      mailReceiver = new MailReceiver(userSaved);
      mailReceiverRepository.save(mailReceiver);
    }
    return aiUserDto;
  }

  private void setUserInvestors(Set<AfricinvestEntityDto> profileInvestors, InvestorPortalUser user) {
    List<Long> investorsIds = profileInvestors.stream()
        .filter(inv -> !Objects.equals(inv.getSubType(), AfricinvestEntityEnumType.VEHICLE.toString())).map(AfricinvestEntityDto::getId)
        .toList();
    List<Long> investorsVehiclesIds = profileInvestors.stream()
        .filter(inv -> Objects.equals(inv.getSubType(), AfricinvestEntityEnumType.VEHICLE.toString())).map(AfricinvestEntityDto::getId)
        .toList();
    Set<Investor> investors = new HashSet<>();
    investors.addAll(investorRepository.findByIdIn(investorsIds).get());
    investors.addAll(investorVehicleRepository.findByIdIn(investorsVehiclesIds));
    user.setInvestors(investors);
  }

  private void sendInvestorPortalDefaultPassword(
      InvestorPortalUser user, String password, String baseUrl) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.INVESTOR_DEFAULT_PWD);
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("password", password);
    extraParams.put("applicationBaseUrl", baseUrl);
    extraParams.put("client", client);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, user, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Default Password");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailTo(user.getEmail());
    mail.setMailCc(new String[]{});
    MailTask mailTask = mailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
    mailObjectAssociator.associateMailObjectToMailReceiver(
        mailTask, user.getId(), MailReceiverType.INVESTOR_PORTAL.getValue());
  }

  @Override
  public List<InvestorPortalUserDto> getInvestorUsers() {
    List<InvestorPortalUser> ipUsers = ipUserRepository.findInvestorPortalUsers();
    List<InvestorPortalUserDto> dto = new ArrayList<>();
    for (InvestorPortalUser user : ipUsers) {
      dto.add(aiUserMapper.investorPortalUserToInvestorPortalUserDto(user));
    }
    return dto;
  }

  @Override
  public InvestorPortalUserDto getInvestorUserById(Long id) {
    return aiUserMapper.investorPortalUserToInvestorPortalUserDto(
        ipUserRepository.findById(id).orElse(null));
  }

  @Override
  public AIUserProfileViewDto getPortalUser() throws UserNotFoundException {
    InvestorPortalUser currentPortalUser = investorPortalSession.getUser();
    InvestorPortalUser portalUser = ipUserRepository.findById(currentPortalUser.getId()).orElse(null);
    if (portalUser == null) {
      throw new UserNotFoundException();
    }
    return aiUserMapper.investorPortalUserToAIUserProfileViewDto(portalUser);
  }

  public List<InvestorNameDto> getCurrentPortalUserInvestors() {
    return ipUserRepository
        .findById(investorPortalSession.getUser().getId())
        .get()
        .getInvestors()
        .stream()
        .map(investorMapper::investorToInvestorNameDto)
        .collect(Collectors.toList());
  }

  @Override
  public InvestorNameDto getActivePortalUserInvestor() {
    return investorMapper.investorToInvestorNameDto(investorPortalSession.getActiveInvestor());
  }

  @Override
  public Map<String, Boolean> checkUniqueInvestor() {
    Map<String, Boolean> result = new HashMap<>();
    result.put("hasUniqueInvestor", investorPortalSession.getUser().getInvestors().size() == 1);
    result.put("hasActiveInvestor", investorPortalSession.getActiveInvestor() != null);
    return result;
  }

  @Override
  public void updateActiveInvestor(InvestorNameDto selectedInvestor)
      throws ActiveInvestorNotFoundException {
    if (ipUserRepository
        .findById(investorPortalSession.getUser().getId())
        .get()
        .getInvestors()
        .stream()
        .anyMatch(investor -> investor.getId().equals(selectedInvestor.getId()))) {
      investorPortalSession.setActiveInvestor(
          investorMapper.investorNameDtoToInvestor(selectedInvestor));
      investorPortalSession.setIsActiveVehicleInvestor(Arrays.asList(
              AfricinvestEntityEnumType.VEHICLE,
              AfricinvestEntityEnumType.VEHICLE_CONTACT,
              AfricinvestEntityEnumType.FUND_VEHICLE)
          .contains(selectedInvestor.getInvestorEntity().getType()));
    } else {
      throw new ActiveInvestorNotFoundException();
    }
  }

  @Override
  public AIUserProfileViewDto updatePortalUserProfile(AIUserProfileViewDto profile)
      throws UserNotFoundException {
    AIUserProfileViewDto aiUserProfileViewDto = null;
    InvestorPortalUser user =
        aiUserMapper.aiUserProfileViewDtoToInvestorPortalUser(
            profile, investorPortalSession.getUser());
    user.setEnabled(true);
    InvestorPortalUser userSaved = ipUserRepository.save(user);
    aiUserProfileViewDto = aiUserMapper.investorPortalUserToAIUserProfileViewDto(userSaved);
    return aiUserProfileViewDto;
  }

  @Override
  @Transactional
  public void resetPortalUserPassword(AIUserPasswordDto passwordDto)
      throws UserNotFoundException, PasswordNotMatchedException {
    InvestorPortalUser portalUser =
        ipUserRepository.findById(investorPortalSession.getUser().getId()).orElse(null);
    if (portalUser != null) {
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      if (encoder.matches(passwordDto.getCurrentPassword(), portalUser.getPassword())) {
        portalUser.setPassword(encoder.encode(passwordDto.getNewPassword()));
        ipUserRepository.save(portalUser);
      } else {
        throw new PasswordNotMatchedException();
      }
    } else {
      throw new UserNotFoundException();
    }
  }

  @Override
  public void deleteIPUser(Long id) {
    resetPasswordRequestRepository.deleteByIpUser_Id(id);
    portalComparatorConfigurationRepository.updateOnInvestorPortalUserDelete(id);
    accessTokenRepository.deleteByInvPortalUserId(id);
    ipUserRepository.deleteById(id);
  }

  @Override
  public void lockIPUser(InvestorPortailLockedDto profile) throws UserNotFoundException {
    InvestorPortalUser investorPortalUser = ipUserRepository.findById(profile.getId()).orElse(null);
    if (investorPortalUser == null) {
      throw new UserNotFoundException();
    }
    investorPortalUser.setEnabled(profile.isEnabled());
    if (investorPortalUser.isEnabled()) {
      investorPortalUser.setAccountStatus(UserAccountStatusEnum.ACCOUNT_ACTIVATED);
    } else {
      investorPortalUser.setAccountStatus(UserAccountStatusEnum.ACCOUNT_LOCKED);
    }
    ipUserRepository.save(investorPortalUser);
  }

  @Override
  public void sendNewCredentials(InvestorPortalUserDto profile) {
    InvestorPortalUser investorPortalUser = ipUserRepository.findById(profile.getId()).orElse(null);
    if (investorPortalUser.getEmail() != null) {
      String password = userSecurityService.generateDefaultPasswordForUserAccount();
      emailService.sendNow(
          "New Credentials",
          () ->
              sendInvestorPortalDefaultPassword(
                  investorPortalUser, password, sessionBean.getInvestorPortalRootApplicationUrl()));
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      String encodedPwd = encoder.encode(password);
      investorPortalUser.setPassword(encodedPwd);
      investorPortalUser.setMustChangedPassword(true);
      investorPortalUser.setPasswordStatus(PasswordStatusEnum.DEFAULT_PASSWORD_GENERATED);
    }
  }

  @Override
  @Transactional
  public ResultListWrapper<InvestorPortalUserDto> getIPUserPage(
      PageRequest pageRequest, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<InvestorPortalUser> specification =
        Specification.where(
            new EntitySpecification<InvestorPortalUser>(
                new IPUserSpecification(), specificationConfig));
    List<InvestorPortalUser> ipUsers =
        ipUserRepository.findAll(specification, pageRequest).getContent();
    List<InvestorPortalUserDto> ipUsersDto =
        ipUsers.stream()
            .map(ipuser -> aiUserMapper.investorPortalUserToInvestorPortalUserDto(ipuser))
            .collect(Collectors.toList());
    Long count = ipUserRepository.count(specification);
    return new ResultListWrapper<>(count, ipUsersDto);
  }
}
