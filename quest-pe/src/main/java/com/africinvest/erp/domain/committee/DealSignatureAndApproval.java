package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.deal.Deal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

@Entity
@Data
@Audited
@NoArgsConstructor
@AllArgsConstructor
public class DealSignatureAndApproval {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Boolean signature;
  private Boolean approval;
  @OneToOne
  private Deal deal;

  public DealSignatureAndApproval(Boolean signature, Boolean approval, Deal deal) {
    this.signature = signature;
    this.approval = approval;
    this.deal = deal;
  }
}
