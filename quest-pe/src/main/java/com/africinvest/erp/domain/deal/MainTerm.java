package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
public class MainTerm {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String value;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @ManyToOne(fetch = FetchType.LAZY)
  @NotAudited
  private DealOpportunity dealOpportunity;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter mainTermParameter;
}
