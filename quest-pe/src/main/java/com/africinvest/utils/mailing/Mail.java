package com.africinvest.utils.mailing;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;

public class Mail {

  @Value("${smtp.realmailsender}")
  private static String sender;

  private String mailFrom;

  private String mailTo;

  private String[] mailCc;

  private String[] mailBcc;

  private String mailSubject;

  private String mailContent;

  private String templateName;

  private String contentType;

  private File attachementFile;

  private List<File> attachements;

  public Mail() {
    contentType = "text/html; charset=utf-8";
    mailFrom = sender;
    mailCc = new String[]{};
    attachements = new ArrayList<File>();
  }

  public String getMailFrom() {
    return mailFrom;
  }

  public void setMailFrom(String mailFrom) {
    this.mailFrom = mailFrom;
  }

  public String getMailTo() {
    return mailTo;
  }

  public void setMailTo(String mailTo) {
    this.mailTo = mailTo;
  }

  public String[] getMailCc() {
    return mailCc;
  }

  public void setMailCc(String[] mailCc) {
    this.mailCc = mailCc;
  }

  public String[] getMailBcc() {
    return mailBcc;
  }

  public void setMailBcc(String[] mailBcc) {
    this.mailBcc = mailBcc;
  }

  public String getMailSubject() {
    return mailSubject;
  }

  public void setMailSubject(String mailSubject) {
    this.mailSubject = mailSubject;
  }

  public String getMailContent() {
    return mailContent;
  }

  public void setMailContent(String mailContent) {
    this.mailContent = mailContent;
  }

  public String getTemplateName() {
    return templateName;
  }

  public void setTemplateName(String templateName) {
    this.templateName = templateName;
  }

  public String getContentType() {
    return contentType;
  }

  public void setContentType(String contentType) {
    this.contentType = contentType;
  }

  public File getAttachementFile() {
    return attachementFile;
  }

  public void setAttachementFile(File attachementFile) {
    this.attachementFile = attachementFile;
  }

  public List<File> getAttachements() {
    return attachements;
  }

  public void setAttachements(List<File> attachements) {
    this.attachements = attachements;
  }
}
