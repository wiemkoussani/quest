package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AlertAssignee;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.parameter.Parameter;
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
public class Alert implements MergeMailingTagReplacement {

  @OneToMany(targetEntity = AlertAssignee.class, cascade = {CascadeType.REMOVE})
  List<AlertAssignee> assignees = new ArrayList<>();
  @ManyToOne
  private Company company;
  @Column(columnDefinition = "TEXT")
  private String description;
  @Column
  private Date endDate;
  @ManyToOne
  private Fund fund;
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "ALERT_RELATEDTO", joinColumns = @JoinColumn(name = "ALERT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "RELATEDTO_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntity> relatedTo = new HashSet<>();
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Integer reminderBefore;

  @Column
  private Date startDate;

  @ManyToOne
  private Parameter type;

  @Column
  private String calendarEventUID;

  @Column
  private Integer calendarEventSequence = 0;

  // to be deleted after success migration
  @Column
  private Date migrationDate;

  @Deprecated
  public Company getCompany() {
    return company;
  }

  @Deprecated
  public void setCompany(Company company) {
    this.company = company;
  }


  @Deprecated
  public Fund getFund() {
    return fund;
  }

  @Deprecated
  public void setFund(Fund fund) {
    this.fund = fund;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("alertType")) {
      return type.getValue();
    }
    if (mergeTag.getTagName().equals("relatedTo")) {
      List<String> names =
          relatedTo.stream().map(ae -> ae.getSummary().getName()).toList();
      String result =
          names.stream().reduce("", (partialString, element) -> partialString + ", " + element);
      return result.substring(1);
    }
    if (mergeTag.getTagName().equals("startDate")) {
      return new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(startDate);
    }
    if (mergeTag.getTagName().equals("endDate")) {
      return new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(endDate);
    }
    if (mergeTag.getTagName().equals("description")) {
      return description != null ? description : "";
    }
    return "";
  }
}
