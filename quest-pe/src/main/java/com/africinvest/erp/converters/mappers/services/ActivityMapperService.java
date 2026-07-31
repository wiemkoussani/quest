package com.africinvest.erp.converters.mappers.services;


import com.africinvest.erp.converters.mappers.FundMapper;
import com.africinvest.erp.converters.mappers.InvestorMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ActivityMapperService {


  @Autowired
  private FundMapper fundMapper;
  @Autowired
  private InvestorMapper investorMapper;

  @Named("relatedToFundDto")
  public List<FundNameDto> relatedToFundDto(Set<AfricinvestEntitySummary> relatedToList) {
    List<FundNameDto> fundsDto = new ArrayList<FundNameDto>();
    for (AfricinvestEntitySummary relatedToItem : relatedToList) {
      if (AfricinvestEntityEnumType.FUND.equals(relatedToItem.getType())) {
        fundsDto.add(fundMapper.africinvestEntitySummaryToFundNameDto(relatedToItem));
      }
    }
    return fundsDto;
  }

  @Named("relatedToInvestorDto")
  public List<InvestorNameDto> relatedToInvestorDto(Set<AfricinvestEntitySummary> relatedToList) {
    List<InvestorNameDto> investorsDto = new ArrayList<InvestorNameDto>();
    for (AfricinvestEntitySummary relatedToItem : relatedToList) {
      if (AfricinvestEntityEnumType.INVESTOR.equals(relatedToItem.getType())) {
        investorsDto.add(investorMapper.africinvestEntitySummaryToInvestorNameDto(relatedToItem));
      }
    }
    return investorsDto;
  }

}
