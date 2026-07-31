package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity(show = false)
public class CoInvestor {

  @Column
  private Double amount;

  @ManyToOne
  private Currency currency;

  @ManyToOne
  private Company company;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "TEXT")
  private String instrument;

  @RuleField(entityTypes = {Company.class, Contact.class, Fund.class, Investor.class})
  @ManyToOne
  private AfricinvestEntity name;

  @Column
  private String sourcedBy;

  @Column(columnDefinition = "TEXT")
  private String reasonOfRejection;

  @Column
  private boolean invited;

  @Column
  private boolean made;

  @Column
  private boolean declined;

  @ManyToOne
  private Parameter instrumentParam;

}
