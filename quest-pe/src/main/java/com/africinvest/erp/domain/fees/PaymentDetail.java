package com.africinvest.erp.domain.fees;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;

@Entity
@Getter
@Setter
@Audited
public class PaymentDetail {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntity provider;

  private double amount;

}
