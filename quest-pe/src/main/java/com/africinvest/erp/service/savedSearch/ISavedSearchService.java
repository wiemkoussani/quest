package com.africinvest.erp.service.savedSearch;

import com.africinvest.erp.dto.savedSearch.SavedSearchDto;
import com.africinvest.erp.dto.savedSearch.SavedSearchViewDto;
import java.util.List;

public interface ISavedSearchService {
  Long saveSearchForClient(SavedSearchViewDto savedSearchViewDto);

  List<SavedSearchDto> getAllSavedSearchOfSpecificType(String savedSearch);

  void deleteSavedSearchById(Long savedSearchId);

  void updateSavedSearchWithId(Long savedSearchId, SavedSearchViewDto savedSearchViewDto);
}
