package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.parameter.SubRegionDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "SubRegion")
@Audited
@Getter
@Setter
public class SubRegion extends Location {

  private static Comparator<CountryDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };
  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active;
  @JsonIgnore
  @OneToMany(targetEntity = Country.class, mappedBy = "subRegion", orphanRemoval = true)
  private List<Country> countries;
  @Column(name = "`name`")
  private String name;
  @Column
  private Integer sortRank;
  @JsonIgnore
  @ManyToOne
  @JoinColumn(name = "region_id")
  private Region region;

  public SubRegion() {
    this.countries = new ArrayList<Country>();
  }

  @Deprecated
  public SubRegionDto toSubRegionDto() {
    SubRegionDto subRegion = new SubRegionDto();
    if (this.getId() != null) {
      subRegion.setId(this.getId());
    }
    if (this.name != null) {
      subRegion.setName(this.name);
    }
    if (this.countries != null) {
      List<CountryDto> list = new ArrayList<CountryDto>();
      for (Country element : this.countries) {
        list.add(element.toCountryDto());
      }
      Collections.sort(list, paramComparator);
      subRegion.setCountries(list);
    }
    subRegion.setActive(this.isActive());
    subRegion.setSortRank(this.sortRank);
    return subRegion;
  }
}
