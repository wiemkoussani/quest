package com.africinvest.erp.dto.spv;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SPVGridDto {

  private Long id;

  private String shortName;

  private boolean active;

  private List<String> dealsName;

  private String juridiction;

  private List<AfricinvestEntityDto> directors;

  private List<AfricinvestEntityDto> authorizedSignatories;

  public SPVGridDto() {
    this.directors = new ArrayList<AfricinvestEntityDto>();
    this.authorizedSignatories = new ArrayList<AfricinvestEntityDto>();
    this.dealsName = new ArrayList<String>();
  }
}
