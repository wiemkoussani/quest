package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class CapTable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String name;

  @ManyToOne(fetch = FetchType.LAZY)
  private Capitalization capitalization;

  @OneToMany(mappedBy = "capTable")
  private List<Shareholder> shareholders;

  @OneToMany(mappedBy = "capTable")
  private List<ShareholdingEvent> shareholdingEvents;

  public CapTable(Capitalization capitalization) {
    this.capitalization = capitalization;
    this.shareholders = new ArrayList<>();
    this.shareholdingEvents = new ArrayList<>();
  }

  public CapTable() {
    this.shareholders = new ArrayList<>();
    this.shareholdingEvents = new ArrayList<>();
  }
}
