package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.dto.parameter.SubRegionDto;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "OtherGovernorate")
@Getter
@Setter
@Audited
public class OtherGovernorate extends Location {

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
  @OneToMany(orphanRemoval = true, fetch = FetchType.LAZY)
  private List<Delegation> delegations;

  public OtherGovernorate(boolean active, String name, Integer sortRank, List<Delegation> delegations) {
    this.active = active;
    this.name = name;
    this.sortRank = sortRank;
    this.delegations = delegations;
  }

  public OtherGovernorate() {
  }
}

