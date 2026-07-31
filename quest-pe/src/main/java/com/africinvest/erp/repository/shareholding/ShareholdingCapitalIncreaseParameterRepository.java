package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingCapitalIncreaseParameter;
import com.africinvest.erp.domain.shareholding.ShareholdingEventHeader;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingCapitalIncreaseParameterRepository
    extends CrudRepository<ShareholdingCapitalIncreaseParameter, Long>,
    RevisionRepository<ShareholdingCapitalIncreaseParameter, Long, Integer> {

  @Modifying
  @NativeQuery("update shareholding_capital_increase_parameter set shareholderDetails_id = null where shareholderDetails_id = ?1")
  public void updateOnAEDelete(Long shareholderDetailsId);


  void deleteByHeader(ShareholdingEventHeader header);
}
