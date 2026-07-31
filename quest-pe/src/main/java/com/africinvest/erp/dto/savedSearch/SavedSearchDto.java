package com.africinvest.erp.dto.savedSearch;

import com.africinvest.erp.enumerations.SavedSearchTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SavedSearchDto {
  private Long Id;
  private String savedSearchContent;
  private String savedSearchName;
  private SavedSearchTypeEnum savedSearchTypeEnum;
  private String description;

}
