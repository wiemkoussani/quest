package com.africinvest.erp.dto.savedSearch;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SavedSearchViewDto {
  private String searchToSave;
  private String savedSearchClient;
  private String savedSearchName;
  private String description;
}
