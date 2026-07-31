package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.dashboard.DashboardLayout;
import com.africinvest.erp.enumerations.MainPageTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
public class MainPageConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private MainPageTypeEnum reportingType;

  @OneToOne
  private DashboardLayout dashboardLayout;

  public MainPageConfiguration() {
  }
}
