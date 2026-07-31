package com.africinvest.erp.domain.deal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Audited
@Getter
@Setter
public class FollowOnDeal extends Deal {

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal parentDeal;

  @Column
  private boolean approved;
}
