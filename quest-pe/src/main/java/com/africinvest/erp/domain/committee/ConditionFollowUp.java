package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.envers.Audited;


@Getter
@Setter
@Entity
@Audited
@Table(name = "cd_follow_up")
public class ConditionFollowUp {

  @Id
  @GeneratedValue(generator = "increment")
  @GenericGenerator(name = "increment", strategy = "increment")
  private Long id;

  @Column
  private String conditionName;

  @Column
  private String comment;


  @ManyToOne
  private Parameter status;
  @ManyToOne
  private CommitteeFollowUp committeeFollowUp;

  @ManyToOne
  private CommitteeTopic committeeTopic;


  @ManyToMany
  @JoinTable(name = "CONDITION_FOLLOW_UP_AIUSER", joinColumns = @JoinColumn(name = "CONDITION_FOLLOW_UP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private List<AIUser> owners;

  public ConditionFollowUp() {
    this.owners = new ArrayList<>();
  }

}
