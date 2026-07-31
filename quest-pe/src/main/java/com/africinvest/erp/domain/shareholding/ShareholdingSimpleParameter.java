package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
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
public class ShareholdingSimpleParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntitySummary shareholderDetails;

  private Double amount;

  @ManyToOne(fetch = FetchType.LAZY)
  private ShareholdingEventHeader header;

}
