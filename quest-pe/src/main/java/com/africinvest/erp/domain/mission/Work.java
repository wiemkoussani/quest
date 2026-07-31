package com.africinvest.erp.domain.mission;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Work {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String label;
  @Column
  private String description;
  @Column
  private Date startDate;
  @Column
  private Date endDate;
  @ManyToOne(targetEntity = Mission.class)
  private Mission mission;

}
