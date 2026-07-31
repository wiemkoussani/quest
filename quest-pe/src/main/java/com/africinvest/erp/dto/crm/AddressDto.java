package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.DelegationDto;
import com.africinvest.erp.dto.parameter.OtherGovernorateDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressDto {

  private Long id;

  private String address;

  private ParameterDto type;

  private String city;

  private LocationDto country;

  private String state;
  @Deprecated
  private Long zipCode;

  private String zip;

  private ContactDto contact;

  private OtherGovernorateDto governorate;

  private DelegationDto delegation;


  @Deprecated
  public Address toAddress() {
    System.err.println(this.getAddress());
    Address address = new Address();
    address.setId(this.getId());
    address.setAddress(this.getAddress());
    address.setCity(this.getCity());
    address.setCountry(this.getCountry() != null ? this.getCountry().toLocation() : null);
    address.setState(this.getState());
    address.setZip(this.getZip());
    address.setType(this.getType() != null ? this.getType().toParameter() : null);
    return address;
  }

}
