package com.africinvest.erp.dto.comparator;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Yaxe {

  private String group;
  private String name;
  private Double value;

  public Yaxe(String group, String name, Double value) {
    this.group = group;
    this.name = name;
    this.value = value;
  }
}
