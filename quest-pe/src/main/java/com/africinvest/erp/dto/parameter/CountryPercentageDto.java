package com.africinvest.erp.dto.parameter;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CountryPercentageDto {

  private String countryName;
  private double countryAmount;
  private float countryPercentage;
  private List<CountryPercentageDto> nodes;

  public CountryPercentageDto() {
    nodes = new ArrayList<CountryPercentageDto>();
    countryPercentage = 1f;
  }

  public CountryPercentageDto(String name, double amount) {
    countryName = name;
    countryAmount = amount;
    countryPercentage = 1f;
    nodes = new ArrayList<CountryPercentageDto>();
  }

  public void addToNodes(CountryPercentageDto node) {
    this.nodes.add(node);
  }
}
