package com.africinvest.erp.domain.company;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class TodoItem {

  @Column
  private String action;

  @Column
  private boolean done;

  @Id
  @GeneratedValue
  private Integer id;
}
