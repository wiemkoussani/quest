package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.grantManagement.ImportExceptionsHistory;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class)
public interface ImportExceptionsHistoryMapper {

  ImportExceptionsHistory importExceptionsHistoryDtoToImportExceptionsHistory(ImportExceptionsHistoryDto importExceptionsHistoryDto);

  ImportExceptionsHistoryDto importExceptionsHistoryToImportExceptionsHistoryDto(ImportExceptionsHistory importExceptionsHistory);

  List<ImportExceptionsHistoryDto> importExceptionsHistoryListToImportExceptionsHistoryDtoList(List<ImportExceptionsHistory> importExceptionsHistory);

  List<ImportExceptionsHistory> importExceptionsHistoryDtoListToImportExceptionsHistoryList(List<ImportExceptionsHistoryDto> importExceptionsHistoryDto);

}
