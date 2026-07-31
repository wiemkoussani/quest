package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Event implements MergeMailingTagReplacement {

  @OneToMany(targetEntity = Document.class)
  private List<Document> documents;

  @ManyToOne
  private Parameter eventType;

  @Column
  private Date endDate;

  @Column
  private String eventName;

  @ManyToMany(targetEntity = Country.class)
  @JoinTable(name = "EVENT_REGION", joinColumns = @JoinColumn(name = "EVENT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "REGION_ID", referencedColumnName = "id"))
  private List<Location> eventLocations;

  @ManyToMany(targetEntity = Fund.class)
  @JoinTable(name = "EVENT_FUND", joinColumns = @JoinColumn(name = "EVENT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "FUND_ID", referencedColumnName = "id"))
  private Set<Fund> funds;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date startDate;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "EVENT_INVESTOR", joinColumns = @JoinColumn(name = "EVENT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVEST_ENTITY_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> targetInvestors;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "EVENT_USER", joinColumns = @JoinColumn(name = "EVENT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "USER_ID", referencedColumnName = "id"))
  private List<AIUser> users;

  public Event() {
    this.documents = new ArrayList<Document>();
    this.eventLocations = new ArrayList<Location>();
    this.funds = new HashSet<Fund>();
    this.targetInvestors = new ArrayList<AfricinvestEntity>();
    this.users = new ArrayList<AIUser>();
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("eventType")) {
      return eventType.getValue();
    }
    if (mergeTag.getTagName().equals("eventName")) {
      return eventName;
    }
    if (mergeTag.getTagName().equals("location")) {
      String locations = "";
      if (eventLocations != null && eventLocations.size() > 0) {
        for (Location location : eventLocations) {
          locations += location.getGenericName() + ", ";
        }
      } else {
        locations = "-";
      }
      return locations;
    }
    if (mergeTag.getTagName().equals("relatedTo")) {
      String relatedTo = "";
      if (this.users != null && this.users.size() > 0) {
        for (AIUser user : this.users) {
          relatedTo += user.getFirstName() + " " + user.getLastName() + ", ";
        }
      } else {
        relatedTo = "-";
      }
      return relatedTo;
    }
    if (mergeTag.getTagName().equals("funds")) {
      String funds = "";
      if (this.funds != null && this.funds.size() > 0) {
        for (Fund fund : this.funds) {
          funds += fund.getName() + ", ";
        }
      } else {
        funds = "-";
      }
      return funds;
    }
    if (mergeTag.getTagName().equals("startDate")) {
      return startDate != null ? new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(startDate) : "-";
    }
    if (mergeTag.getTagName().equals("endDate")) {
      return endDate != null ? new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(endDate) : "-";
    }
    return "";
  }
}
