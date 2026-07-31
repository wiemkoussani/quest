package com.africinvest.erp.service.impl.Commons;

import com.africinvest.erp.converters.mappers.AddressMapper;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.service.Commons.IAddressService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements IAddressService {

  private final AddressRepository addressRepository;

  private final AddressMapper addressMapper;


  @Override
  public void deleteAddress(Long addressId) {
    addressRepository.deleteById(addressId);

  }

  @Override
  public List<AddressDto> findAddressByContactId(Long contactId) {
    List<Address> addresses = addressRepository.findAllByContactId(contactId);
    return addresses.stream().map(addressMapper::addressToAddressDto).toList();

  }

  @Override
  public AddressDto findAddressByCompanyId(Long companyId) {
    Address address = addressRepository.findByCompanyId(companyId);
    return addressMapper.addressToAddressDto(address);


  }
}
