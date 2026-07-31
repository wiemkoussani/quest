package com.africinvest.erp.converters.mappers.savedSearch;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.savedSearch.SavedSearch;
import com.africinvest.erp.dto.savedSearch.SavedSearchDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)
public interface SavedSearchMapper {

  SavedSearchDto savedSearchToSavedSearchDto(SavedSearch savedSearch);
}
