package com.africinvest.erp.dto.deliverables;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CrossFormulaInputsDomain {

  private int leftYear, rightYear;
  private List<Integer> midYear = new ArrayList<>();
  private List<String> leftPeriodValues = new ArrayList<>();
  private List<String> rightPeriodValues = new ArrayList<>();

  public void setYears(int leftYear, int rightYear) {
    if (leftYear < rightYear) {
      for (int year = leftYear; year <= rightYear; year++) {
        this.getMidYear().add(year);
      }
    }
    this.setLeftYear(leftYear);
    this.setRightYear(rightYear);
  }
}
