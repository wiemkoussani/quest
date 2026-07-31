package com.africinvest.erp.service.Crm;

import com.africinvest.erp.dto.crm.ContactEmailDto;
import com.africinvest.erp.dto.crm.ContactInfoDto;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IContactInfoService {

  @Transactional
  ContactEmailDto sendEmail(ContactEmailDto contactEmailDto);

  public Boolean mailAlreadyExists(String email);

  Boolean mailsAlreadyExists(List<ContactInfoDto> emails);


}
