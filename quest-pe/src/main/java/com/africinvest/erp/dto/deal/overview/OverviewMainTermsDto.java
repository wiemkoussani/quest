package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.deal.MainTermDto;
import java.util.ArrayList;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OverviewMainTermsDto {

  private String businessDescription;

  private String soughtTransaction;

  private String descriptionApprovedTransaction;

  private String useOfFunds;

  private String investmentThesis;

  private String impactThesis;

  private String sourcingContext;

  private String identifiedRisk;

  private String shareholdingText;

  private String kpis;

  private String keyStakeholders;

  private String officersAndDirectors;

  private String shareholdersAgr;

  private String loanAgr;

  private ArrayList<MainTermDto> mainTerms = new ArrayList<>();


}
