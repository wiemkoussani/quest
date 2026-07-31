package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.converters.mappers.MailTaskMapper;
import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.domain.quartzMail.MailReceiver;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.quartzMail.MailHistoryDto;
import com.africinvest.erp.dto.quartzMail.MailObjectDto;
import com.africinvest.erp.repository.quartzMail.MailReceiverRepository;
import com.africinvest.erp.repository.quartzMail.MailTaskRepository;
import com.africinvest.erp.service.quartzMail.IMailReporterViewService;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class MailReporterViewServiceImpl implements IMailReporterViewService {

  public static final int MAIL_CONTENT_TRUNCATION_LENGTH = 103;
  private final MailTaskMapper mailTaskMapper;
  private final MailTaskRepository mailTaskRepository;
  private final MailReceiverRepository mailReceiverRepository;

  private List<MailHistoryDto> getMailHistoriesFromMailObjects(
      List<MailObject> mailObjects, PageRequest pageRequest) {
    QuartzEmailResendJob quartzEmailResendJob = new QuartzEmailResendJob();
    String quartzClass = quartzEmailResendJob.getCurrentClassName();
    return findMailHistories(mailObjects, quartzClass, pageRequest);
  }

  @Override
  public ResponseEntity<ResultListWrapper<MailHistoryDto>> getMailHistories(
      Long userId, PageRequest pageRequest, String userType) {

    MailReceiver mailReceiver =
        mailReceiverRepository.findMailReceiverByTypeAndId(userType, userId);
    List<MailObject> mailObjects = mailReceiver.getMailObjects();

    List<MailHistoryDto> result = this.getMailHistoriesFromMailObjects(mailObjects, pageRequest);

    return new ResponseEntity<>(
        new ResultListWrapper<>((long) result.size(), result), HttpStatus.OK);
  }

  private MailHistoryDto removeTrackingTag(MailHistoryDto mailTaskDto) {
    MailObjectDto mailObject = mailTaskDto.getMailObject();
    String mailContent = mailTaskDto.getMailObject().getMailContent();
    mailContent = mailContent.substring(0, mailContent.length() - MAIL_CONTENT_TRUNCATION_LENGTH);
    mailObject.setMailContent(mailContent);
    mailTaskDto.setMailObject(mailObject);
    return mailTaskDto;
  }

  private List<MailHistoryDto> findMailHistories(
      List<MailObject> mailObjects, String quartzClass, PageRequest pageRequest) {
    List<MailHistoryDto> mailTaskDtoList = new ArrayList<>();
    for (MailObject mailObject : mailObjects) {
      List<MailHistoryDto> mailTasks =
          mailTaskRepository
              .findByMailObjectWithoutCalledClass(mailObject, quartzClass, pageRequest)
              .toList()
              .stream()
              .map(mailTaskMapper::MailTaskToMailTaskDto)
              .map(this::removeTrackingTag)
              .toList();
      mailTaskDtoList = Stream.of(mailTasks, mailTaskDtoList).flatMap(Collection::stream).toList();
    }
    return mailTaskDtoList;
  }
}
