package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.SubRegionDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "Region")
@Audited
@Getter
@Setter
public class Region extends Location {

  private static Comparator<SubRegionDto> paramComparator = (t1, t2) -> {
    Integer d1 = t1.getSortRank();
    Integer d2 = t2.getSortRank();
    return d1 != null && d2 != null ? d1.compareTo(d2) : 0;
  };

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active;
  @Column(name = "`name`")
  private String name;
  @Column
  private Integer sortRank;
  @JsonIgnore
  @OneToMany(targetEntity = SubRegion.class, mappedBy = "region", orphanRemoval = true)
  private List<SubRegion> subRegions;

  public Region() {
    this.subRegions = new ArrayList<SubRegion>();
  }

  @Deprecated
  public RegionDto toRegionDto() {
    RegionDto region = new RegionDto();
    if (this.getId() != null) {
      region.setId(this.getId());
    }
    if (this.name != null) {
      region.setName(this.name);
    }
    if (this.subRegions != null) {
      List<SubRegionDto> list = new ArrayList<SubRegionDto>();
      for (SubRegion element : this.subRegions) {
        list.add(element.toSubRegionDto());
      }
      Collections.sort(list, paramComparator);
      region.setSubRegions(list);
    }
    region.setActive(this.isActive());
    region.setSortRank(this.sortRank);
    return region;
  }

  @Override
  public boolean equals(Object obj) {
    boolean isEqual = false;
    if (obj instanceof Region region) {
      if (region.getId().equals(this.getId())) {
        isEqual = true;
      }
    }
    return isEqual;
  }
}
