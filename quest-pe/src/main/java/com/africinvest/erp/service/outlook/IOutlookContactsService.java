package com.africinvest.erp.service.outlook;

import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.dto.commons.OutlookContactFilterParametersDto;
import com.africinvest.erp.dto.commons.OutlookContactParametersDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.*;

import java.util.List;

public interface IOutlookContactsService {

  public OutlookContactParametersDto getContactParameters();

  public OutlookContactDto saveContact(OutlookContactDto contact);

  public OutlookContactDto toOutlookContactDto(ConflictedOutlookContact cont);

  public ResultListWrapper<ContactGridDto> getContactsByPage(int pageNumber, String username,
      ContactFilterDto filter);

  public OutlookContactFilterParametersDto getContactFilterParameters();


  public ResultListWrapper<ContactGridDto> getFilteredContacts(ContactFilterDto filter,
      int pageNumber);

  public ResultListWrapper<ActivityDto> getContactActivities(Long contactId, int pageNumber);

  public List<String> getContactEmails();

  public ContactNameDto getContactByEmail(String email);
}
