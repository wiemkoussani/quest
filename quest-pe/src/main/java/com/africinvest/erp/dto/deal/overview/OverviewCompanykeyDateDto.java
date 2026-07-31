package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OverviewCompanykeyDateDto {

  private ArrayList<CompanyKeyDateDto> companyKeys = new ArrayList<>();

}
