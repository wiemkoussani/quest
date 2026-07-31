package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.Vehicle;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.FundShareholdingTypeEnum;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.Date;

@Audited
@Entity
@Getter
@Setter
public class FundShareholding {

  @Column
  private Date creationDate;

  @Column
  private Date closingDate;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter closingType;

  @Column
  private double commitment;

  @ManyToOne(fetch = FetchType.LAZY)
  private Fund fund;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Investor investor;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Vehicle investorVehicle;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private FundShareholdingTypeEnum fundShareholdingType;

  public Double getCommitment() {
    return commitment;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof FundShareholding shareholding) {
      return shareholding.getId().equals(this.getId());
    } else {
      return false;
    }
  }

}
