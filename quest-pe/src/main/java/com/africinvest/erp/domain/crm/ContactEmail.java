package com.africinvest.erp.domain.crm;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ContactEmail implements MergeMailingTagReplacement {

  @OneToMany(fetch = FetchType.LAZY)
  private List<Document> attachment;

  @Column(columnDefinition = "TEXT")
  private String body;

  @ManyToOne(fetch = FetchType.LAZY)
  private Contact contact;

  @Column
  private Date creationDate;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ElementCollection(fetch = FetchType.LAZY)
  private List<String> mails;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser sender;

  @Column
  private String subject;

  public ContactEmail() {
    this.attachment = new ArrayList<Document>();
    this.mails = new ArrayList<String>();
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if(mergeTag.getTagName().equals("subject")) {
      return subject != null ? subject : "";
    }
    if(mergeTag.getTagName().equals("body")) {
      return body != null ? body : "";
    }
    return "";
  }
}
