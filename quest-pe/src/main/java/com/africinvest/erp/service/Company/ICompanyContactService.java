package com.africinvest.erp.service.Company;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ContactGridDto;
import com.africinvest.erp.exception.CompanyNotFoundException;
import com.africinvest.erp.exception.custom.DealNotFoundException;

public interface ICompanyContactService {

  public ResultListWrapper<ContactGridDto> getContactsByEntity(Long entityId, int pageNumber,
      int itemPerPage, boolean... throughDeal)
      throws DealNotFoundException, CompanyNotFoundException;

  public void removeContact(Long companyId, Long contactId);
}
