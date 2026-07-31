package com.africinvest.erp.service.impl.mailLib.imap_servers.ovh;

import static com.africinvest.erp.config.QuartzConstants.MAX_RETRY;
import static com.africinvest.erp.config.QuartzConstants.repatIntervalWithMilliSeconds;
import static com.africinvest.erp.service.impl.mailLib.core.ImapMailActionHelpers.areMailsEquals;
import static com.africinvest.erp.service.impl.mailLib.core.ImapMailActionHelpers.convertMessageToMultipart;
import static com.africinvest.erp.service.impl.mailLib.core.ImapMailActionHelpers.extractBouncedMail;

import com.africinvest.erp.config.imapServerConfig.GenericImapMailServerConfig;
import com.africinvest.erp.exception.InvalidImapConnexion;
import com.africinvest.erp.service.impl.mailLib.core.UserCredentials;
import com.africinvest.utils.constants.TimeConstants;
import com.africinvest.utils.mailing.GenericMailUtil;
import com.africinvest.utils.mailing.Mail;
import jakarta.mail.*;
import jakarta.mail.search.*;
import java.io.IOException;
import java.util.Optional;
import java.util.Properties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.eclipse.angus.mail.imap.IMAPNestedMessage;
import org.joda.time.DateTime;
import org.joda.time.LocalDate;

@SuppressWarnings("unused")
@Setter
@Getter
@AllArgsConstructor
public class OvhImapMailUtil extends GenericMailUtil {

  public static final String INVALID_MESSAGE = "you should verify your credential";
  private GenericImapMailServerConfig imapMailServerConfig;
  private UserCredentials userCredentials;

  @Override
  public Optional<Store> connect() {
    Properties properties = System.getProperties();
    Session session = Session.getDefaultInstance(properties);
    session.setDebug(false);
    try {
      Store store = session.getStore(imapMailServerConfig.getPROTOCOL());
      store.connect(
          imapMailServerConfig.getHOST(),
          imapMailServerConfig.getPORT(),
          userCredentials.getMailAddress(),
          userCredentials.getPassword());
      return Optional.of(store);
    } catch (MessagingException ex) {
      return Optional.empty();
    }
  }

  /**
   * TODO found undelivered Mail With date
   *
   * @return
   * @throws MessagingException
   */
  public Message[] getUndeliveredMails(Store store) throws MessagingException {
    LocalDate actualDate = new LocalDate();
    int oneHourInMilliSecond = Math.toIntExact(TimeConstants.HOUR);
    DateTime startDateTime =
        actualDate
            .toDateTimeAtStartOfDay()
            .minusMillis(MAX_RETRY * repatIntervalWithMilliSeconds + oneHourInMilliSecond);
    Folder sentFolder = store.getFolder("INBOX");
    store.getDefaultFolder().list("*");
    SearchTerm startDateTerm = new ReceivedDateTerm(ComparisonTerm.GE, startDateTime.toDate());
    SearchTerm subjectTerm = new SubjectTerm("Undelivered Mail Returned to Sender");
    SearchTerm searchTerm = new AndTerm(subjectTerm, startDateTerm);
    sentFolder.open(Folder.READ_WRITE);
    return sentFolder.search(searchTerm);
  }

  public Store getStoreFromConnexion() {
    return connect().orElseThrow(() -> new InvalidImapConnexion(INVALID_MESSAGE));
  }

  @Override
  /** TODO implement new logic for mailEquals, close the store,search with date */
  public boolean isMailBounced(Mail mailToVerify) throws MessagingException, IOException {
    Store store = getStoreFromConnexion();
    Message[] undeliveredMails = getUndeliveredMails(store);
    for (Message undeliveredMail : undeliveredMails) {
      Multipart multipartMail = convertMessageToMultipart(undeliveredMail);
      IMAPNestedMessage mailBounced = extractBouncedMail(multipartMail);
      if (areMailsEquals(mailToVerify, mailBounced)) {
        store.close();
        return true;
      }
    }
    store.close();
    return false;
  }
}
