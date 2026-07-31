package com.africinvest.erp.service.impl.quartzMail;

import com.africinvest.erp.converters.mappers.MailMapper;
import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.repository.quartzMail.MailObjectRepository;
import com.africinvest.erp.service.quartzMail.IMailObjectService;
import com.africinvest.utils.mailing.Mail;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailObjectServiceImpl implements IMailObjectService {
  private final MailObjectRepository mailObjectRepository;
  private final MailMapper mailMapper;

  @Value("${application.mailTrackerUrl}")
  private String urlRoot;

  public MailObject saveMailObjectIfNotSaved(Mail mail) {
    MailObject mailObjetToVerify = mailMapper.MailToMailObject(mail);
    MailObject mailObjectIntoDatabase =
        mailObjectRepository.findByMailContent(mailObjetToVerify.getMailContent());
    boolean isMailExist = mailObjectIntoDatabase != null;
    return isMailExist ? mailObjectIntoDatabase : saveMailWithTrackingId(mail);
  }

  private String addTrackingPixelToBody(MailObject mailObject, String trackingId) {
    String trackingPixelUrl = urlRoot + "/v2/track/" + trackingId + "/pixel";
    return mailObject.getMailContent() + "<img src=\"" + trackingPixelUrl + "\" alt=\"\" />";
  }

  private MailObject saveMailWithTrackingId(Mail mail) {
    MailObject mailObjet = mailMapper.MailToMailObject(mail);
    String trackingId = UUID.randomUUID().toString();
    mailObjet.setTrackingId(trackingId);
    mailObjet.setMailContent(addTrackingPixelToBody(mailObjet, trackingId));
    return mailObjectRepository.save(mailObjet);
  }
}
