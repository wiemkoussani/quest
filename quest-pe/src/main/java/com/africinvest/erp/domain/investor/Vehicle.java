package com.africinvest.erp.domain.investor;

import com.africinvest.erp.domain.parameter.Parameter;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Audited
@Getter
@Setter
public class Vehicle {

  @Column
  private Date creationDate;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  private Investor investor;

  @Column
  private String name;

  @ManyToOne
  private Parameter type;

  public Vehicle() {
  }
}