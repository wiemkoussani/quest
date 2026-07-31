package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.InvestmentEntityDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MainInformationsDto {

  private CurrencyDto currency;

  private InvestmentEntityDto firstInvestmentEntity;

  private List<InvestmentEntityDto> coInvestmentEntities;

  private ParameterDto investmentRange;

  private Double transaction;

  private Set<AIUserDto> dealOwners;

  private OfficeDto office;

  private Double exchangeRate;

}
