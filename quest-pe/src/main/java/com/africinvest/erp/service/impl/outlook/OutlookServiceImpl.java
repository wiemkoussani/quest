package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.converters.mappers.MeetingCategoryMapper;
import com.africinvest.erp.converters.mappers.TaskMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.parameter.MeetingCategory;
import com.africinvest.erp.domain.task.ManualTask;
import com.africinvest.erp.domain.task.MessageNotification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.company.OutlookMeetingParametersDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.enumerations.QuestAppTypeEnum;
import com.africinvest.erp.enumerations.SpecificTaskTypeEnum;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.repository.parameter.MeetingCategoryRepository;
import com.africinvest.erp.repository.task.ManualTaskRepository;
import com.africinvest.erp.repository.task.MessageNotificationRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Commons.IPushNotificationService;
import com.africinvest.erp.service.Company.ICompanyMeetingService;
import com.africinvest.erp.service.Company.ICompanyService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import com.africinvest.erp.service.impl.Commons.TaskFactory;
import com.africinvest.erp.service.impl.Commons.TaskFactoryService;
import com.africinvest.erp.service.outlook.IOutlookService;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutlookServiceImpl implements IOutlookService {

  public static final int PAGE_SIZE = 20;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  final MessageNotificationRepository messageNotificationRepository;
  private final ICompanyService companyService;
  private final TaskMapper taskMapper;
  private final TaskFactoryService taskFactoryService;
  private final ManualTaskRepository manualTaskRepository;
  private final IPushNotificationService pushNotificationService;
  private final MeetingCategoryRepository meetingCategoryRepository;
  private final MeetingCategoryMapper meetingCategoryMapper;
  private final IAfricinvestEntityService africinvestEntityService;
  private final OutlookUtilsService outlookUtilsService;
  private final IParameterTypesService parameterTypesService;
  private final ICompanyMeetingService companyMeetingService;

  private String domain;
  private String email;
  private String password;


  @Override
  public ManualTaskDto saveManualTask(ManualTaskDto task) {
    ManualTask taskDom = null;
    ManualTask retrievedTask = null;
    TaskFactory<ManualTaskDto> taskFactory = new TaskFactory<>(taskFactoryService);
    if (task.getId() != null && task.getId() != 0) {
      retrievedTask = manualTaskRepository.findById(task.getId()).orElse(null);
      taskDom = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.MANUAL, task);
      taskDom.setCreationDate(retrievedTask.getCreationDate());
    } else {
      taskDom = (ManualTask) taskFactory.createTask(SpecificTaskTypeEnum.MANUAL, task);
    }
    ManualTask savedTask = manualTaskRepository.save(taskDom);
    List<MessageNotification> msgNotifications = new ArrayList<>();
    for (AIUser receiver : savedTask.getAssignees()) {
      msgNotifications.add(new MessageNotification(receiver, savedTask));
      this.pushNotificationService.pushToUserAfterTransactionCommit(receiver.getId() + QuestAppTypeEnum.ERP.toString(), "newTask",
          "New Task Received");
    }
    messageNotificationRepository.saveAll(msgNotifications);
    return taskMapper.manualTaskToManualTaskDto(savedTask);
  }


  @Override
  public DocumentDto uploadDocumentWithOwner(HttpServletRequest request,
      HttpServletResponse response) throws IOException, NotAllowedFileContentType {

    return null;
  }

  @Override
  public boolean saveSentMails(MimeMessage message) throws MessagingException {
    if (this.domain != null) {
      Session session = outlookUtilsService.getSession(this.domain, true);
      try {
        Store store = session.getStore("imap");
        store.connect("outlook.office365.com", this.email, this.password);
        Folder folder = store.getFolder("Sent");
        if (!folder.exists()) {
          folder.create(Folder.HOLDS_MESSAGES);
        }
        folder.open(Folder.READ_WRITE);
        message.setFlag(Flags.Flag.SEEN, true);
        folder.appendMessages(new Message[]{message});
        store.close();
        return true;
      } catch (Exception e) {
        logger.error("An error occurred", e);
        return false;
      }
    }
    return false;
  }


  @Override
  public OutlookMeetingParametersDto getMeetingParameters() {
    OutlookMeetingParametersDto meetingParametersDto = new OutlookMeetingParametersDto();

    // Get Meeting Types
    meetingParametersDto.setTypes(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.MEETING_TYPE));

    //Get Meeting Categories
    List<MeetingCategory> categories = meetingCategoryRepository.findByActiveTrueOrderBySortRankAsc();
    meetingParametersDto.setMeetingCategories(categories
        .stream()
        .map(meetingCategoryMapper::meetingCategoryToMeetingCategoryDto)
        .toList());

    //Get Meeting Participants
    meetingParametersDto.setParticipants(africinvestEntityService.getMeetingParticipants());

    //Get Meeting Companies
    meetingParametersDto.setCompanies(companyService.findCompaniesByCategory());

    return meetingParametersDto;
  }

  @Override
  public ResultListWrapper<MeetingDto> getMeetingsByPage(int pageNumber) {
    SpecificationConfig specificationConfig = new SpecificationConfig("id", "DESC", "",
        "");
    return companyMeetingService.getMeetingsByPage(PageRequest.of(pageNumber - 1, PAGE_SIZE),
        specificationConfig);

  }

}
