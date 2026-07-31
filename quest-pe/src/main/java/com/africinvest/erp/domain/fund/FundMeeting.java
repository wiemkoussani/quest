package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class FundMeeting implements MergeMailingTagReplacement {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Date meetingDate;

  private String description;

  private Date creationDate;

  @ManyToOne
  private Fund fund;

  @ManyToOne
  private Parameter type;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FUND_MEETING_RELATEDTO", joinColumns = @JoinColumn(name = "FUND_MEETING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MANAGEMENTMEETING_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> relatedTo;

  @OneToMany(targetEntity = Document.class)
  private List<Document> documents;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "FUND_MEETING_AE_SUMMARY", joinColumns = @JoinColumn(name = "FUND_MEETING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AE_SUMMARY_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> participants;

  private boolean sendInvitation = false;

  public FundMeeting() {
    this.documents = new ArrayList<Document>();
    this.relatedTo = new ArrayList<AfricinvestEntity>();
    this.participants = new ArrayList<AfricinvestEntitySummary>();
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("meetingType")) {
      return type.getValue();
    }
    if (mergeTag.getTagName().equals("locations")) {
      return "-";
    }
    if (mergeTag.getTagName().equals("relatedTo")) {
      String relatedTo = "";
      if (this.relatedTo != null && this.relatedTo.size() > 0) {
        for (AfricinvestEntity africinvestEntity : this.relatedTo) {
          relatedTo += africinvestEntity.getSummary().getName() + ", ";
        }
      } else {
        relatedTo = "-";
      }
      return relatedTo;
    }
    if (mergeTag.getTagName().equals("funds")) {
      return fund != null ? fund.getName() : "-";
    }
    if (mergeTag.getTagName().equals("meetingDate")) {
      return meetingDate != null ? new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(meetingDate) : "-";
    }
    return "";
  }
}
