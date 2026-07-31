package com.africinvest.erp.service.impl.Deal;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.parameter.SubsidiaryParmeter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.company.CompanyDto;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.workflow.DynamicMoreInformationRequestRepository;
import com.africinvest.erp.repository.workflow.DynamicValidationRequestRepository;
import com.africinvest.erp.repository.workflow.TeamMemberInstanceRepository;
import com.africinvest.erp.service.Deal.IDealLifeCycleMailSenderService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DealLifeCycleMailSenderServiceImpl implements IDealLifeCycleMailSenderService {

  private final IMailSender iMailSender;
  private final DealRepository dealRepository;
  private final DynamicValidationRequestRepository dynamicValidationRequestRepository;
  private final TeamMemberInstanceRepository teamMemberInstanceRepository;
  private final DynamicMoreInformationRequestRepository dynamicMoreInformationRequestRepository;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Value("${application.rootApplicationUrl}")
  private String rootApplicationUrl;

  private final SessionBean sessionBean;

  @Transactional
  public void sendEmailSubmitMoreInformationRequest(Long miReqId) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.MORE_INFO_REQUEST);
    DynamicMoreInformationRequest request = dynamicMoreInformationRequestRepository.findById(
        miReqId).orElse(null);

    String requestedStatus = request.getDynamicValidationRequest().getRequestedStatus().getLabel();
    String applicantEmail = request.getDynamicValidationRequest().getCreatedBy().getEmail();
    String dealName = request.getDynamicValidationRequest().getDynamicStatusModificationRequest()
        .getDeal()
        .getDealName();

    String subject =
        dealName + "-Information request-request to advance the deal status to" + requestedStatus;
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, request);
    Mail mail = new Mail();
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailFrom(request.getCreatedBy().getEmail());
    mail.setMailSubject(subject);
    mail.setMailTo(applicantEmail);
    iMailSender.sendMailFromClass(mail, this.getClass().getSimpleName());

    System.out.println("End More Information Request");
  }

  @Transactional
  public void sendEmailAnswerToInformationRequest(Long miReqId) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.MORE_INFO_ANSWER);
    DynamicMoreInformationRequest request = dynamicMoreInformationRequestRepository.findById(
        miReqId).orElse(null);
    String dealName = request.getDynamicValidationRequest().getDynamicStatusModificationRequest()
        .getDeal()
        .getDealName();

    String subject =
        dealName + "-Information request answer- request to advance the deal" + "status  to "
            + request.getDynamicValidationRequest().getRequestedStatus().getLabel();
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, request);
    Mail mail = new Mail();
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailFrom(request.getConcerned().getEmail());
    mail.setMailSubject(subject);
    mail.setMailTo(request.getCreatedBy().getEmail());

    iMailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
  }

  @Transactional
  public void sendEmailStatusModificationRequest(DynamicStatusModificationRequest request,
      AIUser validator) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.STATUS_MODIFICATION_REQUEST);
    System.out.println("Begin sending status modif Mail...");
    Deal deal = request.getDeal();
    String validatorEmail = validator.getEmail();
    String currentStatus = deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus()
        .getLabel();
    String validatorFullName = validator.constructFullName();
    String subject = deal.getName() + "-request to advance the deal status to status " + request.getRequestedStatus().getLabel();
    List<SubsidiaryParmeter> parameters = validator.getUserSubSidiary();
    Map<String, String> extraParams = new HashMap<String, String>();
    extraParams.put("validator", validatorFullName);
    extraParams.put("applicationBaseUrl", sessionBean.getBaseUrl());
    if (parameters != null && !parameters.isEmpty()) {
      for (SubsidiaryParmeter parameter : parameters) {
        String clientName = parameter.getValue() == null ? null : parameter.getValue().toString();
        if (clientName != null) {
          extraParams.put("clientName", "?client=" + clientName);
        }
        String clientBaseUrl = parameter.getSubsidiaryLink() == null ? null : parameter.getSubsidiaryLink().toString();
        if (clientBaseUrl != null) {
            extraParams.put("applicationBaseUrl", clientBaseUrl);
        }
        this.sendStatusModificationMail(validator, template, extraParams, subject, validatorEmail, request);
      }
    } else {
      this.sendStatusModificationMail(validator, template, extraParams, subject, validatorEmail, request);
    }
  }

  private void sendStatusModificationMail(AIUser user, MailTemplate template, Map<String, String> extraParams,String subject,String validatorEmail,DynamicStatusModificationRequest request) {
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, request, extraParams);
    Mail mail = new Mail();
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailSubject(subject);
    mail.setMailFrom(request.getApplicant().getEmail());
    mail.setMailTo(validatorEmail);
    iMailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
    System.out.println("End sending status modif Mail...");
  }
  @Transactional
  public void sendEmailValidateRequest(Long valReqId) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.REQUEST_VALIDATION);
    DynamicValidationRequest valReq = dynamicValidationRequestRepository.findById(valReqId)
        .orElse(null);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, valReq);
    String subject =
        valReq.getDynamicStatusModificationRequest().getDeal().getName() + "-request to advance the deal status to"
            + valReq.getDynamicStatusModificationRequest().getRequestedStatus()
            .getLabel() + " -Approved";
    Mail mail = new Mail();
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailFrom(valReq.getValidator().getEmail());
    mail.setMailSubject(subject);
    mail.setMailTo(valReq.getCreatedBy().getEmail());

    iMailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void sendEmailRejectRequest(DynamicValidationRequest valReq) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.REQUEST_REJECTION);
    DynamicStatusModificationRequest dynamicStatusModificationRequest = valReq
        .getDynamicStatusModificationRequest();
    Deal deal = dynamicStatusModificationRequest.getDeal();
    String requestedStatus = dynamicStatusModificationRequest.getRequestedStatus().getLabel();
    String applicantEmail = valReq.getCreatedBy().getEmail();
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("dealName", "");
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, valReq, extraParams);
    String subject = "" + "-request to advance the deal status to" + requestedStatus + " -Rejected";
    DynamicDealTeam dynamicDealTeam = deal.getDynamicDealTeam();
    List<TeamMember> validatorsRole = dynamicStatusModificationRequest.getTransitionItem()
        .getValidators();
    List<TeamMemberInstance> relatedTeamMemberInstanceList = teamMemberInstanceRepository
        .findAllByDynamicDealTeam_IdAndTeamMemberIsInAndActiveTrue(dynamicDealTeam.getId(),
            validatorsRole);
    List<AIUser> dealTeam = new ArrayList<>();
    for (TeamMemberInstance teamMemberInstance : relatedTeamMemberInstanceList) {
      dealTeam.add(teamMemberInstance.getConcreteUser());
    }
    int dealTeamSize = dealTeam.size();
    String[] MailCC = new String[dealTeamSize];

    System.out.println("+----------- CC ---------------+");
    for (int i = 0; i < dealTeam.size(); i++) {
      MailCC[i] = dealTeam.get(i).getEmail();
      System.out.println(MailCC[i]);
    }
    System.out.println("+------------------------------+");
    System.out.println("+-------- Applicant -----------+");
    System.out.println(applicantEmail);
    System.out.println("+------------------------------+");
    Mail mail = new Mail();
    mail.setMailCc(MailCC);
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailFrom(valReq.getValidator().getEmail());
    mail.setMailSubject(subject);
    mail.setMailTo(applicantEmail);

    iMailSender.sendMailFromClass(mail, this.getClass().getSimpleName());
    System.out.println("End sending rejection Mail...");
  }

  private List<TeamMember> extractTeamMemberFromDefinition(TeamDefinition teamDefinition) {
    List<TeamMember> teamMemberList = new ArrayList<>();
    for (TeamGroup teamGroup : teamDefinition.getTeamGroupList()) {
      teamMemberList.addAll(teamGroup.getTeamMemberList());
    }
    return teamMemberList;
  }

  @Transactional
  public void sendEmailStatusChanged(Long dealId, String targetStatus) {
    System.out.println("Begin sending Status Changed Mail...");
    Deal deal = dealRepository.findById(dealId).orElse(null);
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.DEAL_STATUS_CHANGED);
    String dealName = deal.getDealName();
    String subject = dealName + "-request to advance the deal status to" + targetStatus
        + " -Approved by all validators";
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("dealStatus", targetStatus);
    DynamicDealTeam dynamicDealTeam = deal.getDynamicDealTeam();
    List<TeamMember> validatorsRole = extractTeamMemberFromDefinition(
        deal.getDynamicDealTeam().getTeamDefinition());
    List<TeamMemberInstance> relatedTeamMemberInstanceList = teamMemberInstanceRepository
        .findAllByDynamicDealTeam_IdAndTeamMemberIsInAndActiveTrue(dynamicDealTeam.getId(),
            validatorsRole);
    List<AIUser> dealTeam = new ArrayList<>();
    for (TeamMemberInstance teamMemberInstance : relatedTeamMemberInstanceList) {
      dealTeam.add(teamMemberInstance.getConcreteUser());
    }
    int dealTeamSize = dealTeam.size();
    String[] MailTo = new String[dealTeamSize];

    for (int i = 0; i < dealTeam.size(); i++) {
      MailTo[i] = dealTeam.get(i).getEmail();
    }
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, deal, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject(subject);
    mail.setMailContent(mailBodyWithMergeTags);
    iMailSender.sendMailFromClassToMany(MailTo, mail, this.getClass().getSimpleName());
    System.out.println("End sending Status Changed Mail...");
  }

  /********************************************************************/

  @Transactional
  public void sendEmailCreationDeal(CompanyDto company, String fundName, List<String> emails) {
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.DEAL_CREATION);
    String subject = "New deal";
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("fundName", fundName);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, company, extraParams);
    Mail mail = new Mail();
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setMailSubject(subject);
    iMailSender.sendMailFromClassToMany(emails.toArray(new String[emails.size()]), mail, this.getClass().getSimpleName());
    System.out.println("End sending status modif Mail...");

  }
}
