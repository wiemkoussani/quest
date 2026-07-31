package com.africinvest.erp.domain.crm;

import com.africinvest.erp.domain.ExternalEvent.ExternalEvent;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.thirdParty.ExternalCalendar;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import com.africinvest.utils.annotations.TypeIs;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;


@Entity
@Audited
@Getter
@Setter
@RuleEntity
public class Activity implements OwnedEntity {

  @ManyToOne
  private Company company;

  @Column
  private Date creationDate;

  @Column(columnDefinition = "boolean default false")
  private boolean disabled;

  @OneToMany
  private List<Document> documents;

  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "EXTERNAL_PARTICIPANTS", joinColumns = @JoinColumn(name = "ACTIVITY_ID",
      referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PARTICIPANT_ID",
      referencedColumnName = "id"))
  private List<Contact> extParticipants;

  @ManyToOne()
  private Mission mission;

  @Column(columnDefinition = "boolean default false")
  private Boolean fundRaising;


  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntitySummary introducer;

  @RuleField
  @TypeIs(classes = {AIUser.class})
  @ManyToMany
  @JoinTable(name = "INTERNAL_PARTICIPANTS", joinColumns = @JoinColumn(name = "ACTIVITY_ID",
      referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PARTICIPANT_ID",
      referencedColumnName = "id"))
  private List<AIUser> intParticipants;

  @Column
  private Date introducedDate;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @RuleField
  @ManyToMany
  @JoinTable(name = "ACTIVITIES_RELATEDTO", joinColumns = @JoinColumn(name = "ACTIVITY_ID",
      referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID",
      referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> relatedTo;

  @Column
  private String subject;

  @ManyToOne
  private Parameter type;

  private boolean sendInvitation = false;

  @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
  private ExternalEvent externalEvent;

  @Column(columnDefinition = "boolean default false")
  private boolean multipleDays;

  @Column
  private Date introducedTime;

  @Column
  private Date concludedDate;

  @Column
  private Date concludedTime;

  @Column(columnDefinition = "boolean default false")
  private boolean physicalActivity;

  @Column
  private String typeRelatedLink;

  @Column(columnDefinition = "boolean default false")
  private boolean relatedToExternalCalendar;

  @OneToOne
  @JoinColumn(name = "external_calendar_id", referencedColumnName = "id")
  @NotAudited
  private ExternalCalendar externalCalendar;


  public Activity() {
    this.documents = new ArrayList<Document>();
    this.extParticipants = new ArrayList<Contact>();
    this.intParticipants = new ArrayList<AIUser>();
    this.relatedTo = new HashSet<AfricinvestEntitySummary>();
    this.fundRaising = false;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Activity activity) {
      if (activity.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }

  public void setDocuments(List<Document> documents) {
    this.documents = new ArrayList<>(documents);
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return intParticipants.stream().collect(Collectors.toSet());
  }
}
