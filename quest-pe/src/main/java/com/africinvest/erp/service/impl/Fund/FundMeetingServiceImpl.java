package com.africinvest.erp.service.impl.Fund;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.FundMeetingMapper;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundMeeting;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundMeetingDto;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.fund.FundMeetingRepository;
import com.africinvest.erp.repository.fund.FundRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Fund.IFundMeetingService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.mailing.IMailSender;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundMeetingServiceImpl implements IFundMeetingService {


  private final FundMeetingRepository fundMeetingRepository;

  private final FundMeetingMapper fundMeetingMapper;

  private final ContactRepository contactRepository;

  private final AIUserRepository userRepository;

  private final IMailSender mailSender;

  private final SessionBean sessionBean;

  private final FundRepository fundRepository;

  private final DocumentMapper documentMapper;
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;

  @Override
  public FundMeetingDto saveFundMeeting(FundMeetingDto fundMeetingDto) {
    FundMeeting fundMeeting = fundMeetingMapper.fundMeetingDtoToFundMeeting(fundMeetingDto);
    //so the fund can detect the changement (audit related)
    Fund fund = fundRepository.findById(fundMeeting.getFund().getId()).get();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    if (fundMeetingDto.getId() != null) {
      FundMeeting fundMeetingDom = fundMeetingRepository.findById(fundMeetingDto.getId())
          .orElse(null);
      fundMeeting.setCreationDate(fundMeetingDom.getCreationDate());
    } else {
      fundMeeting.setCreationDate(new Date());
    }
    fundMeeting = fundMeetingRepository.save(fundMeeting);
    fundMeeting.getDocuments().clear();
    if (fundMeeting.getDocuments() != null) {
      List<Document> documents = new ArrayList<Document>();
      Document document;
      for (DocumentDto documentDto : fundMeetingDto.getDocuments()) {
        document = documentMapper.documentDtoToDocument(documentDto);
        documents.add(document);
      }
      fundMeeting.getDocuments().addAll(documents);

    }
    fundMeeting = fundMeetingRepository.save(fundMeeting);
//    if (fundMeeting.isSendInvitation()) {
//      sendMailToUsersContact(fundMeeting, sessionBean.getUser());
//    }
    return fundMeetingMapper.fundMeetingToFundMeetingDto(fundMeeting);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundMeetingDto> getFundMeetingPage(int pageNumber, int itemPerPage) {
    int pageSize = itemPerPage;
    List<FundMeeting> fundMeetings = fundMeetingRepository
        .findAll(PageRequest.of(pageNumber - 1, pageSize));/* .getContent(); */
    List<FundMeetingDto> fundMeetingDto = new ArrayList<FundMeetingDto>();
    for (FundMeeting fundMeeting : fundMeetings) {
      fundMeetingDto.add(fundMeetingMapper.fundMeetingToFundMeetingDto(fundMeeting));
    }
    Long count = fundMeetingRepository.count();
    return new ResultListWrapper<FundMeetingDto>(count, fundMeetingDto);
  }

  @Override
  @Transactional
  public ResultListWrapper<FundMeetingDto> getFundMeetingByFundIdPage(int page, int itemPerPage,
      Long id, Integer revisionId) {
    List<FundMeeting> fundMeetingList = getFundMeetingsFromRepository(page, itemPerPage, id,
        revisionId);
    List<FundMeetingDto> fundMeetingDtos = new ArrayList<FundMeetingDto>();
    for (FundMeeting fundMeeting : fundMeetingList) {
      fundMeetingDtos.add(fundMeetingMapper.fundMeetingToFundMeetingDto(fundMeeting));
    }
    Long count = countFundMeetings(id, revisionId);
    return new ResultListWrapper<FundMeetingDto>(count, fundMeetingDtos);
  }

  List<FundMeeting> getFundMeetingsFromRepository(int page, int itemPerPage,
      Long id, Integer revisionId) {
    if (revisionId == null) {
      return fundMeetingRepository
          .findByFundIdOrderByMeetingDateDesc(id, PageRequest.of(page - 1, itemPerPage))
          .getContent();
    } else {
      return fundRepository.findFundMeetingsAtSpecificRevision(id, revisionId,
          PageRequest.of(page - 1, itemPerPage));
    }
  }

  Long countFundMeetings(Long id, Integer revisionId) {
    if (revisionId == null) {
      return fundMeetingRepository
          .count();
    } else {
      return fundRepository.countFundMeetingsAtSpecificRevision(id, revisionId);
    }
  }

  @Override
  public void deleteFundMeeting(Long id) {

    FundMeeting fundMeeting = fundMeetingRepository.findById(id).orElse(null);
    //Audit Related
    Fund fund = fundMeeting.getFund();
    fund.setAuditField(!fund.isAuditField());
    fundRepository.save(fund);
    fundMeetingRepository.delete(fundMeeting);

  }

  @Override
  public FundMeetingDto getFundMeetingRevisionById(Long entityId, Integer revisionNumber) {
    FundMeeting fundMeeting = null;
    if (revisionNumber == null) {
      fundMeeting = fundMeetingRepository.findById(entityId).orElse(null);
    } else {
      fundMeeting = fundMeetingRepository.findRevision(entityId, revisionNumber).get().getEntity();
    }
    return fundMeetingMapper.fundMeetingToFundMeetingDto(fundMeeting);
  }
}
