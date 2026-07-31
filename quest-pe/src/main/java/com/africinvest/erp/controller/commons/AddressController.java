package com.africinvest.erp.controller.commons;

import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.service.Commons.IAddressService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/address")
public class AddressController {

  private final IAddressService addressService;

  @DeleteMapping(value = "/{id}")
  public void deleteAddress(@PathVariable Long id) {
    addressService.deleteAddress(id);
  }

  @GetMapping(value = "/contacts/{contactId}")
  public List<AddressDto> getAddressByContact(@PathVariable Long contactId) {
    return addressService.findAddressByContactId(contactId);

  }

  @GetMapping(value = "/companies/{companyId}")
  public AddressDto getAddressByCompany(@PathVariable Long companyId) {
    return addressService.findAddressByCompanyId(companyId);

  }
}
