package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.deal.DealDynamicParameterDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MultiplesDto {

  private Double priceEarning;

  private Double priceToBook;

  private String comments;

  private List<DealDynamicParameterDto> valuationAtEntry;

  private SubmittedFormDto customValuationAtEntry;

  private Double premoneyEval;

  private Double postmoneyEval;

  private Double sales;

}
