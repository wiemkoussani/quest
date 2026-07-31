package com.africinvest.erp.service.impl.UserManagement;

import com.africinvest.erp.beans.CompanyPortalSession;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.dto.userManagement.AIUserProfileViewDto;
import com.africinvest.erp.dto.userManagement.CompanyPortalUserDto;
import com.africinvest.erp.enumerations.MailReceiverType;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.exception.UserNotFoundException;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.repository.userManagement.CompanyPortalUserRepository;
import com.africinvest.erp.service.Commons.IEmailService;
import com.africinvest.erp.service.UserManagement.ICompanyPortalManagementService;
import com.africinvest.erp.service.UserManagement.IUserSecurityService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.erp.service.quartzMail.IMailObjectAssociatorService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyPortalManagementServiceImpl implements ICompanyPortalManagementService {

  private final CompanyPortalUserRepository companyPortalUserRepository;
  private final CompanyPortalSession companyPortalSession;
  private final IUserSecurityService userSecurityService;
  private final IEmailService emailService;
  private final IMailSender mailSender;
  private final AIUserMapper aiUserMapper;
  private final MailReceiverRepository mailReceiverRepository;
  private final IMailObjectAssociatorService mailObjectAssociator;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Value("${application.companyPortalRootApplicationUrl}")
  private String companyPortalRootApplicationUrl;

  private final CompanyPortalSession sessionBean;

  @Override
  public List<CompanyPortalUserDto> getCompanyUsers() {
    List<CompanyPortalUser> companyPortalUsers =
        companyPortalUserRepository.findCompanyPortalUsers();
    List<CompanyPortalUserDto> dto = new ArrayList<>();
    for (CompanyPortalUser companyUser : companyPortalUsers) {
      dto.add(aiUserMapper.companyPortalUserToCompanyPortalUserDto(companyUser));
    }
    return dto;
  }

  @Override
  public CompanyPortalUserDto getCompanyUserById(Long id) {
    return aiUserMapper.companyPortalUserToCompanyPortalUserDto(
        companyPortalUserRepository.findById(id).orElse(null));
  }

  @Override
  public boolean validatePortalUsername(String username) {
    int count = companyPortalUserRepository.countByLogin(username);
    return count > 0;
  }

  @Override
  public CompanyPortalUserDto addCompanyPortalUser(CompanyPortalUserDto profile) {
    MailReceiver mailReceiver;
    CompanyPortalUser companyUser;

    CompanyPortalUser user = aiUserMapper.companyPortalUserDtoToCompanyPortalUser(profile);
    if (profile.getEmail() != null) {
      user.setEmail(profile.getEmail());
      String password = userSecurityService.generateDefaultPasswordForUserAccount();
      emailService.sendNow(
          "Add User",
          () -> sendCompanyPortalDefaultPassword(user, password, sessionBean.getCompanyPortalRootApplicationUrl()));
      BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
      String encodedPwd = encoder.encode(password);
      user.setPassword(encodedPwd);
      user.setCreationDate(new Date());
      user.setMustChangedPassword(true);
    }
    companyUser = companyPortalUserRepository.save(user);
    if (profile.getId() == null) {
      mailReceiver = new MailReceiver(companyUser);
      mailReceiverRepository.save(mailReceiver);
    }
    CompanyPortalUserDto aiUserDto =
        aiUserMapper.companyPortalUserToCompanyPortalUserDto(companyUser);

    return aiUserDto;
  }

  @Override
  public AIUserProfileViewDto getCompanyPortalUser() throws UserNotFoundException {
    CompanyPortalUser user = companyPortalUserRepository.findById(companyPortalSession.getUser().getId()).orElse(null);
    if (user == null) {
      throw new UserNotFoundException();
    }
    return aiUserMapper.companyPortalUserToAIUserProfileViewDto(user);
  }

  private void sendCompanyPortalDefaultPassword(
      CompanyPortalUser user, String password, String baseUrl) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.COMPANY_PORTAL_DEFAULT_PWD);
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("password", password);
    extraParams.put("applicationBaseUrl", baseUrl);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, user, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Default Password");
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailCc(new String[]{});
    mail.setMailTo(user.getEmail());
    MailTask mailTask = mailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
    mailObjectAssociator.associateMailObjectToMailReceiver(
        mailTask, user.getId(), MailReceiverType.COMPANY_PORTAL.getValue());
  }

  @Override
  public void deleteCPUser(Long id) {
    companyPortalUserRepository.deleteById(id);
  }
}
