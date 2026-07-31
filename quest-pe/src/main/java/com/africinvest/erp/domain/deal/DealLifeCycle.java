package com.africinvest.erp.domain.deal;

import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class DealLifeCycle {

  @OneToOne(cascade = CascadeType.ALL)
  private DealStatus currentStatus;

  @OneToOne(orphanRemoval = true, cascade = CascadeType.ALL)
  private Deal deal;

  @ElementCollection(fetch = FetchType.LAZY)
  @MapKeyColumn(name = "name")
  @Column
  private Map<DealStatusEnum, Date> history;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public DealLifeCycle() {
    this.history = new HashMap<DealStatusEnum, Date>();
    this.currentStatus = new DealStatus();
  }

  public void setDefaultStaus() {
    this.currentStatus = new DealStatus();
    if (this.deal.getInvestmentTypeParameter().getInvestmentType()
        .equals(DealTypeEnum.FOLLOWONINV)) {
      currentStatus.setName(DealStatusEnum.SCREENING_COMMITTEE);
    } else {
      currentStatus.setName(DealStatusEnum.IDENTIFIED);
    }
  }


}
