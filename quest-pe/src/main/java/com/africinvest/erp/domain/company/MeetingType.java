package com.africinvest.erp.domain.company;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

//@Entity
@Getter
@Setter
public class MeetingType {

  @Column(name = "active", columnDefinition = "boolean default true")
  private boolean active = true;

  @Id
  @GeneratedValue(generator = "increment")
  @GenericGenerator(name = "increment", strategy = "increment")
  private Long id;

  @Column
  private String value;

  @Column(name = "identified", columnDefinition = "boolean default false")
  private boolean identified;

  @Column(name = "inPortfolio", columnDefinition = "boolean default false")
  private boolean inPortfolio;

  @Column(name = "exited", columnDefinition = "boolean default false")
  private boolean exited;

  @Column(name = "dead", columnDefinition = "boolean default false")
  private boolean dead;

  @Column
  private Integer sortRank;
  
}
