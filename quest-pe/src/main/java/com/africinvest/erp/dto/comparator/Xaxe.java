package com.africinvest.erp.dto.comparator;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Xaxe {

  private String name;

  private List<Yaxe> yAxeList;

  public Xaxe(String name) {
    this.name = name;
    this.yAxeList = new ArrayList<>();
  }
}
