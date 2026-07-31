package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.loan.LocationDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Deprecated // to be checked
@Getter
@Setter
public class OtherCompanyDto {

  private Long id;

  private String name;

  private Boolean active;

  // private List<LocationParticipationDto> countries = new
  // ArrayList<LocationParticipationDto>();

  private List<LocationDto> countries = new ArrayList<LocationDto>();

  private ParameterDto type;

  private List<ContactInfoDto> telephones = new ArrayList<ContactInfoDto>();

  private List<Long> deletedInfos = new ArrayList<Long>();

  private AfricinvestEntityDto parentGroup;

  private String email;

  private String address;

  public OtherCompanyDto() {
    this.countries = new ArrayList<>();
    this.telephones = new ArrayList<>();
    this.deletedInfos = new ArrayList<>();
  }
}
