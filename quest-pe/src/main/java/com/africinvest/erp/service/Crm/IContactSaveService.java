package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public interface IContactSaveService {

  @Transactional
  ContactDto saveContact(ContactDto contact)
      throws AfricinvestEntitySummaryNotFoundException;
}
