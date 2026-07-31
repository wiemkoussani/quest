package com.africinvest.erp.domain.dashboard;

import com.africinvest.erp.enumerations.ChartTypeEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class DashboardChart {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;

  @Column
  private Double value;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ChartTypeEnum type;

  @Column
  private String fundName;
}
