package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.SearchHistory;
import com.africinvest.erp.dto.searchHistory.SearchHistoryDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class,uses = {
    DealOverviewMapper.class,AfricinvestEntityMapper.class    
})
public interface SearchHistoryMapper {
  SearchHistoryDto searchHistoryToSearchHistoryDto(SearchHistory searchHistory);

}
