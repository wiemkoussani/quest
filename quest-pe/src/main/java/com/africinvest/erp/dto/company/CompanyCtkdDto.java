package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyCtkdDto {

  private String businessDescription;
  private Long id;
  private Date investmentDate;
  private String shortName;
  private List<GICSParticipationDto> sectors;
  private List<AffiliateCtkdDto> affiliates;
  private Double equityCapitalAtTheBoardOfTheDirector;
  private Double numberOfBoardSeats;
  private Date expectedInvestmentDate;
  private String keyStakeholders;
  private AfricinvestEntityDto equityCapitalRepresentative;
  private Double shareholdingPercentage;
}
