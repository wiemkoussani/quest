package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.converters.mappers.ContactInfoMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.crm.ContactEmail;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.dto.crm.ContactEmailDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import com.africinvest.erp.enumerations.MailReceiverType;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.crm.ContactEmailRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.service.Crm.IContactInfoService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.erp.service.quartzMail.IMailObjectAssociatorService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.File;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContactInfoServiceImpl implements IContactInfoService {

  private final ContactRepository contactRepository;

  private final DocumentRepository documentRepository;

  private final ContactEmailRepository contactEmailRepository;

  private final IMailSender mailSender;

  private final ContactInfoMapper contactInfoMapper;

  private final DocumentMapper documentMapper;

  private final IMailObjectAssociatorService mailObjectAssociator;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Value("${smtp.realmailsender}")
  private String REAL_MAIL_SENDER;

  @Override
  @Transactional
  public ContactEmailDto sendEmail(ContactEmailDto contactEmailDto) {
    ContactEmail contactEmail = contactInfoMapper.contactEmailDtoToContactEmail(contactEmailDto);
    if (contactEmailDto.getAttachment() != null) {
      List<Document> documents = new ArrayList<>();
      contactEmailDto.getAttachment().stream()
          .forEach(doc -> documents.add(documentMapper.documentDtoToDocument(doc)));
      contactEmail.getAttachment().addAll(documents);
    }

    contactEmail.setCreationDate(new Date());
    contactEmail = contactEmailRepository.save(contactEmail);
    sendMailContact(contactEmail);
    return contactInfoMapper.contactEmailToContactEmailDto(contactEmail);
  }

  public void sendMailContact(ContactEmail contactEmail, AIUser... organizer) {
    String calledClass = this.getClass().getSimpleName();
    if (contactEmail.getMails() != null && contactEmail.getMails().size() > 0) {
      String subject = contactEmail.getSubject();
      MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
              MailTemplateRelatedEventEnum.CONTACT_EMAIL);
      String mailBody = template.getHtmlData();
      String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, contactEmail);
      Mail mail = new Mail();
      mail.setContentType("application/octet-stream; charset=\"utf-8\"; method=REQUEST");
      mail.setMailSubject(subject);
      mail.setMailContent(mailBodyWithMergeTags);
      ICalItems item = new ICalItems();
      if (contactEmail.getSender() != null) {
        item.setOrganizer(contactEmail.getSender().getEmail());
        mail.setMailFrom(contactEmail.getSender().getEmail());
      } else if (organizer.length > 0) {
        item.setOrganizer(Arrays.stream(organizer).findFirst().get().getEmail());
        mail.setMailFrom(Arrays.stream(organizer).findFirst().get().getEmail());
      } else {
        item.setOrganizer(REAL_MAIL_SENDER);
        mail.setMailFrom(REAL_MAIL_SENDER);
      }
      item.setSubject(subject);
      item.setDescription(mailBodyWithMergeTags);
      File file = null;
      for (Document document : contactEmail.getAttachment()) {
        file = new File(documentRepository.findById(document.getId()).orElse(null).getPath());
        mail.getAttachements().add(file);
      }
      // mail.setAttachementFile(file);

      List<MailTask> mailTask =
          mailSender.sendContactMailFromClassToMany(
              contactEmail.getMails().toArray(new String[contactEmail.getMails().size()]),
              mail,
              calledClass);
      mailObjectAssociator.associateMailObjectToMailReceiverList(
          mailTask, contactEmail.getContact().getId(), MailReceiverType.CONTACT.getValue());
    }
  }

  @Override
  public Boolean mailAlreadyExists(String email) {
    int count = contactRepository.countMail(email);
    if (count > 0) {
      return true;
    } else {
      return false;
    }
  }

  @Override
  public Boolean mailsAlreadyExists(List<ContactInfoDto> infos) {
    List<String> emails = infos.stream().map(ContactInfoDto::getValue).toList();
    int count = contactRepository.countMails(emails);
    if (count > 0) {
      return true;
    } else {
      return false;
    }
  }
}
