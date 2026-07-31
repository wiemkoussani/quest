package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.dto.parameter.ForexDto;
import com.africinvest.erp.dto.parameter.RatesDto;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "Forex")
@Audited
@Getter
@Setter
public class Forex {

  private static Comparator<RatesDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;
  @Column
  private Integer sortRank;
  @ManyToOne
  @JoinColumn(name = "currency_id")
  private Currency currency;
  @Column(name = "date")
  private Date date;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @OneToMany(targetEntity = Rates.class, mappedBy = "forex")
  private List<Rates> rates;

  public Forex() {
    this.rates = new ArrayList<Rates>();
  }

  @Deprecated
  public ForexDto toForexDto() {
    ForexDto forex = new ForexDto();
    if (this.id != null) {
      forex.setId(this.id);
    }
    if (this.date != null) {
      forex.setDate(this.date);
    }
    if (this.currency != null) {
      forex.setCurrency(this.currency.toCurrencyDto());
    }
    if (this.rates != null) {
      List<RatesDto> rates = new ArrayList<RatesDto>();
      for (Rates element : this.getRates()) {
        rates.add(element.toRatesDto());
      }
      Collections.sort(rates, paramComparator);
      forex.setRates(rates);
    }
    forex.setActive(this.isActive());
    forex.setSortRank(this.sortRank);
    return forex;
  }

}
