package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.erp.dto.quartzMail.MailObjectDto;
import org.mapstruct.Mapper;
@Mapper(componentModel = "spring")

public interface MailObjectMapper {
    public MailObjectDto MailObjectToMailObjectDto(MailObject mailObject);
}
