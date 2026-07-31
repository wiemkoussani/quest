package com.africinvest.erp.domain.dashboard;

import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DashboardLayoutTemplate {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CustomGridsterItem> customGridsterItems;

  public DashboardLayoutTemplate() {
  }

  public DashboardLayoutTemplate(Date creationDate, List<CustomGridsterItem> customGridsterItems) {
    this.creationDate = creationDate;
    this.customGridsterItems = customGridsterItems;
  }
}
