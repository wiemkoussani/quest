package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.company.AffiliateNameDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificationParametersDto {

  private List<AffiliateNameDto> affiliates;

  public CertificationParametersDto() {
    this.affiliates = new ArrayList<AffiliateNameDto>();
  }
}
