package com.africinvest.erp.service.impl.Crm;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.dto.crm.ContactFullNameValidationResultDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.Crm.IContactValidationService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContactValidationServiceImpl implements IContactValidationService {

  private final ContactRepository contactRepository;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final AIUserRepository userRepository;
  private final SessionBean sessionBean;

  @Override
  public Boolean validateInfo(Long contactId, String info, ContactInfoEnum infoType) {
    Long infoCount = contactRepository.countAllExistingInfo(contactId, infoType, info);
    return infoCount > 0;
  }

  @Override
  public Map<String, Boolean> verifyContactExistence(Long id) {
    Map<String, Boolean> result = new HashMap<>();
    String verification = contactRepository.contactExistence(id);
    result.put("exist", verification.equals("1"));
    return result;
  }

  @Override
  public ContactFullNameValidationResultDto checkContactFullNameExistence(
      Map<String, String> fullName) {
    ContactFullNameValidationResultDto result = new ContactFullNameValidationResultDto();
    List<Contact> contacts = contactRepository.findByFirstNameAndLastName(fullName.get("firstName"),
        fullName.get("lastName"));
    result.setExist(!contacts.isEmpty());
    contacts.forEach(contact -> {
      if (contact.getContactOwner() != null) {
        contact.getContactOwner().forEach(contactOwner ->
            result.getContactOwners().add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(contactOwner)));
      }
    });
    return result;
  }
}
