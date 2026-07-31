package com.africinvest.utils.mailing;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

@Service
public class MailSenderUtils {

  private static final String sender = "NO REPLY";

  @Autowired
  private MailSender mailSender;

  public void SendMail(String toAddress, String subject, String msgBody) {
    SimpleMailMessage mail = new SimpleMailMessage();
    mail.setFrom(sender);
    mail.setTo(toAddress);
    mail.setSubject(subject);
    mail.setText(msgBody);
    mailSender.send(mail);
  }

  public SimpleMailMessage ConstructMail(String toAddress, String subject, String msgBody) {
    SimpleMailMessage mail = new SimpleMailMessage();
    mail.setFrom(sender);
    mail.setTo(toAddress);
    mail.setSubject(subject);
    mail.setText(msgBody);
    return mail;
  }

}
