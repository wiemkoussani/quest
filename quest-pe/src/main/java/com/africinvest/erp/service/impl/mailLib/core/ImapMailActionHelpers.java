package com.africinvest.erp.service.impl.mailLib.core;

import com.africinvest.utils.mailing.Mail;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import java.io.IOException;
import org.eclipse.angus.mail.imap.IMAPNestedMessage;

public class ImapMailActionHelpers {

  public static final int TRACKING_ID_OFFSET = 103;
  public static final int MESSAGE_BODY_PART_INDEX = 2;

  public static Multipart convertMessageToMultipart(Message msg)
      throws MessagingException, IOException {
    return (Multipart) msg.getContent();
  }

  public static IMAPNestedMessage extractBouncedMail(Multipart message)
      throws MessagingException, IOException {
    return (IMAPNestedMessage) message.getBodyPart(MESSAGE_BODY_PART_INDEX).getContent();
  }

  public static boolean areMailsEquals(Mail mailToVerify, IMAPNestedMessage mailBounced)
      throws MessagingException, IOException {

    String bouncedMailContent = extractContentFromBouncedMail(mailBounced);
    int trackingIdPos = mailToVerify.getMailContent().length() - TRACKING_ID_OFFSET;
    String mailContent = mailToVerify.getMailContent().substring(trackingIdPos);
    return bouncedMailContent
        .trim()
        .replace("\r", "")
        .contains(mailContent.trim().replace("\r", ""));
  }

  private static String extractContentFromBouncedMail(IMAPNestedMessage mailBounced)
      throws MessagingException, IOException {
    try {
      Multipart msg = (Multipart) mailBounced.getContent();
      return msg.getBodyPart(0).getContent().toString();
    } catch (Exception e) {
      return mailBounced.getContent().toString();
    }
  }
}
