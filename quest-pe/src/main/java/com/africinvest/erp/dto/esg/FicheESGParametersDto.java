package com.africinvest.erp.dto.esg;

import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class FicheESGParametersDto {

  private List<ContactNameDto> contacts = new ArrayList<>();

  private String companyName;

  private LocationDto country;

  private String description;

  private String impactThesis;

  private ParameterDto environmentalCategory;

  private List<GICSDto> industrySectors = new ArrayList<>();

  private Double investmentAmount;

  private String companyWebsite;

  private List<ParameterDto> actionPlanStatus = new ArrayList<>();

  private List<GICSDto> sector = new ArrayList<>();

  private List<GICSDto> groupIndustry = new ArrayList<>();

  private List<ParameterDto> siteCategories = new ArrayList<>();

}
