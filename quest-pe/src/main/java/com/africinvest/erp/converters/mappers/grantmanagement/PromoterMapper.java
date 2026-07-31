package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.AddressMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.dto.grantmanagement.PromoterDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, AddressMapper.class, ParameterMapper.class})
public interface PromoterMapper {

  Contact promoterDtoToContact(PromoterDto promoterDto);

  PromoterDto contactToPromoterDto(Contact contact);

  List<PromoterDto> contactListToPromoterDtoList(List<Contact> contacts);
}
