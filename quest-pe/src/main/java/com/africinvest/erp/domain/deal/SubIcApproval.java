package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class SubIcApproval {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter subInstrumentType;

  @Column
  private Double lcyValue;

  @Column
  private Double fcyValue;

  @Column(columnDefinition = "boolean default true")
  private boolean coIcApproval;

  @ManyToOne(fetch = FetchType.LAZY)
  private IcApproval icApprovalInstrumentType;
}
