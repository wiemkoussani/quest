package com.africinvest.erp.domain.mailing;

import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(
    name = "MailTemplate",
    uniqueConstraints = {@UniqueConstraint(columnNames = {"relatedTo", "relatedEvent"})})
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MailTemplate {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String name;
  @Lob
  @Column(name = "json_data", nullable = false)
  private String jsonData;
  @Lob
  @Column(name = "html_data")
  private String htmlData;
  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "created_at", updatable = false)
  private Date creationDate = new Date();
  @Column(name = "is_gallery", columnDefinition = "boolean default false")
  private Boolean isGallery;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MailingTemplateRelatedToEnum relatedTo;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MailTemplateRelatedEventEnum relatedEvent;

  @ManyToMany(targetEntity = MailingMergeTags.class)
  @JoinTable(name = "MAIL_TEMPLATE_MERGE_TAGS_RELATED", joinColumns = @JoinColumn(name = "MAIL_TEMPLATE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MERGE_TAG_ID", referencedColumnName = "id"))
  private List<MailingMergeTags> mergeTags = new ArrayList<>();

  public MailTemplate(String name, String jsonData, String htmlData, Date creationDate) {
    this.name = name;
    this.jsonData = jsonData;
    this.htmlData = htmlData;
    this.creationDate = creationDate;
  }

  public MailTemplate(String name, String jsonData, String htmlData) {
    this.name = name;
    this.jsonData = jsonData;
    this.htmlData = htmlData;
  }

  public MailTemplate(String name, String jsonData, Boolean isGallery) {
    this.name = name;
    this.jsonData = jsonData;
    this.isGallery = isGallery;
  }


  public MailTemplate(String name, String jsonData, String htmlData, Date creationDate, Boolean isGallery,
      MailingTemplateRelatedToEnum relatedTo, MailTemplateRelatedEventEnum relatedEvent, List<MailingMergeTags> mergeTags) {
    this.name = name;
    this.jsonData = jsonData;
    this.htmlData = htmlData;
    this.creationDate = creationDate;
    this.isGallery = isGallery;
    this.relatedTo = relatedTo;
    this.relatedEvent = relatedEvent;
    this.mergeTags = mergeTags;
  }

  public Date getCreationDate() {
    if (creationDate != null) {
      return creationDate;
    }
    throw new NullPointerException("Creation date is null");
  }

}
