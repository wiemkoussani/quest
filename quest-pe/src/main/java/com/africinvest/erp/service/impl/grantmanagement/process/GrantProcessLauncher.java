package com.africinvest.erp.service.impl.grantmanagement.process;

import com.africinvest.erp.domain.grantManagement.FtiGrant;
import com.africinvest.erp.domain.grantManagement.GrantProcessStep;
import com.africinvest.erp.domain.grantManagement.GrantTask;
import com.africinvest.erp.domain.grantManagement.UnlockRequestHistory;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.enumerations.ProcessInstanceStepStateEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantProcessStepNameEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTeamRoleEnum;
import com.africinvest.erp.repository.grantmanagement.GrantProcessStepRepository;
import com.africinvest.erp.repository.grantmanagement.GrantRepository;
import com.africinvest.erp.repository.grantmanagement.GrantTaskRepository;
import com.africinvest.erp.repository.grantmanagement.IUnlockRequestRepository;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.service.grantmanagement.IGrantTaskService;
import com.africinvest.erp.service.grantmanagement.process.GrantTaskValidationService;
import com.africinvest.erp.service.mailing.IMailingMergeTagsService;
import com.africinvest.utils.mailing.IMailSender;
import com.africinvest.utils.mailing.Mail;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Stream;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GrantProcessLauncher {


  private final GrantTaskRepository grantTaskRepository;
  private final GrantProcessStepRepository grantProcessStepRepository;
  private final IGrantTaskService grantTaskService;
  private final IUnlockRequestRepository unlockRequestRepository;
  private final GrantTaskValidationService taskValidationService;
  private final GrantRepository grantRepository;
  private static final String GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE = "Grant Task Notification";
  private static final String GRANT_REJECTED_TASK_NOTIFICATION_EMAIL_TEMPLATE = "Grant Rejected Task Notification";
  private final MailTemplateRepository mailTemplateRepository;
  private final IMailingMergeTagsService mergeTagsService;


  private final IMailSender mailSender;

  @Value("${grant.mails.addresses}")
  private String grantMailsAddresses;

  public UnlockRequestHistory launchProcess(UnlockRequestHistory unlockRequestHistory, FtiGrant ftiGrant) {

    List<GrantProcessStep> steps = new ArrayList<>();

    for (int i = 0; i < 7; i++) {
      GrantProcessStep step = new GrantProcessStep();
      GrantProcessStepNameEnum stepName = getGrantProcessStepNameFromIndex(i);
      if (i == 1) {
        launchSecondStep(ftiGrant, step);
      }
      steps.add(createStep(step, stepName));
    }

    List<GrantProcessStep> savedSteps = grantProcessStepRepository.saveAll(steps);
    unlockRequestHistory.getSteps().addAll(savedSteps);

    return unlockRequestRepository.save(unlockRequestHistory);

  }

  public void launchSecondStep(FtiGrant ftiGrant, GrantProcessStep step) {
    List<GrantTask> tasks = grantTaskService.createCheckListTasks(ftiGrant);
    List<GrantTask> savedTasks = grantTaskRepository.saveAll(tasks);
    step.setTasks(savedTasks);
  }

  private GrantProcessStepNameEnum getGrantProcessStepNameFromIndex(int i) {
    switch (i) {
      case 0 -> {
        return GrantProcessStepNameEnum.RECEIVE_UNLOCK_REQUEST;
      }
      case 1 -> {
        return GrantProcessStepNameEnum.CHECKLIST_DOCUMENT_VERIFICATION;
      }
      case 2 -> {
        return GrantProcessStepNameEnum.DATA_VERIFICATION;
      }
      case 3 -> {
        return GrantProcessStepNameEnum.FOLDER_VERIFICATION_FINANCIAL_DIRECTION;
      }
      case 4 -> {
        return GrantProcessStepNameEnum.TRANSFER_ORDER_GENERATION;
      }
      case 5 -> {
        return GrantProcessStepNameEnum.TRANSFER_ORDER_VALIDATION;
      }
      case 6 -> {
        return GrantProcessStepNameEnum.NOTIFY;
      }
      default -> {
        return null;
      }
    }
  }

  private GrantProcessStepNameEnum getInfraGrantProcessStepNameFromIndex(int i) {
    switch (i) {
      case 0 -> {
        return GrantProcessStepNameEnum.UPLOAD_DOCUMENT;
      }
      case 1 -> {
        return GrantProcessStepNameEnum.DATA_VERIFICATION;
      }
      case 2 -> {
        return GrantProcessStepNameEnum.FOLDER_VERIFICATION_FINANCIAL_DIRECTION;
      }
      case 3 -> {
        return GrantProcessStepNameEnum.TRANSFER_ORDER_GENERATION;
      }
      case 4 -> {
        return GrantProcessStepNameEnum.TRANSFER_ORDER_VALIDATION;
      }
      case 5 -> {
        return GrantProcessStepNameEnum.NOTIFY;
      }
      default -> {
        return null;
      }
    }
  }

  public GrantProcessStep createStep(GrantProcessStep step, GrantProcessStepNameEnum name) {
    step.setName(name);
    if (name == GrantProcessStepNameEnum.RECEIVE_UNLOCK_REQUEST) {
      step.setProcessStepStateEnum(ProcessInstanceStepStateEnum.FINISHED);
    } else {
      step.setProcessStepStateEnum(ProcessInstanceStepStateEnum.PENDING);
    }
    return step;
  }


  public GrantProcessStep launchThirdStep(FtiGrant ftiGrant, UnlockRequestHistory unlockRequestHistory) {
    List<GrantProcessStep> steps = new ArrayList<>();
    if (unlockRequestHistory != null) {
      steps = unlockRequestHistory.getSteps();
    }

    Optional<GrantProcessStep> thirdStep = steps.stream()
        .filter(step -> step.getName().equals(GrantProcessStepNameEnum.DATA_VERIFICATION))
        .findFirst();
    List<GrantTask> tasks = grantTaskService.createValidationTasks(ftiGrant, GrantTeamRoleEnum.INVESTMENT_SUPPORT_MANAGER);
    List<GrantTask> savedTasks = grantTaskRepository.saveAll(tasks);
    return setSavedTasksToExistingStep(thirdStep, savedTasks);
  }

  public GrantProcessStep launchFourthStep(FtiGrant ftiGrant, UnlockRequestHistory unlockRequestHistory) {
    List<GrantProcessStep> steps = new ArrayList<>();
    if (unlockRequestHistory != null) {
      steps = unlockRequestHistory.getSteps();
    }

    Optional<GrantProcessStep> fourthStep = steps.stream()
        .filter(step -> step.getName().equals(GrantProcessStepNameEnum.FOLDER_VERIFICATION_FINANCIAL_DIRECTION))
        .findFirst();
    List<GrantTask> tasks = grantTaskService.createValidationTasks(ftiGrant, GrantTeamRoleEnum.FINANCIAL_DIRECTION);
    List<GrantTask> savedTasks = grantTaskRepository.saveAll(tasks);
    return setSavedTasksToExistingStep(fourthStep, savedTasks);
  }

  public GrantProcessStep launchFifthStep(FtiGrant ftiGrant, UnlockRequestHistory unlockRequestHistory) {
    List<GrantProcessStep> steps = new ArrayList<>();
    if (unlockRequestHistory != null) {
      steps = unlockRequestHistory.getSteps();
    }

    Optional<GrantProcessStep> fifthStep = steps.stream()
        .filter(step -> step.getName().equals(GrantProcessStepNameEnum.TRANSFER_ORDER_GENERATION))
        .findFirst();
    List<GrantTask> tasks = grantTaskService.createOrderGenerationTasks(ftiGrant);
    List<GrantTask> savedTasks = grantTaskRepository.saveAll(tasks);
    return setSavedTasksToExistingStep(fifthStep, savedTasks);
  }

  public GrantProcessStep launchSixthStep(FtiGrant ftiGrant, UnlockRequestHistory unlockRequestHistory) {
    List<GrantProcessStep> steps = new ArrayList<>();
    if (unlockRequestHistory != null) {
      steps = unlockRequestHistory.getSteps();
    }

    Optional<GrantProcessStep> sixthStep = steps.stream()
        .filter(step -> step.getName().equals(GrantProcessStepNameEnum.TRANSFER_ORDER_VALIDATION))
        .findFirst();
    List<GrantTask> tasks = grantTaskService.createValidationTasks(ftiGrant, GrantTeamRoleEnum.GENERAL_MANAGER);
    List<GrantTask> savedTasks = grantTaskRepository.saveAll(tasks);
    return setSavedTasksToExistingStep(sixthStep, savedTasks);
  }

  public GrantProcessStep launchSeventhStep(FtiGrant ftiGrant, UnlockRequestHistory unlockRequestHistory) {
    List<GrantProcessStep> steps;
    if (unlockRequestHistory == null) {
      return null;
    }
    steps = unlockRequestHistory.getSteps();

    Optional<GrantProcessStep> seventhStep = steps.stream()
        .filter(step -> step.getName().equals(GrantProcessStepNameEnum.NOTIFY))
        .findFirst();
    seventhStep.get().setProcessStepStateEnum(ProcessInstanceStepStateEnum.FINISHED);
    taskValidationService.setUnlockRequestAsFinished(ftiGrant.getId());
    sendNotificationEmails(ftiGrant, unlockRequestHistory);
    return grantProcessStepRepository.save(seventhStep.get());
  }

  private void sendNotificationEmails(FtiGrant grant, UnlockRequestHistory unlockRequestHistory) {
    String calledClass = this.getClass().getSimpleName();
    String primeType = "-";
    NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.US);
    String doa = grant.getBenefitGrantDecisionNumber();
    String toAddress = grantMailsAddresses;
    MailTemplate template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.GRANT_NOTIFICATION);
    List<String> items = Stream.of(toAddress.split(","))
        .map(String::trim)
        .toList();
    String subject = "Grant Process Finished";
    GrantStatusEnum grantStatusEnum = unlockRequestHistory.getRequestedStatus();
    String sliceName = "";
    if (grantStatusEnum == GrantStatusEnum.FIRST_UNLOCK_REQUEST) {
      sliceName = "1ère Tranche";
    } else if (grantStatusEnum == GrantStatusEnum.SECOND_UNLOCK_REQUEST) {
      sliceName = "2ème Tranche";
    }
    String deblockedAmount = "";
    if (unlockRequestHistory.getRequestedStatus() == GrantStatusEnum.FIRST_UNLOCK_REQUEST) {
      deblockedAmount = grant.getFirstSliceAmount() != null ? numberFormat.format(grant.getFirstSliceAmount()) : String.valueOf(0);
    } else if (unlockRequestHistory.getRequestedStatus() == GrantStatusEnum.SECOND_UNLOCK_REQUEST) {
      deblockedAmount = grant.getSecondSliceAmount() != null ? numberFormat.format(grant.getSecondSliceAmount()) : String.valueOf(0);
    }
    Map<String, String> extraParams = new HashMap<>();
    extraParams.put("sliceName", sliceName);
    extraParams.put("deblockedAmount", deblockedAmount);
    String mailBody = template.getHtmlData();
    String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, grant, extraParams);
    Mail mail = new Mail();
    mail.setMailSubject("Notification de Déblocage de Prime -" + grant.getProject().getCompany().getName() + "- DOA :" + doa);
    mail.setMailContent(mailBodyWithMergeTags);
    mail.setContentType("text/plain; charset=UTF-8");
    for (String emailAddress : items) {
      mail.setMailTo(emailAddress);
      mailSender.sendContactMailFromClass(mail, calledClass);
    }
  }

  public void sendTaskEmailNotification(String emailTemplateName, GrantProcessStep step) {
    Map<String, String> extraParams = new HashMap<>();
    String calledClass = this.getClass().getSimpleName();
    MailTemplate template = new MailTemplate();
    Map<String, String> concernedUsersEmails = new HashMap<>();
    List<GrantTask> tasks = new ArrayList<>();
    String taskName = null;
    if (!step.getTasks().isEmpty()) {
      tasks = step.getTasks();
    }
    if (!tasks.isEmpty()) {
      for (GrantTask task : tasks) {
        if (task.getConcernedUser() != null) {
          concernedUsersEmails.put(task.getConcernedUser().getFirstName() + " " + task.getConcernedUser().getLastName(),
              task.getConcernedUser().getEmail());
        }
      }
      taskName = getRelatedTaskName(step.getName());
    }
    UnlockRequestHistory requestHistory = unlockRequestRepository.findUnlockRequestByStepId(step.getId());
    GrantStatusEnum grantStatusEnum = requestHistory.getRequestedStatus();
    String sliceName = "";
    if (grantStatusEnum == GrantStatusEnum.FIRST_UNLOCK_REQUEST) {
      sliceName = "1ère Tranche";
    } else if (grantStatusEnum == GrantStatusEnum.SECOND_UNLOCK_REQUEST) {
      sliceName = "2ème Tranche";
    }
    String rejectionReason = step.getReasonOfRejection() != null ? step.getReasonOfRejection() : "";
    FtiGrant ftiGrant = grantRepository.findGrantByUnlockRequestId(requestHistory.getId());
    String companyName = ftiGrant.getProject().getCompany().getName();
    String doa = ftiGrant.getBenefitGrantDecisionNumber();

    String subject = "";
    if (emailTemplateName == GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE) {
      subject = "Objet : Notification de tâche en attente – " + companyName + " - DOA : " + doa + " – " + sliceName;
      template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
          MailTemplateRelatedEventEnum.GRANT_TASK_NOTIFICATION);
    } else if (emailTemplateName == GRANT_REJECTED_TASK_NOTIFICATION_EMAIL_TEMPLATE) {
      subject = "Objet :  Notification de refus de déblocage de prime  – " + companyName + " - DOA : " + doa + " – " + sliceName;
      template = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
          MailTemplateRelatedEventEnum.GRANT_REJECTED_TASK_NOTIFICATION);
    }
    extraParams.put("subject", subject);
    extraParams.put("sliceName", sliceName);
    Mail mail = new Mail();
    mail.setMailSubject(subject);
    if (emailTemplateName == GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE) {
      for (String emailAddress : concernedUsersEmails.values()) {
        String username =
            getKeysFromValue(concernedUsersEmails, emailAddress) != null ? getKeysFromValue(concernedUsersEmails, emailAddress)
                : "Utilisateur";
        extraParams.put("username", username);
        extraParams.put("taskName", taskName);
        String mailBody = template.getHtmlData();
        String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, ftiGrant, extraParams);
        mail.setMailContent(mailBodyWithMergeTags);
        mail.setMailTo(emailAddress);
        mailSender.sendContactMailFromClass(mail, calledClass);
      }
    } else if (emailTemplateName == GRANT_REJECTED_TASK_NOTIFICATION_EMAIL_TEMPLATE) {
      extraParams.put("rejectionReason", rejectionReason);
      String mailBody = template.getHtmlData();
      String mailBodyWithMergeTags = this.mergeTagsService.addMergeTagsWithExtraParams(mailBody, ftiGrant, extraParams);
      mail.setMailContent(mailBodyWithMergeTags);
      String toAddress = grantMailsAddresses;
      List<String> items = Stream.of(toAddress.split(","))
          .map(String::trim)
          .toList();
      for (String emailAddress : items) {
        mail.setMailTo(emailAddress);
        mailSender.sendContactMailFromClass(mail, calledClass);
      }
    }
  }

  private String getKeysFromValue(Map<String, String> hm, String value) {
    String key = null;
    for (String o : hm.keySet()) {
      if (hm.get(o).equals(value)) {
        key = o;
        break;
      }
    }
    return key;
  }

  private String getRelatedTaskName(GrantProcessStepNameEnum grantProcessStepNameEnum) {
    return switch (grantProcessStepNameEnum) {
      case CHECKLIST_DOCUMENT_VERIFICATION -> "checklist de vérification des documents de demande de déblocage";
      case DATA_VERIFICATION -> "Vérification de la conformité des données";
      case FOLDER_VERIFICATION_FINANCIAL_DIRECTION -> "Vérification du dossier par la direction financière";
      case TRANSFER_ORDER_GENERATION -> "Génération de l'ordre de virement";
      case TRANSFER_ORDER_VALIDATION -> "Validation de l'ordre de virement";
      default -> "Invalid task";
    };
  }

  private GrantProcessStep setSavedTasksToExistingStep(Optional<GrantProcessStep> step, List<GrantTask> savedTasks) {
    if (step.isPresent()) {
      Optional<GrantProcessStep> existingStep = grantProcessStepRepository.findById(step.get().getId());
      if (existingStep.isPresent()) {
        existingStep.get().setTasks(savedTasks);
        sendTaskEmailNotification(GRANT_TASK_NOTIFICATION_EMAIL_TEMPLATE, existingStep.get());
        return existingStep.get();
      } else {
        return null;
      }
    } else {
      return null;
    }
  }

  public UnlockRequestHistory launchInfraStructureProcess(UnlockRequestHistory savedUnlockRequestHistory, FtiGrant ftiGrant) {
    List<GrantProcessStep> steps = new ArrayList<>();

    for (int i = 0; i < 6; i++) {
      GrantProcessStep step = new GrantProcessStep();
      GrantProcessStepNameEnum stepName = getInfraGrantProcessStepNameFromIndex(i);
      if (i == 0) {
        launchFirstInfraStructureProcessStep(ftiGrant, step);
      }
      steps.add(createStep(step, stepName));
    }

    List<GrantProcessStep> savedSteps = grantProcessStepRepository.saveAll(steps);
    savedUnlockRequestHistory.getSteps().addAll(savedSteps);

    return unlockRequestRepository.save(savedUnlockRequestHistory);

  }

  public void launchFirstInfraStructureProcessStep(FtiGrant ftiGrant, GrantProcessStep step) {
    List<GrantTask> tasks = grantTaskService.createUploadDocumentTasks(ftiGrant);
    List<GrantTask> savedTasks = grantTaskRepository.saveAll(tasks);
    step.setTasks(savedTasks);
  }
}
