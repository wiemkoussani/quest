package com.africinvest.erp.service.outlook;

import com.africinvest.erp.domain.commons.ConflictedOutlookContact;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.dto.crm.OutlookContactDto;

import java.util.Map;

public interface IOutlookContactConflictResolverService {

  public Long checkConflict(OutlookContactDto newContact);

  public void merge(Long firstContactId, Long conflictContactId,
                    Map<String, Boolean> conflictContactAttributes);

  public void keepFirst(Long SecondContactId);

  public void discardFirst(Long firstContactId, Long conflictContactId);

  public void keepBoth(Long firstContactId, Long conflictContactId);

  public ConflictedOutlookContact saveOutlookContact(OutlookContactDto contactDto,
                                                     Long conflictContactId);

  public ContactDto getConflictContact(Long ContactId);

  public ResultListWrapper<ContactGridDto> getContacts(int pageNumber, int itemPerPage);
}
