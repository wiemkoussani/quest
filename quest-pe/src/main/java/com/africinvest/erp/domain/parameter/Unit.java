package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.dto.parameter.UnitDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Unit {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Column(name = "`name`")
  private String name;

  @Column
  private Integer sortRank;

  @Deprecated
  public UnitDto toUnitDto() {
    UnitDto unitDto = new UnitDto();
    if (this.id != null) {
      unitDto.setId(this.getId());
    }
    if (this.name != null) {
      unitDto.setValue(this.getName());
    }
    unitDto.setActive(this.isActive());
    unitDto.setSortRank(this.sortRank);
    return unitDto;
  }
}
