package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.MeetingCategory;
import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Meeting {

  @OneToMany
  @JoinTable(
      name = "meeting_attachment",
      joinColumns = @JoinColumn(name = "meeting_id"),
      inverseJoinColumns = @JoinColumn(name = "attachment_id")
  )
  private List<Document> attachments = new ArrayList<Document>();

  @ManyToOne
  private Company company;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date meetingDate;

  @Column
  private String subject;

  @ManyToOne
  private Parameter type;

  @ManyToOne
  private MeetingCategory meetingCategory;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "MEETING_AE_SUMMARY", joinColumns = @JoinColumn(name = "MEETING_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AE_SUMMARY_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> participants;

  private boolean sendInvitation = false;

}
