package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity
public class CommitteeMember {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @RuleField(parameterTypes = {ParameterTypeEnum.COMMITTEE_MEMBER})
  @ManyToOne
  private Parameter committeeMemberShipParam;

  @OneToMany(targetEntity = CommitteMembership.class, mappedBy = "committeeMember")
  private List<CommitteMembership> committeMemberships;

  public CommitteeMember() {
    committeMemberships = new ArrayList<CommitteMembership>();
  }
}
