package com.africinvest.erp.dto.ai.chart;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CompanyAndCategorySelectionResponse {

  private String selectedCompanyName;
  @NotNull
  private String selectedCategoryName;
  private String explanation;
}