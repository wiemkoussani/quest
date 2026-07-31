package com.africinvest.erp.service.impl.Company;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.deal.MeetingModelDTO;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.MeetingCategoryMapper;
import com.africinvest.erp.converters.mappers.MeetingMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.Meeting;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.grantManagement.Project;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.parameter.MeetingCategory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.parameter.MeetingCategoryDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.company.MeetingRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.parameter.MeetingCategoryRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Company.ICompanyMeetingService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.audit.AuditUtils;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompanyMeetingServiceImpl implements ICompanyMeetingService {

  private final MeetingCategoryRepository meetingCategoryRepository;
  private final MeetingRepository meetingRepository;
  private final DealRepository dealRepository;
  private final CompanyRepository companyRepository;
  private final IMailSender mailSender;
  private final ContactRepository contactRepository;
  private final AIUserRepository userRepository;
  private final ICompanyService companyService;
  private final AuditUtils auditUtils;
  private final CompanyMapper companyMapper;
  private final MeetingMapper meetingMapper;
  private final MeetingCategoryMapper meetingCategoryMapper;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;
  private final IDocumentService documentService;
  private final DocumentMapper documentMapper;

  @Override
  @Transactional
  public List<MeetingDto> getCompanyMeetings(Long id)
      throws DealNotFoundException, CompanyNotFoundException {
    Deal deal = dealRepository.findById(id).orElse(null);
    if (deal != null) {
      Company company = companyRepository.findById(deal.getCompany().getId()).orElse(null);
      if (company != null) {
        List<Meeting> meetings = meetingRepository.findMeetingsByCompany(company);
        List<MeetingDto> meetingsDto = new ArrayList<>();
        for (Meeting meeting : meetings) {
          meetingsDto.add(companyMapper.meetingToMeetingDto(meeting));
        }
        return meetingsDto;
      } else {
        throw new CompanyNotFoundException();
      }
    } else {
      throw new DealNotFoundException();
    }
  }
  @Transactional()
  public List<Meeting> getRawMeetings(Long dealId)
          throws DealNotFoundException, CompanyNotFoundException {

    Deal deal = dealRepository.findById(dealId)
            .orElseThrow(DealNotFoundException::new);

    Company company = companyRepository.findById(deal.getCompany().getId())
            .orElseThrow(CompanyNotFoundException::new);

    return meetingRepository.findMeetingsByCompany(company);
  }
  @Override
  @Transactional
  public List<MeetingModelDTO> getCompanyMeetingsModel(Long dealId) {
    try {
      List<Meeting> meetings = getRawMeetings(dealId);
      return companyMapper. meetingsToMeetingModelDtoList(meetings);
    } catch (DealNotFoundException | CompanyNotFoundException e) {
      throw new IllegalArgumentException("Meetings not found for deal id: " + dealId, e);
    }
  }

  @Override
  @Transactional
  public MeetingDto saveMeetingByEntity(Long entityId, MeetingDto meetingDto, AIUser user,
      boolean... throughDeal) throws DealNotFoundException, CompanyNotFoundException {
    Company company = extractCompany((throughDeal.length > 0), entityId);
    if (company != null) {
      auditUtils.activateDealAudit(company);
      MeetingCategory category = meetingCategoryRepository.findById(
          meetingDto.getCategory().getId()).orElse(null);
      Meeting meeting = companyMapper.meetingDtoToMeeting(meetingDto);
      List<Document> documents = meeting.getAttachments();
      documentService.removeStagingTagFromDocuments(documents);
      meeting.setCompany(company);
      meeting.setMeetingCategory(category);
      MeetingDto dto = companyMapper.meetingToMeetingDto(meetingRepository.save(meeting));
      if (dto.isSendInvitation()) {
        if (user != null) {
          sendMailToUsersContact(meetingDto, user);
        }
      }
      return dto;
    } else {
      throw new CompanyNotFoundException();
    }
  }

  @Override
  @Transactional
  public List<MeetingDto> getMeetingsByEntityAndCategory(Long entityId, Long categoryId,
      Integer revisionId, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException {
    List<Meeting> meetings;
    Company company = companyService.findCompanyByEntityIdAndRevisionId((throughDeal.length > 0), entityId,
        revisionId);
    if (company != null) {
      meetings = findCompanyMeetingsByCategoryAtSpecificRevision(company, categoryId, revisionId);
    } else {
      throw new CompanyNotFoundException();
    }
    return meetings.stream().map(companyMapper::meetingToMeetingDto)
        .collect(Collectors.toList());
  }

  List<Meeting> findCompanyMeetingsByCategoryAtSpecificRevision(Company company, Long categoryId,
      Integer revisionId) {
    if (revisionId == null) {
      MeetingCategory category = meetingCategoryRepository.findById(categoryId).orElse(null);
      return meetingRepository.findMeetingsByCompanyAndCategory(company, category);
    } else {
      return companyRepository.findCompanyMeetingsByCategoryAtSpecificRevision(company.getId(),
          categoryId, revisionId);
    }
  }

  @Override
  public void deleteMeetings(Long id) {
    Meeting meeting = meetingRepository.findById(id).orElse(null);
    auditUtils.activateDealAudit(meeting.getCompany());
    meetingRepository.deleteById(id);
  }

  @Override
  public MeetingDto getMeetingById(Long id, Integer revisionNumber) {
    Meeting meeting = meetingRepository.findRevision(id, revisionNumber).get().getEntity();
    return companyMapper.meetingToMeetingDto(meeting);
  }

  private Company extractCompany(boolean fromDeal, Long entityId) throws DealNotFoundException {
    if (fromDeal) {
      Deal deal = dealRepository.findById(entityId).orElse(null);
      if (deal != null) {
        return deal.getCompany();
      } else {
        throw new DealNotFoundException();
      }
    } else {
      return companyRepository.findById(entityId).orElse(null);
    }
  }

  public void sendMailToUsersContact(MeetingDto meeting, AIUser organizer) {
    String subject = meeting.getType().getValue();
    List<AfricinvestEntityDto> contacts = meeting.getParticipants();
    List<String> contactsEmails = new ArrayList<String>();
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.COMPANY_MEETING);
    for (AfricinvestEntityDto contact : contacts) {
      if (contact.getType() != null && contact.getType()
          .equals(AfricinvestEntityEnumType.CONTACT)) {
        Contact contactDom = contactRepository.findById(contact.getId()).orElse(null);
        for (ContactInfo contactInfo : contactDom.getInfo()) {
          if (contactInfo.getInfoType().equals(ContactInfoEnum.EMAIL) && contactInfo.isMain()) {
            contactsEmails.add(contactInfo.getValue());
            break;
          }
        }

      }
      if (contact.getType() != null && contact.getType().equals(AfricinvestEntityEnumType.USER)) {
        AIUser user = userRepository.findById(contact.getId()).orElse(null);
        if (user.getEmail() != null) {
          contactsEmails.add(user.getEmail());
        }
      }
    }
    if (contactsEmails.size() > 0) {
      String mailBody = template.getHtmlData();
      String mailBodyWithMergeTags = this.mergeTagsService.addMergeTags(mailBody, meeting);
      Mail mail = new Mail();
      mail.setContentType("text/calendar;application/ics; charset=\"utf-8\"; method=REQUEST");
      mail.setMailSubject(subject);
      mail.setMailContent(mailBodyWithMergeTags);
      ICalItems item = new ICalItems();
      if (meeting.getMeetingDate() != null) {
        item.setStartDate(new Date(meeting.getMeetingDate()));
      }
      item.setOrganizer(organizer.getEmail());
      item.setSubject(subject);
      item.setDescription(mailBodyWithMergeTags);
      item.setAttendees(contactsEmails);
      File file = mailSender.constructICalFile(item);
      mail.setAttachementFile(file);
      mailSender.sendMailFromClassToMany(contactsEmails.toArray(new String[contactsEmails.size()]), mail, this.getClass().getSimpleName());
    }
  }

  @Override
  public List<MeetingCategoryDto> getCompanyActiveMeetingCategories() {
    List<MeetingCategoryDto> categoriesDto = new ArrayList<>();
    List<MeetingCategory> categories = meetingCategoryRepository.findByActiveTrueOrderBySortRankAsc();
    for (MeetingCategory category : categories) {
      categoriesDto.add(meetingCategoryMapper.meetingCategoryToMeetingCategoryDto(category));
    }
    return categoriesDto;
  }

  @Override
  public ResultListWrapper<MeetingDto> getMeetingsByPage(PageRequest pageRequest, SpecificationConfig specificationConfig) {
    Specification<Project> specification = Specification
        .where(new EntitySpecification<>(specificationConfig));
    List<Meeting> meetings = meetingRepository.findAll(specification, pageRequest).getContent();
    List<MeetingDto> meetingDtoList = meetingMapper.meetingListToMeetingDtoList(meetings);
    Long count = meetingRepository.count();
    return new ResultListWrapper<>(count, meetingDtoList);
  }
}
