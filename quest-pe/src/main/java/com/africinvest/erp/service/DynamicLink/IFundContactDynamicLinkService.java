package com.africinvest.erp.service.DynamicLink;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.dto.fund.FundContactsDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.service.Fund.IFundContactDynamicLinkEntityTypeEnum;

import java.util.List;

public interface IFundContactDynamicLinkService
    extends IFundContactDynamicLinkEntityTypeEnum, IFundContactDynamicLinkEntity {

  void createDynamicLinkForContactsAndFundAndInvestor(
      FundContactsDto fundContactsDto,
      FundContacts fundContacts,
      List<Contact> contactList,
      Investor investor,
      Fund fund,
      String linkType,
      String linkSubType,
      String entityName,
      String typeIdentifier,
      AfricinvestEntityEnumType entityType);

  String getEntityForContact(FundContactsDto fundContactsDto);
}
