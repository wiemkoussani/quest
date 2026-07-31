package com.africinvest.erp.service.Deal;


import com.africinvest.erp.domain.parameter.OverviewFields;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;
import java.util.Set;
import org.springframework.transaction.annotation.Transactional;

public interface IDealStaticFieldsDataIntegrityService {

  @Transactional
  List<MandatoryFieldsEnum> getNotFilledMandatoryFields(Long dealId,
      Set<OverviewFields> mandatoryFields, Long requestedStatusId);
}
