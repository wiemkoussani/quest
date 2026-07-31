package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.ImportTaskAndMatching.ImportMatching;
import com.africinvest.erp.dto.ImportTaskAndMatching.ImportMatchingDto;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfig.class)

public interface ImportMatchingMapper {


  ImportMatchingDto importMatchingToImportMatchingDto(ImportMatching importMatching);


  ImportMatching importMatchingDtoToImportMatching(ImportMatchingDto importMatchingDto);
}
