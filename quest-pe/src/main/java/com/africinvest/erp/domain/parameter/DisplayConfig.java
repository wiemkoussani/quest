package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.dashboard.DashboardLayout;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Getter
@Setter
@AllArgsConstructor
public class DisplayConfig {

  String reportingType;
  @OneToOne
  DashboardLayout dashboardLayout;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public DisplayConfig() {
  }
}
