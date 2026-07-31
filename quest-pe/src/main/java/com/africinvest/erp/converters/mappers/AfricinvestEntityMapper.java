package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.commun.AfricinvestEntityModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricInvestEntityCommonDetailsDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.OutlookTagsDto;
import com.africinvest.erp.dto.relations.EntityRelatedDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import java.util.List;
import org.hibernate.proxy.HibernateProxy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.transaction.annotation.Transactional;

@Mapper(config = GlobalMapperConfig.class)
public interface AfricinvestEntityMapper {


  AfricinvestEntity africinvestEntityDtoToAfricinvestEntity(AfricinvestEntityDto dto);


  @Mapping(source = "africinvestEntitySummary", target = "subType", qualifiedByName = "getSubTypeFromAfricinvestEntitySummary")
  AfricinvestEntityDto africinvestEntitySummaryToAfricinvestEntityDto(
      AfricinvestEntitySummary africinvestEntitySummary);

  List<AfricinvestEntityDto> africinvestEntitySummaryListToAfricinvestEntityDtoList(
      List<AfricinvestEntitySummary> africInvestEntitySummaries);


  @Named("africinvestEntitySummaryToSoftAfricinvestEntityDto")
  @Mapping(target = "subType", ignore = true)
  AfricinvestEntityDto africinvestEntitySummaryToSoftAfricinvestEntityDto(
      AfricinvestEntitySummary africinvestEntitySummary);


  AfricinvestEntity africinvestEntitySummaryToAfricinvestEntity(
      AfricinvestEntitySummary africinvestEntitySummary);


  AfricinvestEntitySummary africinvestEntityDtoToAfricinvestEntitySummary(
      AfricinvestEntityDto africinvestEntityDto);

  @Mapping(source = "africinvestEntitySummary", target = "subType", qualifiedByName = "getSubTypeFromAfricinvestEntitySummary")
  OutlookTagsDto africinvestEntitySummaryToOutlookTagsDto(AfricinvestEntitySummary africinvestEntitySummary);

  @Mapping(source = "africinvestEntitySummary", target = "subType", qualifiedByName = "getSubTypeFromAfricinvestEntitySummary")
  List<OutlookTagsDto> africinvestEntitySummaryListToOutlookTagsDtoList(List<AfricinvestEntitySummary> africInvestEntitySummaries);

  @Mapping(source = "id", target = "entityRelatedId")
  @Mapping(source = "type", target = "entityRelatedType")
  EntityRelatedDto africinvestEntitySummaryToEntityRelatedDto(AfricinvestEntitySummary africinvestEntitySummary);

  default AfricInvestEntityCommonDetailsDto africInvestEntityToAfricInvestEntity(AfricinvestEntity africInvestEntity) {
    if (africInvestEntity == null) {
      return null;
    }

    AfricInvestEntityCommonDetailsDto africInvestEntityCommonDetailsDto = new AfricInvestEntityCommonDetailsDto();

    africInvestEntityCommonDetailsDto.setId(africInvestEntity.getId());

    if (africInvestEntity instanceof HibernateProxy proxy) {
      africInvestEntity = (AfricinvestEntity) proxy.getHibernateLazyInitializer()
          .getImplementation();
    }

    if (africInvestEntity instanceof Investor investor) {
      String investorName = africInvestEntity.getSummary().getName();
      africInvestEntityCommonDetailsDto.setName(investorName);
      africInvestEntityCommonDetailsDto.setShortName(investor.getShortName());
      africInvestEntityCommonDetailsDto.setType(africInvestEntity.getSummary().getType());
    } else if (africInvestEntity instanceof Company company) {
      africInvestEntityCommonDetailsDto.setName(company.getName());
      africInvestEntityCommonDetailsDto.setShortName(company.getShortName());
      africInvestEntityCommonDetailsDto.setDynamicCompanyStatus(company.getDynamicCompanyStatus());
      africInvestEntityCommonDetailsDto.setType(africInvestEntity.getSummary().getType());
    } else if (africInvestEntity instanceof Contact contact) {
      africInvestEntityCommonDetailsDto.setName(contact.getFirstName() + " " + contact.getLastName());
      africInvestEntityCommonDetailsDto.setShortName(contact.getFirstName() + " " + contact.getLastName());
    } else if (africInvestEntity instanceof AIUser user) {
      africInvestEntityCommonDetailsDto.setName(user.getFirstName() + " " + user.getLastName());
      africInvestEntityCommonDetailsDto.setShortName(user.getFirstName() + " " + user.getLastName());
    } else if (africInvestEntity instanceof Tag tag) {
      africInvestEntityCommonDetailsDto.setName(tag.getValue());
    } else if (africInvestEntity instanceof Fund fund) {
      africInvestEntityCommonDetailsDto.setName(fund.getName());
      africInvestEntityCommonDetailsDto.setShortName(fund.getShortName());
      africInvestEntityCommonDetailsDto.setType(africInvestEntity.getSummary().getType());
    } else if (africInvestEntity instanceof FundRaising fundRaising) {
      if (fundRaising.getFundName() != null && fundRaising.getInvestor() != null) {
        String investorName = fundRaising.getInvestor().getSummary().getName();
        africInvestEntityCommonDetailsDto.setName(fundRaising.getFundName().getName() + "_" + investorName);
        africInvestEntityCommonDetailsDto.setShortName(fundRaising.getFundName().getShortName() + "_" + investorName);
      }
    }

    return africInvestEntityCommonDetailsDto;
  }

  public AfricinvestEntity africInvestEntityCommondetailsDtoToAfricInvestEntity(
      AfricInvestEntityCommonDetailsDto africinvestEntityCommonDetailsDto);

  @Named("africinvestEntityToAfricinvestEntityDtowithNoExtraDetails")
  @Transactional
  default AfricinvestEntityDto africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
      AfricinvestEntity africinvestEntity) {
    if (africinvestEntity == null) {
      return null;
    }
    AfricinvestEntityDto dto = new AfricinvestEntityDto();
    if (africinvestEntity.getSummary() != null) {
      dto.setName(africinvestEntity.getSummary().getName());
    }
    if (africinvestEntity.getId() != null) {
      dto.setId(africinvestEntity.getId());
    }
    if (africinvestEntity instanceof InvestorVehicle investorVehicle) {
      dto.setName(investorVehicle.getName());
      dto.setType(AfricinvestEntityEnumType.VEHICLE);
    } else if (africinvestEntity instanceof Investor investor) {
      String name = investor.getSummary().getName();
      dto.setName(name);
      dto.setType(AfricinvestEntityEnumType.INVESTOR);
    } else if (africinvestEntity instanceof Company company) {
      dto.setName(company.getShortName());
      dto.setType(AfricinvestEntityEnumType.COMPANY);
      dto.setCategory(company.getCategory());
    } else if (africinvestEntity instanceof OtherCompany otherCompany) {
      dto.setName(otherCompany.getName());
      dto.setType(AfricinvestEntityEnumType.OTHER_COMPANY);
    } else if (africinvestEntity instanceof Contact contact) {
      String contactName = contact.getFirstName() + " " + contact.getLastName();

      dto.setName(contactName);
      dto.setType(AfricinvestEntityEnumType.CONTACT);
    } else if (africinvestEntity instanceof AIUser user) {
      dto.setName(user.getFirstName() + " " + user.getLastName());
      dto.setType(AfricinvestEntityEnumType.USER);
    } else if (africinvestEntity instanceof Tag tag) {
      dto.setName(tag.getValue());
      dto.setType(AfricinvestEntityEnumType.TAG);
    } else if (africinvestEntity instanceof Fund fund) {
      dto.setName(fund.getShortName());
      dto.setType(AfricinvestEntityEnumType.FUND);
    } else if (africinvestEntity instanceof FundRaising fundRaising) {
      String investorName = fundRaising.getInvestor().getInvestorEntity().getName();
      dto.setName(fundRaising.getFundName().getShortName() + "_" + investorName);
      dto.setType(AfricinvestEntityEnumType.FUNDRAISING);
    } else if (africinvestEntity instanceof SPV spv) {
      dto.setName(spv.getShortName());
      dto.setType(AfricinvestEntityEnumType.SPV);
    }
    dto.setSubType(africinvestEntity.getEntitySubType());
    return dto;
  }

  default AfricinvestEntityDto africinvestEntityToAfricinvestEntityDto(
      AfricinvestEntity africinvestEntity) {
    if (africinvestEntity == null) {
      return null;
    }
    AfricinvestEntityDto dto = africinvestEntityToAfricinvestEntityDtowithNoExtraDetails(
        africinvestEntity);
    if (africinvestEntity instanceof Contact contact) {
      dto.setExtraDetails(new ContactExtraDetails(contact));
    } else if (africinvestEntity instanceof AIUser user) {
      dto.setExtraDetails(new UserExtraDetails(user));
    } else if (africinvestEntity instanceof Fund fund) {
      dto.setExtraDetails(new FundExtraDetails(fund));
    }
    return dto;
  }

  @Named("getSubTypeFromAfricinvestEntitySummary")
  default String getSubTypeFromAfricinvestEntitySummary(
      AfricinvestEntitySummary africinvestEntitySummary) {
    if (AfricinvestEntityEnumType.COMPANY.equals(africinvestEntitySummary.getType()) ||
        AfricinvestEntityEnumType.CONTACT.equals(africinvestEntitySummary.getType()) ||
        AfricinvestEntityEnumType.INVESTOR.equals(africinvestEntitySummary.getType())) {
      return africinvestEntitySummary.getSubType();
    } else if (africinvestEntitySummary.isActive()) {
      AfricinvestEntity ae = africinvestEntitySummary.getAfricinvestEntity();
      return ae != null ? africinvestEntitySummary.getAfricinvestEntity().getEntitySubType() : null;
    }
    return null;
  }

  @Named("getNameFromAfricinvestEntity")
  default String getNameFromAfricinvestEntity(AfricinvestEntity africinvestEntity) {
    return africinvestEntityToAfricinvestEntityDto(africinvestEntity).getName();
  }

  public abstract AfricinvestEntityModelDTO africinvestEntityToAfricinvestEntityModelDTO(
      AfricinvestEntity africinvestEntity);
}

