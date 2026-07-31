package com.africinvest.migration.partitions.bloc101;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_464_0__insertDocumentSourcesRelatedToSectionSupportedByCustom extends BaseJavaMigration {

  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);

  private static final Map<String, List<String>> documentSourceMap = new LinkedHashMap<>();

  static {
    documentSourceMap.put("DEAL", List.of(
            "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS",
            "DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE",
            "DEAL.DEAL_ITEMS.DOCUMENTS",
            "ESG.IMPACT_DATA",
            "ESG.DOCUMENTS"
        )
    );

    documentSourceMap.put("COMPANY", List.of(
            "COMPANY.DOCUMENTS", "COMPANY.ACTIVITIES_AND_MEETINGS"
        )
    );
    documentSourceMap.put("FUND", List.of(
            "FUND.FUND_ITEMS.CASHFLOWS", "FUND.FUND_ITEMS.MEETINGS", "FUND.FUND_ITEMS.FUNDRAISING","FUND.FUND_ITEMS.EVENT"
        )
    );
    documentSourceMap.put("INVESTOR", List.of(
        "INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS"
        )
    );
//    documentSourceMap.put("INVESTOR", List.of(
//            "INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS"
//        )
//    );
  }

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<DocumentSource> existingDocumentSources = documentSourceRepository.findAll();
    List<DocumentSource> documentSources = new ArrayList<>();
    documentSourceMap.forEach((key, valueList) -> {
      valueList.forEach(value -> {
        boolean existsInDb = existingDocumentSources.stream()
            .anyMatch(existing ->
                existing.getModuleName().equals(key) &&
                    existing.getSectionName().equals(value)
            );

        boolean existsInNewList = documentSources.stream()
            .anyMatch(newDoc ->
                newDoc.getModuleName().equals(key) &&
                    newDoc.getSectionName().equals(value)
            );

        if (!existsInDb && !existsInNewList) {
          documentSources.add(new DocumentSource(key, value));
        }

      });
    });

    if (!documentSources.isEmpty()) {
      documentSourceRepository.saveAll(documentSources);
    }

  }

}
