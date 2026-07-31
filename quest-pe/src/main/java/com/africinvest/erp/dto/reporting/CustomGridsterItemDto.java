package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.domain.dashboard.CustomGridsterItem;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomGridsterItemDto {

  private Long id;
  private int x;
  private int y;
  private int rows;
  private int cols;

  public CustomGridsterItemDto(CustomGridsterItem customGridsterItem) {
    this.id = customGridsterItem.getId();
    this.x = customGridsterItem.getX();
    this.y = customGridsterItem.getY();
    this.rows = customGridsterItem.getRows();
    this.cols = customGridsterItem.getCols();
  }

  public CustomGridsterItemDto() {
  }

  public CustomGridsterItem convert() {
    CustomGridsterItem customGridsterItem = new CustomGridsterItem();
    customGridsterItem.setId(id);
    customGridsterItem.setX(x);
    customGridsterItem.setY(y);
    customGridsterItem.setRows(rows);
    customGridsterItem.setCols(cols);
    return customGridsterItem;
  }
}
