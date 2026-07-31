package com.africinvest.utils;

import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.ImportErrorDto;
import com.africinvest.erp.dto.importExcel.ImportErrorInfo;
import com.africinvest.erp.dto.importExcel.ImportErrorType;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.exception.*;
import com.africinvest.erp.repository.task.NotificationRepository;
import com.africinvest.erp.service.importExcel.IDynamicErrorHandling;
import com.africinvest.utils.constants.DateFormatConstants;
import java.io.IOException;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DateUtileService {

  public static final int MIN_VALID_YEAR = 1800;
  public static final int MAX_VALID_YEAR = 2100;
  public static final int DATE_LENGTH = 8;
  public static final int DATE_SLASH_INDEX = 2;
  public static final int SECOND_SLASH_INDEX = 5;
  public static final int SUBSTRING_END_INDEX = 6;

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  @Value("${user.timezone:}")
  private String timeZoneName;
  @Autowired
  private NotificationRepository notifRepository;
  @Autowired
  private ImportNotificationUtilService notificationUtil;
  @Autowired
  private IDynamicErrorHandling errorHandler;

  public Date getTimeZonedDate(Date date) {
    TimeZone defaultTimeZone = TimeZone.getTimeZone("GMT");
    if (timeZoneName != null && !timeZoneName.isEmpty()) {
      TimeZone userTimeZone = TimeZone.getTimeZone(timeZoneName);
      if (userTimeZone.equals(defaultTimeZone)) {
        return date;
      } else {
        long updatedTime = date.getTime() + TimeZone.getTimeZone(timeZoneName).getRawOffset();
        return new Date(updatedTime);
      }
    }
    return date;
  }

  public Date getDateValue(HSSFCell cell, AIUser user, int ligne, int column, String msgRelatedTo) {
    Date date = null;
    DateFormat formater = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formater.setTimeZone(TimeZone.getDefault());
    if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
      date = cell.getDateCellValue();
    } else {
      try {
        date = formater.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setDate(new Date());
        notification.setStatus(NotificationStatusEnum.ERROR);
        notification.setTitle(msgRelatedTo);
        notification.setDescription("Date is required! (Ligne:" + ligne + " cell:" + column + ")");
        notifRepository.save(notification);
        logger.error("An error occurred", e);
      }
    }
    return date;
  }

  public Date getDateValue(Cell cell, AIUser user, int ligne, int column, String msgRelatedTo) {
    Date date = null;
    DateFormat formater = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formater.setTimeZone(TimeZone.getDefault());
    if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
      date = cell.getDateCellValue();
    } else {
      try {
        date = formater.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setDate(new Date());
        notification.setStatus(NotificationStatusEnum.ERROR);
        notification.setTitle(msgRelatedTo);
        notification.setDescription("Date is required! (Ligne:" + ligne + " cell:" + column + ")");
        notifRepository.save(notification);
        logger.error("An error occurred", e);
      }
    }
    return date;
  }

  public Date getDateValueAndHandleError(ImportErrorInfo errorInfo, Cell cell)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException {
    Date date = null;
    DateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getDefault());
    if (cell == null) {
      return null;
    }
    if (cell.getCellTypeEnum().equals(CellType.NUMERIC) && DateUtil.isCellDateFormatted(cell)) {
      date = cell.getDateCellValue();
    } else if (cell.getCellTypeEnum().equals(CellType.STRING)) {
      try {
        String stringDate = cell.getStringCellValue();
        if (stringDate.length() == DATE_LENGTH && stringDate.charAt(DATE_SLASH_INDEX) == '/'
            && stringDate.charAt(SECOND_SLASH_INDEX) == '/') {
          stringDate = stringDate.substring(0, SUBSTRING_END_INDEX) + "20" + stringDate.substring(6);
        }
        date = formatter.parse(stringDate);
      } catch (ParseException e) {
        errorInfo.setErrorType(ImportErrorType.INVALIDDATE);
        errorHandler.handleError(errorInfo);
      }
    }
    return date;
  }

  public Date getDateValueAndPushNotif(Cell cell, AIUser user, int ligne, int column, String field,
      ImportTypeEnum msgRelatedTo)
      throws InvalidContentException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, IncorrectException, AlreadyExistException, AccessRightsException {
    Date date = null;
    DateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getDefault());
    if (cell.getCellTypeEnum().equals(CellType.NUMERIC) && DateUtil.isCellDateFormatted(cell)) {
      date = cell.getDateCellValue();
    } else {
      try {
        date = formatter.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        this.notificationUtil.sendErrorNotification(field, msgRelatedTo,
            ImportErrorType.INVALIDDATE, ligne, column, user);
      }
    }
    return date;
  }

  public Date getDateValueAndSendError(Cell cell, AIUser user, int row, int column, String field,
      List<ImportErrorDto> errorsList) {
    Date date = null;
    DateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formatter.setTimeZone(TimeZone.getDefault());
    if (cell.getCellTypeEnum().equals(CellType.NUMERIC) && DateUtil.isCellDateFormatted(cell)) {
      date = cell.getDateCellValue();
    } else if (cell.getCellTypeEnum().equals(CellType.STRING)) {
      try {
        date = formatter.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        ImportErrorDto error = new ImportErrorDto(field, cell.getStringCellValue(),
            ImportErrorType.INVALIDDATE, row + 1, column + 1);
        errorsList.add(error);
      }
    }
    return date;
  }

  public boolean isYearValid(int year) {
    return ((year > MIN_VALID_YEAR) && (year < MAX_VALID_YEAR));
  }

  public Date getDateValue(Cell cell) {
    Date date = null;
    DateFormat formater = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formater.setTimeZone(TimeZone.getDefault());
    if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
      date = cell.getDateCellValue();
    } else {
      try {
        date = formater.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        logger.error("An error occurred", e);
      }
    }
    return date;
  }

  public Date getDateValue(HSSFCell cell) {
    Date date = null;
    DateFormat formater = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    formater.setTimeZone(TimeZone.getDefault());
    if (cell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
      date = cell.getDateCellValue();
    } else {
      try {
        date = formater.parse(cell.getStringCellValue());
      } catch (ParseException e) {
        logger.error("An error occurred", e);
      }
    }
    return date;
  }
}
