package com.africinvest.erp.repository.shareholding;

import com.africinvest.erp.domain.shareholding.ShareholdingEventHeader;
import com.africinvest.erp.domain.shareholding.ShareholdingSimpleParameter;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ShareholdingSimpleParameterRepository extends
    CrudRepository<ShareholdingSimpleParameter, Long>,
    RevisionRepository<ShareholdingSimpleParameter, Long, Integer> {

  @Modifying
  @NativeQuery("update shareholding_simple_parameter set shareholderDetails_id = null where shareholderDetails_id = ?1")
  public void updateOnAEDelete(Long shareholderDetailsId);

  void deleteByHeader(ShareholdingEventHeader header);
}
