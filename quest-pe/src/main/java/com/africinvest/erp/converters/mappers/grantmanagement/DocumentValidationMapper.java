package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.DocumentValidation;
import com.africinvest.erp.dto.grantmanagement.DocumentValidationDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DocumentMapper.class})
public interface DocumentValidationMapper {

  DocumentValidation documentValidationDtoToDocumentValidation(DocumentValidationDto documentValidationDto);

  DocumentValidationDto documentValidationToDocumentValidationDto(DocumentValidation documentValidation);

  List<DocumentValidationDto> documentValidationListToDocumentValidationDtoList(List<DocumentValidation> documentValidations);

}
