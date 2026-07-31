package com.africinvest.utils.mailing;

import static net.fortuna.ical4j.util.CompatibilityHints.KEY_OUTLOOK_COMPATIBILITY;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.domain.quartzMail.MailTask;
import com.africinvest.erp.domain.task.Notification;
import com.africinvest.erp.dto.commons.ICalItems;
import com.africinvest.erp.enumerations.NotificationStatusEnum;
import com.africinvest.erp.enumerations.QuartzStatusEnum;
import com.africinvest.erp.service.notification.INotificationService;
import com.africinvest.erp.service.outlook.IOutlookService;
import com.africinvest.erp.service.quartzMail.IMailTaskService;
import com.africinvest.utils.FileUtils;
import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.ParseException;
import java.util.*;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.TimeZone;
import net.fortuna.ical4j.model.component.*;
import net.fortuna.ical4j.model.parameter.Cn;
import net.fortuna.ical4j.model.parameter.PartStat;
import net.fortuna.ical4j.model.parameter.Role;
import net.fortuna.ical4j.model.parameter.Rsvp;
import net.fortuna.ical4j.model.property.*;
import net.fortuna.ical4j.util.CompatibilityHints;
import net.fortuna.ical4j.validate.ValidationException;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Mailer implements IMailSender {

  private static final String mailNotification = "MailNotification";
  public static final int INITIAL_HOUR_OF_DAY = 12;
  public static final int EXECUTION_COUNT_UNSET = -2;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  @Autowired
  IMailTaskService mailTaskService;
  @Value("${smtp.realmailsender}")
  private String REAL_MAIL_SENDER;
  @Value("${application.temporaryFileImport}")
  private String filePath;
  @Autowired
  private INotificationService notificationService;
  @Autowired
  private IOutlookService outlookService;
  @Autowired
  private VelocityEngine velocityEngine;
  @Autowired
  private JavaMailSender mailSender;
  @Autowired
  private SessionBean sessionBean;

  private MailTask send(Mail mail, MailTask mailTask) {

    MimeMessage mimeMessage = mailSender.createMimeMessage();
    try {
      MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
      setMimeMessageContentFromMail(mail, mimeMessageHelper);
      MimeBodyPart messageBodyPart = new MimeBodyPart();
      Multipart multipart = new MimeMultipart();
      messageBodyPart.setText(mailTask.getMailObject().getMailContent());
      messageBodyPart.addHeaderLine("Content-Type: text/html");
      if (mail.getAttachementFile() != null) {
        multipart.addBodyPart(messageBodyPart);
        messageBodyPart = new MimeBodyPart();
        DataSource source = new FileDataSource(mail.getAttachementFile());
        messageBodyPart.setDataHandler(new DataHandler(source));
        messageBodyPart.addHeaderLine(
            "Content-Type: text/calendar; method=REQUEST;charset=\"utf-8\"");
        messageBodyPart.addHeader("content-class", "urn:content-classes:calendarmessage");
      }
      multipart.addBodyPart(messageBodyPart);
      mimeMessage.setContent(multipart);
      mailSender.send(mimeMessageHelper.getMimeMessage());
      mailTask = mailTaskService.updateAndCheckMailBounced(mailTask);

      return mailTaskService.save(mailTask);

    } catch (MessagingException | UnsupportedEncodingException ex) {
      logger.error("An error occurred", ex);
    } catch (MailSendException mailSendException) {
      SendNotificationToUser(mailTask);
      return mailTaskService.save(mailTask);
    }
    return mailTask;
  }

  private void setMimeMessageContentFromMail(Mail mail, MimeMessageHelper mimeMessageHelper)
      throws MessagingException, UnsupportedEncodingException {
    mimeMessageHelper.setFrom(REAL_MAIL_SENDER, mail.getMailFrom());
    mimeMessageHelper.setTo(mail.getMailTo());
    mimeMessageHelper.setCc(mail.getMailCc());
    mimeMessageHelper.setSubject(mail.getMailSubject());
  }

  private MailTask sendContactMail(Mail mail, MailTask mailTask) {
    MimeMessage mimeMessage = mailSender.createMimeMessage();
    try {
      MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage, true);
      setMimeMessageContentFromMail(mail, mimeMessageHelper);
      MimeBodyPart messageBodyPart = new MimeBodyPart();
      Multipart multipart = new MimeMultipart();
      messageBodyPart.setText(mailTask.getMailObject().getMailContent());
      messageBodyPart.addHeaderLine("Content-Type: text/html");

      if (mail.getAttachements() != null && mail.getAttachements().size() > 0) {
        for (File file : mail.getAttachements()) {
          multipart.addBodyPart(messageBodyPart);
          // Part two is attachment
          messageBodyPart = new MimeBodyPart();
          DataSource source = new FileDataSource(file);
          messageBodyPart.setDataHandler(new DataHandler(source));
          messageBodyPart.addHeaderLine(
              "Content-Type: application/octet-stream; method=REQUEST;charset=\"utf-8\"");
          messageBodyPart.setFileName(file.getName());
          messageBodyPart.addHeader("content-class", "urn:schemas:httpmail:attachmentfilename");
        }
      }
      multipart.addBodyPart(messageBodyPart);
      mimeMessage.setContent(multipart);
      mailSender.send(mimeMessageHelper.getMimeMessage());
      outlookService.saveSentMails(mimeMessageHelper.getMimeMessage());
      mailTask = mailTaskService.updateAndCheckMailBounced(mailTask);
      return mailTaskService.save(mailTask);
    } catch (MessagingException | UnsupportedEncodingException e) {
      mailTask.getMailReporter().setExecutionCount(EXECUTION_COUNT_UNSET);
      return mailTaskService.save(mailTask);
    } catch (MailSendException mailSendException) {
      this.SendNotificationToUser(mailTask);
      return mailTaskService.save(mailTask);
    }
  }

  @Override
  @Transactional
  public MailTask sendContactMailFromClass(Mail mail, String calledClass) {
    MailTask mailTask = mailTaskService.createTaskWithCalledClass(mail, calledClass);
    return sendContactMail(mail, mailTask);
  }

  public String constructMailBody(String templatePath, Map<String, String> templateVariables) {

    Template template = velocityEngine.getTemplate("/" + templatePath);
    VelocityContext velocityContext = new VelocityContext();
    for (String varKey : templateVariables.keySet()) {
      velocityContext.put(varKey, templateVariables.get(varKey));
    }
    StringWriter stringWriter = new StringWriter();
    template.merge(velocityContext, stringWriter);
    String message = stringWriter.toString();
    return message;
  }

  @Override
  public File constructICalFile(ICalItems item) {
    String fileName = FileUtils.generateUniqueFileName() + "Calendar.ics";
    String calFile = filePath + fileName;
    Calendar startCal = Calendar.getInstance();
    if (item.getStartDate() != null) {
      startCal.setTime(item.getStartDate());
    }
    startCal.set(Calendar.HOUR_OF_DAY, INITIAL_HOUR_OF_DAY);
    Calendar endCal = null;
    if (item.getEndDate() != null) {
      endCal = Calendar.getInstance();
      endCal.setTime(item.getEndDate());
      endCal.set(Calendar.HOUR_OF_DAY, INITIAL_HOUR_OF_DAY);
    } else {
      endCal = startCal;
    }
    String subject = item.getSubject();
    String location = item.getLocation();
    String description = item.getDescription();

    String hostEmail = item.getOrganizer();
    net.fortuna.ical4j.model.Calendar calendar = new net.fortuna.ical4j.model.Calendar();
    calendar.getProperties().add(new ProdId("Microsoft Exchange Server 2010"));
    calendar.getProperties().add(Version.VERSION_2_0);
    calendar.getProperties().add(Method.REQUEST);

    VTimeZone vtimezone = getVTimeZone();

    calendar.getComponents().add(vtimezone);

    CompatibilityHints.setHintEnabled(KEY_OUTLOOK_COMPATIBILITY, true);

    VEvent meeting = getVEvent(item, startCal, vtimezone, endCal, subject, location, description, hostEmail);

    calendar.getComponents().add(meeting);

    VAlarm alarm = getVAlarm(item, startCal);

    if (alarm != null) {
      calendar.getComponents().add(alarm);
    }

    FileOutputStream fout = null;
    File file = null;

    try {
      fout = new FileOutputStream(calFile);
      file = new File(calFile);
    } catch (FileNotFoundException e) {
      logger.error("An error occurred", e);
    }

    CalendarOutputter outputter = new CalendarOutputter();
    outputter.setValidating(false);

    try {
      outputter.output(calendar, fout);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    } catch (ValidationException e) {
      logger.error("An error occurred", e);
    }
    return file;
  }

  public VAlarm getVAlarm(ICalItems item, Calendar startCal) {
    VAlarm alarm = null;
    if (Math.abs(item.getReminderAfter()) > 0) {
      startCal.add(Calendar.DAY_OF_YEAR, (int) item.getReminderAfter());
      net.fortuna.ical4j.model.DateTime alDt =
          new net.fortuna.ical4j.model.DateTime(startCal.getTime());
      alarm = new VAlarm(alDt);
    }
    return alarm;
  }

  public VEvent getVEvent(ICalItems item, Calendar startCal, VTimeZone vtimezone, Calendar endCal, String subject, String location,
      String description, String hostEmail) {
    net.fortuna.ical4j.model.DateTime startDt = new net.fortuna.ical4j.model.DateTime(startCal.getTime());
    startDt.setTimeZone(new TimeZone(vtimezone));
    net.fortuna.ical4j.model.DateTime endDt = new net.fortuna.ical4j.model.DateTime(endCal.getTime());
    endDt.setTimeZone(new TimeZone(vtimezone));

    VEvent meeting = new VEvent(startDt, endDt, subject);

    meeting.getProperties().add(new Location(location));
    meeting.getProperties().add(new Description());
    meeting.getProperties().add((item.getUid() != null) ? new Uid(item.getUid()) : new Uid(UUID.randomUUID().toString()));
    meeting.getProperties().add(new Sequence((item.getSequence() != null) ? item.getSequence() : 0));
    if (item.isCancelled()) {
      meeting.getProperties().add(Status.VEVENT_CANCELLED);
    }

    try {
      meeting.getProperty(Property.DESCRIPTION).setValue(description);
    } catch (IOException e) {
      logger.error("An error occurred", e);
    } catch (URISyntaxException e) {
      logger.error("An error occurred", e);
    } catch (ParseException e) {
      logger.error("An error occurred", e);
    }

    try {
      meeting.getProperties().add(new Organizer("MAILTO:" + hostEmail));
    } catch (URISyntaxException e) {
      logger.error("An error occurred", e);
    }

    for (String attendee : item.getAttendees()) {
      Attendee dev1 = new Attendee(URI.create("MAILTO:" + attendee));
      dev1.getParameters().add(Role.REQ_PARTICIPANT);
      dev1.getParameters().add(new Cn("Dev"));
      dev1.getParameters().add(Rsvp.TRUE);
      dev1.getParameters().add(new PartStat("NEED-ACTION"));
      meeting.getProperties().add(dev1);
    }
    return meeting;
  }

  public VTimeZone getVTimeZone() {
    VTimeZone vtimezone = new VTimeZone();
    vtimezone.getProperties().add(new TzId("W. Central Africa Standard Time"));
    DtStart refDate = null;
    try {
      refDate = new DtStart("16010101T000000");
    } catch (ParseException e) {
      logger.error("An error occurred", e);
    }
    TzOffsetFrom tzOffsetFrom = new TzOffsetFrom("+0100");
    TzOffsetTo tzOffsetTo = new TzOffsetTo("+0100");

    Standard standard = new Standard();
    standard.getProperties().add(refDate);
    standard.getProperties().add(tzOffsetFrom);
    standard.getProperties().add(tzOffsetTo);
    vtimezone.getObservances().add(standard);

    Daylight dayLight = new Daylight();
    dayLight.getProperties().add(refDate);
    dayLight.getProperties().add(tzOffsetFrom);
    dayLight.getProperties().add(tzOffsetTo);
    vtimezone.getObservances().add(dayLight);
    return vtimezone;
  }

  @Override
  public MailTask sendMailFromClass(Mail mail, String calledClass) {
    MailTask mailTask = mailTaskService.createTaskWithCalledClass(mail, calledClass);
    MailObject mailObject = mailTask.getMailObject();
    mailObject.setMailFrom(REAL_MAIL_SENDER);
    mailTask.setMailObject(mailObject);
    return send(mail, mailTask);
  }

  @Override
  public List<MailTask> sendMailFromClassToMany(String[] addresses, Mail mail, String calledClass) {
    List<MailTask> mailTasks = new ArrayList<>();
    for (String mailAddress : addresses) {
      mail.setMailTo(mailAddress);
      mailTasks.add(this.sendMailFromClass(mail, calledClass));
    }
    return mailTasks;
  }

  @Override
  public List<MailTask> sendContactMailFromClassToMany(
      String[] addresses, Mail mail, String calledClass) {
    List<MailTask> mailTasks = new ArrayList<>();
    for (String mailAddress : addresses) {
      mail.setMailTo(mailAddress);
      mailTasks.add(this.sendContactMailFromClass(mail, calledClass));
    }
    return mailTasks;
  }

  private void SendNotificationToUser(MailTask mailTask) {
    Notification notification = new Notification();
    notification.setUser(sessionBean.getUser());
    notification.setDate(new Date());
    notification.setStatus(NotificationStatusEnum.ERROR);
    notification.setTitle("Email not Sent to " + mailTask.getMailObject().getMailTo());
    notification.setDescription("please verify your mail");
    mailTask.getMailReporter().setQuartzStatus(QuartzStatusEnum.NOT_SENT);
    notificationService.persistThenPush(notification, mailNotification);
  }
}
