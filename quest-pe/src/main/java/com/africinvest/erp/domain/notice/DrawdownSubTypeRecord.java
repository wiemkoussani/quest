package com.africinvest.erp.domain.notice;

import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.investor.Investor;
import java.util.Date;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DrawdownSubTypeRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double amount;

  @Column
  private Double amountPercentage;

  @Column
  private Date date;

  @Column
  private boolean checked;

  @Column
  private boolean recallable;

  @ManyToOne
  private DrawdownSubType drawdownSubType;

  @ManyToOne
  private Investor investor;

  @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE, CascadeType.MERGE,
      CascadeType.REFRESH})
  @JoinColumn(name = "fundCashflow_id")
  private CapitalCallAndDist fundCashflow;
}
