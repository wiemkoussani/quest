package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.ImportTaskAndMatching.ImportTask;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.ImportTaskAndMatching.ImportTaskDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class)
public abstract class ImportTaskMapper {

  @Autowired
  protected DocumentRepository documentRepository;


  @Mapping(target = "fileId", source = "file.id")
  @Mapping(target = "templateId", source = "template.id")
  public abstract ImportTaskDto importTaskToImportTaskDto(ImportTask importTask);


  @Mapping(target = "id", ignore = true)
  @Mapping(target = "file", source = "fileId", qualifiedByName = "findDocumentById")
  @Mapping(target = "template", source = "templateId", qualifiedByName = "findDocumentById")
  public abstract ImportTask importTaskDtoToImportTask(ImportTaskDto importTaskDto);

  @Named("findDocumentById")
  protected Document findDocumentById(Long id) {
    return documentRepository.findById(id).orElse(null);
  }
}
