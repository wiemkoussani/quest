package com.africinvest.erp.dto.fundRaising;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FundRaisingColumnFilter {

  private List<String> investors = new ArrayList<String>();

  private List<String> names = new ArrayList<String>();

  private List<String> nextActions = new ArrayList<String>();

  private List<String> probabilityOfClosing = new ArrayList<String>();

  private List<String> status = new ArrayList<String>();

  private String sources;

  public FundRaisingColumnFilter() {
    this.investors = new ArrayList<String>();
    this.names = new ArrayList<String>();
    this.nextActions = new ArrayList<String>();
    this.probabilityOfClosing = new ArrayList<String>();
    this.status = new ArrayList<String>();
  }

}
