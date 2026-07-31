package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.deal.DealSourceDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.OtherAeParameterDto;
import com.africinvest.erp.dto.spv.SPVNameDto;
import com.africinvest.erp.dto.userManagement.AIUserDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DealInfoDto {

  private ParameterDto operationType;

  private ParameterDto sourceType;

  private AfricinvestEntityDto source;

  private List<AfricinvestEntityDto> sellers = new ArrayList<AfricinvestEntityDto>();

  private List<InvestorNameDto> interestedLPs = new ArrayList<InvestorNameDto>();

  private AfricinvestEntityDto equityCapitalRepresentative;

  private AIUserDto associate;

  private AIUserDto analyst;

  private Date expectedInvestmentDate;

  private Date investmentDate;

  private String comments;

  private String reasonOfRejection;

  private Boolean confidential;

  private ArrayList<OtherAeParameterDto> dealInfoparams = new ArrayList<>();

  private SubmittedFormDto customDealInfo;

  private String allocationCriteria;

  private Boolean singleCountryInvest;

  private List<LocationParticipationDto> countriesOfOperations;

  private SPVNameDto spv;

  private Set<DealSourceDto> dealSources = new HashSet<>();
}
