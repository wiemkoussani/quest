package com.africinvest.integration.affinity;


import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;

public interface IDealStaticFieldsDataIntegrityAffinityService {

  List<MandatoryFieldsEnum> getNotFilledMandatoryFields(Long dealId,
      Long requestedStatusId);
}
