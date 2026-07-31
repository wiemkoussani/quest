package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.domain.quartzMail.MailObject;
import com.africinvest.utils.mailing.Mail;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MailMapper {
    public MailObject MailToMailObject(Mail mail);
    public Mail MailObjectToMail(MailObject mailObject);
}
