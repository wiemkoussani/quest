package com.africinvest.erp.service.Crm;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactFilterDto;
import com.africinvest.erp.exception.ContactNotFoundException;
import com.africinvest.mobile.dto.crm.ContactGridMobileDto;
import com.africinvest.mobile.dto.crm.ContactMobileDto;
import org.springframework.data.domain.PageRequest;

public interface IContactMobileService {

  public ContactMobileDto getContactMobile(Long id) throws ContactNotFoundException;


  ResultListWrapper<ContactGridMobileDto> getContactPageMobile(ContactFilterDto filter,
      PageRequest page,
      SpecificationConfig spec);
}
