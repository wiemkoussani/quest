package com.africinvest.erp.domain.timeSheet;

import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class WorkCategory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String label;

  @OneToMany(cascade = CascadeType.ALL, targetEntity = WorkCategory.class, mappedBy = "parent")
  private List<WorkCategory> subCategories;

  @ManyToOne
  private WorkCategory parent;

  @Column(name = "active", columnDefinition = "boolean default true")
  private Boolean active;

  @Column
  private Integer sortRank;

  public WorkCategory() {
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == null) {
      return false;
    }
    if (!(obj instanceof WorkCategory)) {
      return false;
    }
    return id == ((WorkCategory) obj).id;
  }
}
