package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Getter
@Setter
public class ChatEntity implements MergeMailingTagReplacement {

  @OneToMany(fetch = FetchType.LAZY)
  private List<Document> attachment;

  @Column(columnDefinition = "TEXT")
  private String body;

  @Column
  private Date creationDate;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ElementCollection(fetch = FetchType.LAZY)
  private List<String> mails;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "CHAT_RECEIVERS", joinColumns = @JoinColumn(name = "CHAT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "RECEIVER_ID", referencedColumnName = "id"))
  private List<AIUser> receivers;

  @ManyToMany
  @JoinTable(name = "CHAT_RELATEDTO", joinColumns = @JoinColumn(name = "CHAT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> relatedTo;

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser sender;

  @Column
  private String subject;

  public ChatEntity() {
    this.attachment = new ArrayList<Document>();
    this.receivers = new ArrayList<AIUser>();
    this.relatedTo = new HashSet<AfricinvestEntitySummary>();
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
