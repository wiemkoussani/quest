package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.company.ManualAlertNotification;
import com.africinvest.erp.domain.complianceAlert.AfricinvestEntityRuleAlertNotification;
import com.africinvest.erp.domain.complianceAlert.SubFundRuleAlertNotification;
import com.africinvest.erp.domain.receivable.ManualReceivableNotification;
import com.africinvest.erp.dto.company.ManualAlertNotificationDto;
import com.africinvest.erp.dto.receivable.ManualReceivableNotificationDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfig.class, uses = {
    CommonMapperService.class, AIUserMapper.class, AfricinvestEntityMapper.class,
    ParameterMapper.class, CurrencyMapper.class})

public interface AlertNotificationMapper {


  @Mapping(source = "description", target = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(source = "validator", target = "validator")
  @Mapping(source = "alert.startDate", target = "dueDate")
  @Mapping(source = "alert.endDate", target = "endDate")
  ManualAlertNotificationDto manualAlertNotificationToManualAlertNotificationDto(
      ManualAlertNotification notification);


  @Mapping(source = "description", target = "description", qualifiedByName = "transformTextEditorString")
  @Mapping(source = "validator", target = "validator")
  @Mapping(source = "receivable.fund", target = "fund")
  @Mapping(source = "receivable.company", target = "company")
  @Mapping(source = "receivable.beneficiary", target = "receiver")
  @Mapping(source = "receivable.payer", target = "sender")
  @Mapping(source = "receivable.type", target = "type")
  @Mapping(source = "receivable.paymentDate", target = "paymentDate")
  @Mapping(source = "receivable.invoiceDate", target = "invoiceDate")
  @Mapping(source = "receivable.amount", target = "amount")
  @Mapping(source = "receivable.currency", target = "currency")
  ManualReceivableNotificationDto manualReceivableNotificationToManualReceivableNotificationDto(
      ManualReceivableNotification notification);

  ManualReceivableNotificationDto alertNotificationToAfricinvestEntityRuleAlertNotificationDto(
      AfricinvestEntityRuleAlertNotification notification);

  ManualReceivableNotificationDto alertNotificationToSubFundRuleAlertNotificationDto(
          SubFundRuleAlertNotification notification);

}
