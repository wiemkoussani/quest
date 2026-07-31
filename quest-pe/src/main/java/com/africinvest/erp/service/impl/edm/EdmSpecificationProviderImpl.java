package com.africinvest.erp.service.impl.edm;

import static com.africinvest.utils.constants.DocumentModuleSectionConstants.CROSS_MODULE_SECTION_MAPPING;
import static com.africinvest.utils.constants.DocumentModuleSectionConstants.SHARED_SECTIONS;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.dto.document.DocumentSourceNameDto;
import com.africinvest.erp.dto.document.DocumentsFilterDto;
import com.africinvest.erp.enumerations.DocumentLinkedToEnum;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.specification.DocumentSpecification;
import com.africinvest.erp.service.edm.IEdmSpecificationProvider;
import java.util.*;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EdmSpecificationProviderImpl implements IEdmSpecificationProvider {

  private final DocumentSourceRepository documentSourceRepository;

  @Override
  public DocumentSpecification getDocumentSpecification(DocumentsFilterDto filter) {
    List<Long> entityIds = new ArrayList<>();
    List<DocumentLinkedToEnum> linkedToEnums = filter.getLinkedToEnums();
    List<Long> documentSources = new ArrayList<>(filter.getDocumentSources());
    if (!documentSources.isEmpty() && documentSources.get(0) != null) {
      DocumentSource documentSource = documentSourceRepository.findBy_Id(documentSources.get(0));
      documentSources.addAll(getSharedDocumentSourceIds(documentSource));
    }

    if (!filter.getEntityIds().isEmpty()) {
      entityIds.addAll(filter.getEntityIds());
    }
    return new DocumentSpecification(filter.getYears(), filter.getCategories(), filter.getRelatedToList(), filter.getEntityIds(),
        filter.getLastVersionsIds(), linkedToEnums, documentSources);
  }

  private List<Long> getSharedDocumentSourceIds(DocumentSource documentSource) {
    if (!isSharedSection(documentSource.getModuleName(), documentSource.getSectionName())) {
      return Collections.emptyList();
    }

    return getTargetModuleSections(documentSource.getModuleName(), documentSource.getSectionName())
        .stream()
        .map(moduleSectionPair -> documentSourceRepository.findDocumentSourceIdByModuleNameAndSectionName(
            moduleSectionPair.getModuleName(),
            moduleSectionPair.getSectionName()
        ))
        .filter(Objects::nonNull)
        .collect(Collectors.toList());
  }


  private boolean isSharedSection(String module, String section) {
    return Optional.ofNullable(SHARED_SECTIONS.get(module))
        .orElse(Collections.emptyList())
        .contains(section);
  }

  private List<DocumentSourceNameDto> getTargetModuleSections(String sourceModule, String sourceSection) {
    if (sourceModule == null || sourceSection == null) {
      return Collections.emptyList();
    }
    return Optional.ofNullable(CROSS_MODULE_SECTION_MAPPING.get(sourceModule))
        .map(sectionMappings -> sectionMappings.get(sourceSection))
        .orElse(Collections.emptyList());
  }
}
