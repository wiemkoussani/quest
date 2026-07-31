package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Table(name = "Currency")
@RuleEntity(show = false)
@Getter
@Setter
public class Currency {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "`name`")
  @RuleField
  private String name;

  @Column(name = "reference", columnDefinition = "boolean default false")
  private boolean reference;

  @Column(name = "defaultCurrency", columnDefinition = "boolean default false")
  private boolean defaultCurrency;

  /*
   * @Column(name = "modifiableCurrency", columnDefinition =
   * "boolean default false") private boolean modifiableCurrency;
   */

  @Column
  private Integer sortRank;

  /*
   * public boolean isModifiableCurrency() { return modifiableCurrency; }
   *
   * public void setModifiableCurrency(boolean modifiableCurrency) {
   * this.modifiableCurrency = modifiableCurrency; }
   */

  @Deprecated
  public CurrencyDto toCurrencyDto() {
    CurrencyDto curr = new CurrencyDto();
    if (this.id != null) {
      curr.setId(this.id);
    }
    if (this.name != null) {
      curr.setName(this.name);
    }
    curr.setActive(this.isActive());
    curr.setReference(this.isReference());
    curr.setDefaultCurrency(this.defaultCurrency);
    // curr.setModifiableCurrency(this.modifiableCurrency);
    curr.setSortRank(this.sortRank);
    return curr;
  }
}
