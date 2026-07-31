package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface FundDocumentRepositoryCustom {

  public ResultListWrapper<Document> findDocumentsCustomFilter(List<Long> funds,
      List<Long> categories,
      List<Integer> years, Pageable pageable, boolean isPageable);
}
