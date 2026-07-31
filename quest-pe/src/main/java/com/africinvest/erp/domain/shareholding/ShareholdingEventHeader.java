package com.africinvest.erp.domain.shareholding;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class ShareholdingEventHeader {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AfricinvestEntitySummary transferFrom;

  @ManyToOne
  private AfricinvestEntitySummary transferTo;

  @Column
  private Double transferAmount;

  @Column
  private Double splitCoefficient;

  @Column
  private Double conversionPrice;

  @Column
  private Double sharesIssued;

  @OneToMany(mappedBy = "header")
  private List<ShareholdingSimpleParameter> shareholdingSimpleParameters;

  @OneToMany(mappedBy = "header")
  private List<ShareholdingCapitalIncreaseParameter> shareholdingCapitalIncreaseParameters;

  public ShareholdingEventHeader() {
    this.shareholdingSimpleParameters = new ArrayList<>();
    this.shareholdingCapitalIncreaseParameters = new ArrayList<>();
  }
}
