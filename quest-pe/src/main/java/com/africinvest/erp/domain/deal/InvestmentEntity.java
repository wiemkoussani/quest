package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.utils.annotations.FollowsRule;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class InvestmentEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @RuleField()
  @FollowsRule
  @ManyToOne(fetch = FetchType.LAZY)
  private Fund investmentEntity;

  @RuleField
  @Column
  private Double potentialFollowOnInvestment;

  @RuleField(name = "Ticket Size")
  @Column
  private Double investmentSize;

  @Column
  private Double investmentSizeLcy;

  @Column
  private Double initialTicket;

  @Column
  private Double initialTicketLcy;
}
