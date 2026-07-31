package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.domain.deal.ICApprovalInstrumentType;
import com.africinvest.erp.dto.deal.ICApprovalInstrumentTypeDto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IICApprovalInstrumentTypeService {

  ICApprovalInstrumentType saveICApprovalInstrumentType(
      ICApprovalInstrumentTypeDto icApprovalInstrumentType);

  public void deleteIcApprovalInstrumentType(List<Long> ids);

  Page getInstrumentTypeByEntityRevision(Long entityId, Pageable pageable);

}
