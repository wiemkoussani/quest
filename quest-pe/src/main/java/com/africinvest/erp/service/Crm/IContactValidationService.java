package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.crm.ContactFullNameValidationResultDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import java.util.Map;

public interface IContactValidationService {

  public Boolean validateInfo(Long contactId, String info, ContactInfoEnum infoType);

  public Map<String, Boolean> verifyContactExistence(Long id);

  ContactFullNameValidationResultDto checkContactFullNameExistence(Map<String, String> fullName);

}
