package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.dto.company.AffiliateDto;
import com.africinvest.erp.dto.company.AffiliateModelDto;
import com.africinvest.erp.dto.company.AffiliateNameDto;
import org.mapstruct.Mapper;

import java.util.List;


@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class})
public interface AffiliateMapper {


  AffiliateDto affiliateToAffiliateDto(Affiliate affiliate);


  Affiliate affiliateDtoToAffiliate(AffiliateDto dto);


  AffiliateNameDto affiliateToAffiliateNameDto(Affiliate affiliate);


  Affiliate affiliateNameDtoToAffiliate(AffiliateNameDto affiliateNameDto);

  AffiliateModelDto affiiateDtoToAffiliateModelDto(AffiliateDto source);

  List<AffiliateModelDto> affiiateDtoListToAffiliateModelDtoList(List<AffiliateDto> affiliates);
}
