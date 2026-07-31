package com.africinvest.erp.dto;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelectedCompany {

  private List<Long> selected;
  private List<Long> unselected;

  public SelectedCompany() {
    this.selected = new ArrayList<>();
    this.unselected = new ArrayList<>();
  }
}
