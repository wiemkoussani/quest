package com.africinvest.erp.service.impl.Commons;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ChatMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.task.ChatEntity;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ChatEntityDto;
import com.africinvest.erp.dto.commons.ChatEntityGridDto;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.specification.ChatEntitySpecification;
import com.africinvest.erp.repository.task.ChatRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Commons.ITagService;
import com.africinvest.erp.service.chat.IChatService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.File;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements IChatService {


  private final SessionBean sessionBean;

  private final ChatRepository chatRepository;


  private final FundRaisingRepository fundRaisingRepository;


  private final DocumentRepository documentRepository;

  private final IMailSender mailSender;

  private final IPushNotificationService pushNotificationService;

  private final MessageNotificationRepository messageNotificationRepository;

  private final ChatMapper chatMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final DocumentMapper documentMapper;

  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final ITagService tagService;


  @Override
  @Transactional
  public ChatEntityGridDto sendMessage(ChatEntityDto chatEntityDto) {

    ChatEntity chatEntityDom = null;
    ChatEntity retrivedMessage = null;
    if (chatEntityDto.getId() != null && chatEntityDto.getId() != 0) {
      retrivedMessage = chatRepository.findById(chatEntityDto.getId()).orElse(null);
      chatEntityDom = chatMapper.chatEntityDtoToChatEntity(chatEntityDto);
      chatEntityDom.setCreationDate(retrivedMessage.getCreationDate());
    } else {
      chatEntityDom = chatMapper.chatEntityDtoToChatEntity(chatEntityDto);
      chatEntityDom.setCreationDate(new Date());

    }
    chatEntityDom.setSender(sessionBean.getUser());
    ChatEntity chatEntity = chatRepository.save(chatEntityDom);
    if (chatEntityDto.getAttachment() != null) {
      List<Document> documents = new ArrayList<>();
      chatEntityDto.getAttachment().forEach(doc -> documents.add(
          documentMapper.documentDtoToDocument(doc)));
      chatEntity.getAttachment().addAll(documents);
    }
    chatEntity.getRelatedTo().clear();
    if (chatEntityDto.getRelatedTo() != null) {
      Set<AfricinvestEntitySummary> relatedToList = new HashSet<>();
      List<Tag> tagList = new ArrayList<>();
      for (AfricinvestEntityDto africinvestEntityDto : chatEntityDto.getRelatedTo()) {
        if (africinvestEntityDto.getType() != null
            && africinvestEntityDto.getType().equals(AfricinvestEntityEnumType.FUNDRAISING)) {
          FundRaising fundRaising = fundRaisingRepository.findById(africinvestEntityDto.getId())
              .orElse(null);
          AfricinvestEntitySummary fundEntity = fundRaising.getFundName().getSummary();
          AfricinvestEntitySummary investorEntity = fundRaising.getInvestor().getSummary();
          relatedToList.add(fundEntity);
          relatedToList.add(investorEntity);
        }
        if (africinvestEntityDto.getId() == null || africinvestEntityDto.getId() == 0) {
          tagList.add(new Tag(africinvestEntityDto.getName()));
        } else {
          relatedToList.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(africinvestEntityDto));
        }
      }
      relatedToList.addAll(tagService.saveTags(tagList));
      chatEntity.setRelatedTo(relatedToList);
    }
    chatEntity = chatRepository.save(chatEntity);
    sendMail(chatEntity, sessionBean.getUser());
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : chatEntity.getReceivers()) {
      msgNotifications.add(new MessageNotification(receiver, chatEntity));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "New Message",
          "You have a new message");
    }
    messageNotificationRepository.saveAll(msgNotifications);
    return chatMapper.chatEntityToChatEntityGridDto(chatEntity);
  }

  public void sendMail(ChatEntity chatEntity, AIUser organizer) {
    if (chatEntity.getMails() != null && !chatEntity.getMails().isEmpty()) {
      MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
          MailTemplateRelatedEventEnum.MESSAGE);
      String calledClass = this.getClass().getSimpleName();
      String subject = chatEntity.getSubject();
      String mailBody = template.getHtmlData();
      String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, chatEntity);
      Mail mail = new Mail();
      mail.setContentType("application/octet-stream; charset=\"utf-8\"; method=REQUEST");
      mail.setMailSubject(subject);
      mail.setMailContent(mailBodyWithMergeTags);
      ICalItems item = new ICalItems();

      item.setOrganizer(organizer.getEmail());
      item.setSubject(subject);
      item.setDescription(mailBodyWithMergeTags);
      File file = null;
      for (Document document : chatEntity.getAttachment()) {
        file = new File(documentRepository.findById(document.getId()).orElse(null).getPath());
        mail.getAttachements().add(file);
      }
      mailSender.sendContactMailFromClassToMany(chatEntity.getMails().toArray(new String[chatEntity.getMails().size()]), mail, calledClass);


    }
  }

  @Override
  @Transactional
  public ResultListWrapper<ChatEntityGridDto> getOutboxMsgPage(PageRequest pageRequest,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("subject", "body", "creationDate", "receivers.firstName",
            "receivers.lastName"));
    Specification<ChatEntity> specification = Specification.where(
        new EntitySpecification<ChatEntity>(
            new ChatEntitySpecification(sessionBean.getUser()), specificationConfig));
    List<ChatEntity> msgs = chatRepository.findAll(specification, pageRequest).getContent();
    List<ChatEntityGridDto> msgsDto = new ArrayList<>();
    for (ChatEntity msg : msgs) {
      msgsDto.add(chatMapper.chatEntityToChatEntityGridDto(msg));
    }
    Long count = chatRepository.count(specification);
    return new ResultListWrapper<>(count, msgsDto);
  }

  @Override
  @Transactional
  public List<ChatEntityGridDto> getInboxMsg() {
    List<ChatEntity> msgs = chatRepository.findByReceiversOrderByCreationDateDesc(
        sessionBean.getUser());
    List<ChatEntityGridDto> dtos = new ArrayList<>();
    for (ChatEntity msg : msgs) {
      dtos.add(chatMapper.chatEntityToChatEntityGridDto(msg));
    }
    return dtos;
  }

}
