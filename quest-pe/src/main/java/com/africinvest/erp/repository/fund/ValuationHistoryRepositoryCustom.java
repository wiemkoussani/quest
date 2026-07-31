package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.fund.ValuationHistory;
import java.util.List;
import org.springframework.data.domain.Page;

public interface ValuationHistoryRepositoryCustom {

  Page getRemovedValuations(int page, int itemPerPage);

  List<ValuationHistory> getValuationHistoryPageAtSpecificRevision(Long fundId, Integer revisionId,
      int page, int itemPerPage);

  List<ValuationHistory> getValuationHistoryAtSpecificRevision(Long fundId, Integer revisionId);

  Long countValuationHistoryAtSpecificRevision(Long fundId, Integer revisionId);

  List<ValuationHistory> getValuationHistory(Long fundId);
}
