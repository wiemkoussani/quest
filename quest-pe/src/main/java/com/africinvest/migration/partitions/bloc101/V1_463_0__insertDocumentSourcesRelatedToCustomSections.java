package com.africinvest.migration.partitions.bloc101;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.dto.document.DocumentSourceModuleDto;
import com.africinvest.erp.enumerations.CustomFormModulesEnum;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.erp.repository.formBuilder.CustomSectionRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_463_0__insertDocumentSourcesRelatedToCustomSections extends BaseJavaMigration {

  private final CustomSectionRepository customSectionRepository = SpringUtility.getBean(CustomSectionRepository.class);
  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {

    List<DocumentSourceModuleDto> customSectionsModuleNamePairs = customSectionRepository.findByCustomSectionsModuleNamePairs();

    List<DocumentSource> documentSources = new ArrayList<>();
    final List<String> dealRelatedModulesNames = Arrays.asList("ESG", "STAKEHOLDER", "SHAREHOLDER", "COMMITTEE_MEMBER", "LOAN"
    );
    List<DocumentSource> existingDocumentSources = documentSourceRepository.findAll();

    for (DocumentSourceModuleDto customSection : customSectionsModuleNamePairs) {
      final String moduleName = dealRelatedModulesNames.contains(customSection.getModuleName().name())
          ? CustomFormModulesEnum.DEAL.name()
          : customSection.getModuleName().name();
      final String sectionName = customSection.getSectionName();

      boolean existsInDb
          = existingDocumentSources.stream()
          .anyMatch(existing ->
              existing.getModuleName().equals(moduleName) &&
                  existing.getSectionName().equals(sectionName)
          );
      boolean existsInNewList = documentSources.stream()
          .anyMatch(newDoc ->
              newDoc.getModuleName().equals(moduleName) &&
                  newDoc.getSectionName().equals(sectionName)
          );

      if (!existsInDb && !existsInNewList
      ) {
        documentSources.add(new DocumentSource(moduleName, sectionName));
      }

    }
    if (!documentSources.isEmpty()) {
      documentSourceRepository.saveAll(documentSources);
    }

  }

}
