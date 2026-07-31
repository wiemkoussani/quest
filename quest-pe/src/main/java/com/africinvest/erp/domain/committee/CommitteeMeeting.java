package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import com.africinvest.utils.annotations.TypeIs;
import java.util.*;
import java.util.stream.Collectors;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@RuleEntity
@Entity
@Audited
@Getter
@Setter
public class CommitteeMeeting implements OwnedEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @RuleField(parameterTypes = {ParameterTypeEnum.COMMITTEE_MEMBER_TYPE})
  @ManyToOne
  private Parameter committeeMemberType;

  @Column
  private Date date;

  @Column
  private String agenda;

  @ManyToOne
  private Location location;

  @ManyToOne
  private Parameter committeeLocation;

  /**
   * deprecated(to be deleted)
   **/
	/*@ManyToMany(targetEntity = AIUser.class)
	@JoinTable(name = "COMMITTEE_PARTICIPANTS", joinColumns = @JoinColumn(name = "COMMITTEE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PARTICIPANT_ID", referencedColumnName = "id"))
	private List<AIUser> participants;*/

  @OneToMany(targetEntity = CommitteeParticipant.class, mappedBy = "committee")
  private List<CommitteeParticipant> committeeParticipants = new ArrayList<>();

  //Agenda
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(name = "COMMITTEE_TOPICS", joinColumns = @JoinColumn(name = "COMMITTEE_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "TOPIC_ID", referencedColumnName = "id"))
  private Set<CommitteeTopic> topics = new HashSet<>();

  @OneToMany
  private List<Document> documents;

  @ManyToOne
  private CommitteeMembership committeeMembership;

  @OneToMany(mappedBy = "committee")
  private List<CommitteeFollowUp> followUps;

  @OneToMany(mappedBy = "committee")
  private List<Signature> signatures;

  @OneToMany(mappedBy = "committee")
  private List<PresenceForm> presenceForms;

  @ManyToOne
  private Deal deal;

  @ManyToOne
  private AfricinvestEntitySummary company;

  @RuleField(entityTypes = {Fund.class})
  @TypeIs(classes = Fund.class)
  @ManyToOne
  private AfricinvestEntitySummary fund;

  @Column
  private boolean auditField = false;

  @Column
  private String teamsLink;

  public CommitteeMeeting() {
    this.documents = new ArrayList<Document>();
    this.followUps = new ArrayList<CommitteeFollowUp>();
    this.signatures = new ArrayList<Signature>();
    this.presenceForms = new ArrayList<PresenceForm>();
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> ownersIds = new HashSet<>();
    ownersIds.addAll(signatures.stream().map(Signature::getPermanentMember).collect(Collectors.toSet()));
    return ownersIds;
  }
}
