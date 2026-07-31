package com.africinvest.erp.domain.crm;

import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Delegation;
import com.africinvest.erp.domain.parameter.OtherGovernorate;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@RuleEntity(show = false)
public class Address {


  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @RuleField
  private String address;

  @ManyToOne()
  @RuleField(parameterTypes = {ParameterTypeEnum.ADDRESS_TYPE})
  private Parameter type;

  @RuleField
  private String city;

  @RuleField(entityTypes = {Country.class})
  @ManyToOne(targetEntity = Country.class)
  private Location country;

  @RuleField
  private String state;

  @Deprecated
  private Long zipCode;

  private String zip;


  @ManyToOne(targetEntity = Contact.class)
  private Contact contact;

  @ManyToOne()
  private Investor investor;

  @RuleField
  @ManyToOne()
  private OtherGovernorate governorate;

  @RuleField
  @ManyToOne()
  private Delegation delegation;


  public Address() {
  }

  public Address(String address, Location country) {
    this.address = address;
    this.country = country;
  }

  public Address(String address) {
    this.address = address;
  }

  public Address(Location country) {
    this.country = country;
  }

  public Address(Long id, String address, Parameter type, String city, Location country, String state, String zip, Contact contact) {
    this.id = id;
    this.address = address;
    this.type = type;
    this.city = city;
    this.country = country;
    this.state = state;
    this.zip = zip;
    this.contact = contact;
  }

  @Deprecated
  public AddressDto toAddressDto() {
    AddressDto dto = new AddressDto();
    dto.setId(this.getId());
    dto.setAddress(this.getAddress());
    dto.setCity(this.getCity());
    if (this.getCountry() != null) {
      dto.setCountry(this.getCountry().toLocationDto());
    }
    dto.setState(this.getState());
    dto.setZip(this.getZip());
    if (this.getType() != null) {
      dto.setType(ParameterMapper.toParameterDto(this.getType()));
    }
    return dto;
  }
}
