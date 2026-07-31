package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyGridDto {

  private LocationDto country;

  private CurrencyDto currency;

  private ParameterDto financialESGSector;

  private Long id;

  private String name;

  private OfficeDto office;

  private List<GICSParticipationDto> sectors;

  public CompanyGridDto() {
    this.sectors = new ArrayList<GICSParticipationDto>();
  }

  public CompanyGridDto(LocationDto country, CurrencyDto currency, ParameterDto financialESGSector,
      Long id, String name, OfficeDto office, List<GICSParticipationDto> sectors) {
    this.country = country;
    this.currency = currency;
    this.financialESGSector = financialESGSector;
    this.id = id;
    this.name = name;
    this.office = office;
    this.sectors = sectors;
  }

  public CompanyGridDto(Long id, String name,
      Long countryId, String countryName,
      Long currencyId, String currencyName,
      Long financialESGSectorId, String financialESGSectorValue,
      Long officeId, String officeName
  ) {
    this.country = new LocationDto(countryId, countryName);
    this.currency = new CurrencyDto(currencyId, currencyName);
    this.financialESGSector = new ParameterDto(financialESGSectorId, financialESGSectorValue);
    this.office = new OfficeDto(officeId, officeName);
    this.id = id;
    this.name = name;
    this.sectors = new ArrayList<>();
  }
}
