package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.fees.PaymentDetail;
import com.africinvest.erp.dto.commons.PaymentDetailDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {AfricinvestEntityMapper.class, FeesMapper.class})
public interface PaymentDetailMapper {

  PaymentDetailDto paymentDetailToPaymentDetailDto(PaymentDetail paymentDetail);

  PaymentDetail paymentDetailDtoToPaymentDetail(PaymentDetailDto paymentDetailDto);

  List<PaymentDetail> paymentDetailDtoListToPaymentDetailList(List<PaymentDetailDto> paymentDetailDtoList);

  List<PaymentDetailDto> paymentDetailListToPaymentDetailDtoList(List<PaymentDetail> paymentDetailList);

}
