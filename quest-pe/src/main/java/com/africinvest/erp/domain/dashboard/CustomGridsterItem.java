package com.africinvest.erp.domain.dashboard;

import java.io.Serializable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CustomGridsterItem implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private int x;
  @Column
  private int y;
  @Column(name = "customGridsterItem_rows")
  private int rows;
  @Column
  private int cols;

  public CustomGridsterItem(int x, int y, int rows, int cols) {
    this.x = x;
    this.y = y;
    this.rows = rows;
    this.cols = cols;
  }

  public CustomGridsterItem() {
  }
}
