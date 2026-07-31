package com.africinvest.erp.dto.ai.openAi;

import java.util.List;
import lombok.Data;

@Data
public class OpenAiResponseEdmFieldsDto {

  private List<SimplifiedCategory> categories;
  private String year;
  private String description;
  private String summary;
}
