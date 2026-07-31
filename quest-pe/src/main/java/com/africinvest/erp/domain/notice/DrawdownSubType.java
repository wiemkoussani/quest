package com.africinvest.erp.domain.notice;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.InvestorCashflowType;
import com.africinvest.erp.enumerations.AllocationTypeEnum;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DrawdownSubType {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @Column
  private Double amount;

  @Column
  private Date date;

  @Column
  private int orderInDrawdown;

  @ManyToOne
  private Drawdown drawdown;

  @ManyToOne
  private Company company;

  @ManyToOne
  private InvestorCashflowType investorCashflowType;

  @OneToMany(targetEntity = DrawdownSubTypeRecord.class, mappedBy = "drawdownSubType", cascade = {
      CascadeType.REMOVE}, fetch = FetchType.LAZY)
  private Set<DrawdownSubTypeRecord> records = new HashSet<>();

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private AllocationTypeEnum allocationType;
}
