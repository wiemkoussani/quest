package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@RuleEntity(show = false)
@Getter
@Setter
public class IcApproval {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter instrumentType;

  @RuleField(entityName = "value", name = "name")
  @ManyToOne(fetch = FetchType.LAZY)
  private ICApprovalInstrumentType icApprovalInstrumentType;

  @RuleField
  @Column
  private Double lcyValue;

  @RuleField
  @Column
  private Double fcyValue;

  @Column(columnDefinition = "boolean default true")

  private boolean coIcApproval;

  @ManyToOne
  private Fund fund;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @ManyToOne(fetch = FetchType.LAZY)
  @NotAudited
  private DealOpportunity dealOpportunity;

  @OneToMany(targetEntity = SubIcApproval.class, mappedBy = "icApprovalInstrumentType", cascade = CascadeType.ALL)
  private Set<SubIcApproval> subIcApprovals = new HashSet<SubIcApproval>();

  public IcApproval() {
  }
}
