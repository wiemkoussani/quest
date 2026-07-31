package com.africinvest.erp.domain.esg;

import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ESGActionPlanHistory implements Comparable<ESGActionPlanHistory> {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double progress;

  @Column
  private Date date;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Override
  public int compareTo(ESGActionPlanHistory esgActionPlanHistory) {
    if (getDate() == null || esgActionPlanHistory.getDate() == null) {
      return 0;
    }
    return getDate().compareTo(esgActionPlanHistory.getDate());
  }

}
