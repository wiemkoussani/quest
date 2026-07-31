package com.africinvest.erp.service.Commons;

import com.africinvest.erp.dto.crm.AddressDto;

import java.util.List;

public interface IAddressService {

  void deleteAddress(Long addressId);

  List<AddressDto> findAddressByContactId(Long contactId);

  AddressDto findAddressByCompanyId(Long companyId);
}
