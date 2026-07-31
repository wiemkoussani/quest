package com.africinvest.erp.domain.quartzMail;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.service.quartzMail.IMailReceiver;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.Any;
import org.hibernate.annotations.AnyDiscriminator;
import org.hibernate.annotations.AnyDiscriminatorValue;
import org.hibernate.annotations.AnyKeyJavaClass;

@Entity
@Table(
    name = "mail_receiver",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"receiver_id", "receiver_type"})})
public class MailReceiver {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Any
  @AnyDiscriminator(DiscriminatorType.STRING)
  @AnyDiscriminatorValue(discriminator = "COMPANY_PORTAL", entity = CompanyPortalUser.class)
  @AnyDiscriminatorValue(discriminator = "INVESTOR_PORTAL", entity = InvestorPortalUser.class)
  @AnyDiscriminatorValue(discriminator = "AI_USER", entity = AIUser.class)
  @AnyDiscriminatorValue(discriminator = "CONTACT", entity = Contact.class)
  @AnyKeyJavaClass(Long.class)
  @Column(name = "receiver_type")
  @JoinColumn(name = "receiver_id")
  private Object mailReceiver;

  @OneToMany(fetch = FetchType.LAZY)
  private List<MailObject> mailObjects = new ArrayList<>();

  public MailReceiver(IMailReceiver mailReceiver) {
    this.mailReceiver = mailReceiver;
  }

  public MailReceiver() {
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public List<MailObject> getMailObjects() {
    return mailObjects;
  }

  public void setMailObjects(List<MailObject> mailObjects) {
    this.mailObjects = mailObjects;
  }

  public IMailReceiver getMailReceiver() {
    return (IMailReceiver) mailReceiver;
  }

  public void setMailReceiver(IMailReceiver receiver) {
    this.mailReceiver = receiver;
  }
}