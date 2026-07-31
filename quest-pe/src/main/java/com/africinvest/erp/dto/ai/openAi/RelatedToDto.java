package com.africinvest.erp.dto.ai.openAi;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RelatedToDto {

  private String[] company = new String[0];
  private String[] contact = new String[0];
  private String[] investor = new String[0];
  private String[] fund = new String[0];
}