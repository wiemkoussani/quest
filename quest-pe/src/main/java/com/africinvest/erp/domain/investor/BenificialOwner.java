package com.africinvest.erp.domain.investor;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class BenificialOwner {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private KYCInvestor kycInvestor;

  @ManyToOne
  private AfricinvestEntity name;

  @Column
  private Double owned;

  @Column
  private Boolean usPerson;
}
