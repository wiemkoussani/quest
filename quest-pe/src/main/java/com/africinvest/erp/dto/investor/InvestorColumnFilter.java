package com.africinvest.erp.dto.investor;

import com.africinvest.erp.dto.loan.LocationDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvestorColumnFilter {

  List<String> about;

  List<String> adress;

  List<String> categories;

  List<LocationDto> countries;

  List<String> institutionNames;

  public InvestorColumnFilter() {
    this.about = new ArrayList<String>();
    this.adress = new ArrayList<String>();
    this.categories = new ArrayList<String>();
    this.countries = new ArrayList<LocationDto>();
    this.institutionNames = new ArrayList<String>();

  }
}
