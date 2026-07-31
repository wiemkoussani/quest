package com.africinvest.erp.domain.quartzMail;

import jakarta.persistence.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class MailObject {

  private static String sender;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String mailFrom;

  private String mailTo;

  @ElementCollection(fetch = FetchType.LAZY)
  private List<String> mailCc;

  @ElementCollection(fetch = FetchType.LAZY)
  private List<String> mailBcc;

  private String mailSubject;

  @Column(columnDefinition = "TEXT")
  private String mailContent;

  private String templateName;

  private String contentType;

  private File attachementFile;

  @ElementCollection(fetch = FetchType.LAZY)
  private List<File> attachements;

  private String trackingId;

  public MailObject() {
    mailCc = new ArrayList<>();
    mailBcc = new ArrayList<>();
    attachements = new ArrayList<>();
  }
}
