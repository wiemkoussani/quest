package com.africinvest.erp.domain.shared;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TableColumn {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String template;
  private boolean invisible;

  public TableColumn(String template) {
    this.template = template;
  }

  public TableColumn(String template, boolean invisible) {
    this.template = template;
    this.invisible = invisible;
  }

  public TableColumn() {}
}
