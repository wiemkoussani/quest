package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, FundMapper.class, ParameterMapper.class, CompanyMapper.class,
    FundCashflowMapper.class, CurrencyMapper.class, AfricinvestEntityMapper.class, AfricInvestEntityCommonDetailsMapper.class, CapitalCallAndDistMapper.class})
public interface ReceivableMapper {
  @Mapping(target = "paymentDate", source = "paymentDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "invoiceDate", source = "invoiceDate", qualifiedByName = "convertDateToTimestamp")
  @Mapping(target = "distribution", source = "capitalCallAndDist")
  ReceivableDto receivableToReceivableDto(Receivable receivable);
}
