package com.africinvest.utils;

import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.importExcel.ImportInfoEnum;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.service.notification.INotificationService;
import java.io.IOException;
import java.util.Date;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import org.apache.poi.ss.util.CellReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ImportNotificationUtilService {

  private static final String importNotification = "Import Notification";
  private final INotificationService notificationService;
  @Value("${application.temporaryFileImport}")
  private String importPath;

  public ImportNotificationUtilService(INotificationService notificationService) {
    this.notificationService = notificationService;
  }

  public void sendErrorNotification(String fieldName, ImportTypeEnum type,
      ImportErrorType notificationType, int row, int cell, AIUser user)
      throws MandatoryFieldException, IOException, InvalidContentException, BooleanException, NotUniqueResultException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Logger logger = logger();
    logger.info(this.getLogMsg(notificationType, fieldName));
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle((String) ImportUtils.getImportInfo(type, ImportInfoEnum.IMPORT_NAME));
    notification.setDescription(
        this.getNotificationDescription(notificationType, fieldName, row + 1, cell));
    notificationService.persistThenPush(notification, importNotification);
    this.exceptionThrower(notificationType);
  }

  public void fileErrorNotification(ImportTypeEnum type, ImportErrorType notificationType,
      AIUser user)
      throws MandatoryFieldException, IOException, InvalidContentException, BooleanException, NotUniqueResultException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Logger logger = logger();
    logger.info(this.getLogMsg(notificationType, ""));
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle((String) ImportUtils.getImportInfo(type, ImportInfoEnum.IMPORT_NAME));
    notification.setDescription(this.getFileNotificationDescription(notificationType));
    notificationService.persistThenPush(notification, importNotification);
    this.exceptionThrower(notificationType);
  }

  public void sendSuccessNotification(String fileName, ImportTypeEnum type, AIUser user) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.SUCCESS);
    notification.setTitle((String) ImportUtils.getImportInfo(type, ImportInfoEnum.IMPORT_NAME));
    notification.setDescription("The import of " + fileName + " has been successfully made!");
    notificationService.persistThenPush(notification, importNotification);
  }

  public void sendImportNotification(Boolean isEmpty, ImportTypeEnum type, AIUser user) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setTitle((String) ImportUtils.getImportInfo(type, ImportInfoEnum.IMPORT_NAME));
    if (Boolean.TRUE.equals(isEmpty)) {
      notification.setStatus(NotificationStatusEnum.ERROR);
      notification.setDescription("No entities to be imported !");
    } else {
      notification.setStatus(NotificationStatusEnum.SUCCESS);
      notification.setDescription("The import has been successfully made!");
    }
    notificationService.persistThenPush(notification, importNotification);
  }

  public void sendFileExcessNotification(ImportTypeEnum type, int maxRows, AIUser user) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle((String) ImportUtils.getImportInfo(type, ImportInfoEnum.IMPORT_NAME));
    notification.setDescription(
        "The uploaded file is exceeding the number of " + maxRows + " rows allowed in " + type
            + " Template, only the first " + maxRows + " were copied.");
    notificationService.persistThenPush(notification, importNotification);
  }

  public void sendUnsupportedNotification(String fileName, String extensions, AIUser user) {
    Notification notification = new Notification();
    notification.setUser(user);
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle("File Import");
    notification.setDescription(fileName + " extension must be " + extensions + ".");
    notificationService.persistThenPush(notification, importNotification);
  }

  private String getNotificationDescription(ImportErrorType notificationType, String fieldName,
      int row, int cellNum) {
    String cell = CellReference.convertNumToColString(cellNum);
    return switch (notificationType) {
      case REQUIRED -> (fieldName + " is required! (Row: " + row + " Column: " + cell + ")");
      case DUPLICATED -> (fieldName + " already exists! (Row: " + row + " Column: " + cell + ")");
      case INVALID -> (fieldName + " is invalid! (Row: " + row + " Column: " + cell + ")");
      case YESNO -> (fieldName + " must be 'Yes' or 'No' (Row: " + row + " Column: " + cell + ")");
      case INCORRECT -> (fieldName + " is incorrect!' (Row: " + row + " Column: " + cell + ")");
      case NOTFOUND -> (fieldName + " not found!' (Row: " + row + " Column: " + cell + ")");
      case NOTUNIQUE -> ("Too many " + fieldName + " found!' (Row: " + row + " Column: " + cell + ")");
      case INVALIDDATE -> (fieldName + " must be a date! (Row: " + row + " Column: " + cell + ")");
      case WORKFLOW -> (fieldName + " version is not fully configured! (Row: " + row + " Column: " + cell + ")");
      case NUMBER -> (fieldName + " must be numeric! (Row: " + row + " Column: " + cell + ")");
      case FUNDCOMPANYINCOMPATIBLE -> "Combination company/fund does not exist!";
      case DEALEXISTS -> "Deal and fund combination already exists";
      case FOLLOWONINCOMPATIBLE -> "You cannot set Follow-on investment type";
      case EMPTYSHEET, WRONG_TEMPLATE, FUNDNOTFOUND, NOTICESNOTFOUND -> "";
      case FORBIDDEN -> (fieldName + " access forbidden! (Row: " + row + " Column: " + cell + ")");
      case UNIQUEREGION ->
          (fieldName + "region value should be different from the other two regions! (Row: " + row + " Column: " + cell + ")");
    };
  }

  private String getFileNotificationDescription(ImportErrorType notificationType) {
    return switch (notificationType) {
      case EMPTYSHEET -> ("No Data to be imported!");
      case WRONG_TEMPLATE -> ("Please select appropriate Template.");
      case FUNDNOTFOUND -> ("Fund not found!");
      case NOTICESNOTFOUND -> ("No Notices found!");
      case FORBIDDEN -> ("Forbidden!");
      case REQUIRED, DUPLICATED, INVALID, INVALIDDATE, YESNO, INCORRECT, NOTUNIQUE, NOTFOUND, NUMBER, WORKFLOW, FUNDCOMPANYINCOMPATIBLE,
           DEALEXISTS, FOLLOWONINCOMPATIBLE, UNIQUEREGION -> "";
    };
  }

  private void exceptionThrower(ImportErrorType notificationType)
      throws MandatoryFieldException, AlreadyExistException, InvalidContentException, BooleanException, IncorrectException,
      ResultNotFoundException, NotUniqueResultException, AccessRightsException {
    switch (notificationType) {
      case REQUIRED -> throw new MandatoryFieldException();
      case DUPLICATED -> throw new AlreadyExistException();
      case YESNO -> throw new BooleanException();
      case INCORRECT -> throw new IncorrectException();
      case NOTFOUND -> throw new ResultNotFoundException();
      case NOTUNIQUE -> throw new NotUniqueResultException();
      case FORBIDDEN -> throw new AccessRightsException();
      default -> throw new InvalidContentException();
    }
  }

  private String getLogMsg(ImportErrorType notificationType, String fieldName) {
    return switch (notificationType) {
      case REQUIRED -> (fieldName + " is required!");
      case DUPLICATED -> (fieldName + " already exists!");
      case INVALID -> (fieldName + " is invalid!");
      case YESNO -> (fieldName + " must be 'oui' or 'non'");
      case INCORRECT -> (fieldName + " is incorrect!");
      case NOTFOUND -> (fieldName + " is not found!");
      case NOTUNIQUE -> ("Too many " + fieldName + " found!");
      case INVALIDDATE -> (fieldName + " must be a date!");
      case EMPTYSHEET -> ("No Data to be imported!");
      case FORBIDDEN -> (fieldName + " is forbidden!");
      default -> "";
    };
  }

  private Logger logger() throws SecurityException, IOException {
    FileHandler fh;
    String className = this.getClass().getSimpleName();
    Logger logger = Logger.getLogger(className);
    String filePath = importPath + "LogFile.log";
    fh = new FileHandler(filePath);
    logger.addHandler(fh);
    SimpleFormatter formatter = new SimpleFormatter();
    fh.setFormatter(formatter);
    fh.close();
    return logger;
  }
}
