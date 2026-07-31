package com.africinvest.erp.dto.importExcel;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class EnabledEntity {

  @Column(name = "enabledEntity_row")
  private int row;
  private String sheetName;
  private boolean enabled;

  public EnabledEntity(int row, boolean enabled) {
    this.row = row;
    this.enabled = enabled;
  }

  public EnabledEntity(String sheetName, boolean enabled) {
    this.sheetName = sheetName;
    this.enabled = enabled;
  }
}
