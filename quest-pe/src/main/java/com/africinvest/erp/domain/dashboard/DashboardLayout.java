package com.africinvest.erp.domain.dashboard;

import com.africinvest.erp.domain.parameter.MainPageConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DashboardLayout implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String name;

  private Date lastModifiedDate;

  private int reportingType;

  private String description;

  @OneToOne(fetch = FetchType.LAZY)
  private AIUser admin;

  @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CustomGridsterComponent> gridsterComponents;

  @OneToOne(cascade = CascadeType.ALL)
  private ReportingFilter reportingFilter;

  @OneToOne(mappedBy = "dashboardLayout", cascade = CascadeType.REMOVE)
  private MainPageConfiguration mainPageDisplayConfiguration;

  public DashboardLayout() {
  }

  public DashboardLayout(String name, Date lastModifiedDate, AIUser admin,
      List<CustomGridsterComponent> gridsterComponents, int reportingType, String relatedTo,
      ReportingFilter reportingFilter, String description) {
    this.name = name;
    this.lastModifiedDate = lastModifiedDate;
    this.admin = admin;
    this.gridsterComponents = gridsterComponents;
    this.reportingType = reportingType;
    this.reportingFilter = reportingFilter;
    this.description = description;

  }
}
