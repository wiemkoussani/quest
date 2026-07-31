package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.event.EventModelDTO;
import com.africinvest.erp.agentic.model.fundRaising.FundRaisingModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.fund.Action;
import com.africinvest.erp.domain.fund.Event;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.dto.fundRaising.*;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;


@Mapper(config = GlobalMapperConfig.class, uses = {FundMapper.class, InvestorMapper.class, InvestorVehicleMapper.class,
    ParameterMapper.class,
    AIUserMapper.class, CompanyMapper.class, ContactMapper.class,
    LocationMapper.class, AfricinvestEntityMapper.class, DocumentMapper.class})
public abstract class FundRaisingMapper {

  @Autowired
  protected CompanyRepository companyRepository;
  @Autowired
  protected ContactRepository contactRepository;

  @Mapping(target = "fundRaisingName", source = "fund", qualifiedByName = "createFundRaisingName")
  @Mapping(target = "temperature", source = "temperature", qualifiedByName = "parameterToOrderedParameterDto")
  @Mapping(target = "source", source = "source", qualifiedByName = "aiUserToSimpleAIUserDto")
  public abstract FundRaisingDto fundRaisingToFundRaisingDto(FundRaising fund);


  @Mapping(target = "placementAgent", ignore = true)
  @Mapping(target = "actions", ignore = true)
  @Mapping(target = "leadContacts", ignore = true)
  @Mapping(target = "source", ignore = true)
  public abstract FundRaising fundRaisingDtoToFundRaising(FundRaisingDto fRaisingDto);


  public abstract FundRaising fundRaisingInvestorDtoToFundRaising(FundRaisingInvestorDto fundRaisingInvestorDto);


  @Mapping(target = "fundRaisingName", source = "fundRaising", qualifiedByName = "createFundRaisingName")
  public abstract FundRaisingInvestorDto fundRaisingToFundRaisingInvestorDto(FundRaising fundRaising);


  public abstract EventDto eventToEventDto(Event event);

  @Mapping(target = "documents", ignore = true)
  public abstract Event eventDtoToEvent(EventDto eventDto);


  @Mapping(target = "end", source = "endDate")
  @Mapping(target = "start", source = "startDate")
  @Mapping(target = "title", source = "eventName")
  @Mapping(target = "type", constant = "EVENT")
  public abstract EventCalendarDto eventToEventCalendarDto(Event event);


  @Mapping(target = "fund", source = "fundName")
  public abstract FundRaisingNameDto fundRaisingToFundRaisingNameDto(FundRaising fundRaising);


  @Mapping(target = "fundRaisingName", source = "fundRaising", qualifiedByName = "createFundRaisingName")
  @Mapping(target = "temperature", source = "temperature", qualifiedByName = "parameterToOrderedParameterDto")
  @Mapping(target = "source", source = "source", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "placementAgent", ignore = true)
  @Mapping(target = "actions", ignore = true)
  @Mapping(target = "leadContacts", ignore = true)
  @Named("fundRaisingToFundRaisingIgnoreDto")
  public abstract FundRaisingDto fundRaisingToFundRaisingIgnoreDto(FundRaising fundRaising);

  @Mapping(target = "fundRaisingName", source = "fundRaising", qualifiedByName = "createFundRaisingName")
  @Mapping(target = "temperature", source = "temperature", qualifiedByName = "parameterToOrderedParameterDto")
  @Mapping(target = "source", source = "source", qualifiedByName = "aiUserToSimpleAIUserDto")
  @Mapping(target = "actions", source = "actions", qualifiedByName = "actionToActionIgnoreUserDto")
  @Named("fundRaisingToFundRaisingGridDto")
  public abstract FundRaisingGridDto fundRaisingToFundRaisingGridDto(FundRaising fundRaising);

  @Mapping(target = "temperature", ignore = true)
  @Mapping(target = "source", ignore = true)
  @Named("fundRaisingToFundRaisingDetailsDto")
  public abstract FundRaisingDto fundRaisingToFundRaisingDetailsDto(FundRaising fundRaising);

  public abstract FundRaisingSnapshotDto fundRaisingToFundRaisingSnapshotDto(FundRaising fundRaising);

  @Named("createFundRaisingName")
  protected String createFundRaisingName(FundRaising fr) {
    String investorName = "";
    if (fr.getInvestor() != null && fr.getInvestor().getInvestorEntityType() != null) {

      AfricinvestEntity entity = fr.getInvestor().getInvestorEntity().getAfricinvestEntity();
      if (entity.getSummary().getType().equals(AfricinvestEntityEnumType.COMPANY) ||
          entity.getSummary().getType().equals(AfricinvestEntityEnumType.CONTACT)) {
        investorName = entity.getSummary().getName();
      }
      return fr.getFundName().getName() + "_" + investorName;

    }
    if (fr.getInvestorVehicle() != null) {
      return fr.getFundName().getName() + "_" + fr.getInvestorVehicle().getName();

    }
    return fr.getFundName().getName();
  }

  @Mapping(source = "fundName.name",                target = "fundName")
  @Mapping(source = "investor.investorEntity.name", target = "investorName")
  @Mapping(source = "investor.investorEntityType",  target = "investorEntityType")
  @Mapping(source = "investorVehicle.name",         target = "investorVehicleName")
  @Mapping(source = "fundRaisingStatus.value",      target = "fundRaisingStatus")
  @Mapping(source = "temperature.value",            target = "temperature")
  @Mapping(target = "internalLeads",  expression = "java(mapInternalLeads(fundRaising))")
  @Mapping(target = "nextAction",     expression = "java(mapNextAction(fundRaising))")
  @Mapping(source = "placementAgent",            target = "placementAgent")
  public abstract FundRaisingModelDTO fundRaisingToFundRaisingModelDTO(FundRaising fundRaising);

  public abstract List<FundRaisingModelDTO> fundRaisingsToFundRaisingModelDTOs(List<FundRaising> fundRaisings);

  protected List<String> mapInternalLeads(FundRaising fr) {
    if (fr.getSource() == null) return List.of();
    return fr.getSource().stream()
            .map(user -> user.getFirstName() + " " + user.getLastName())
            .toList();
  }

  /**
   * Returns the comment of the nearest upcoming action (by actionDate).
   * Falls back to note if comment is blank, then null if no actions exist.
   */
  protected String mapNextAction(FundRaising fr) {
    if (fr.getActions() == null || fr.getActions().isEmpty()) return null;

    return fr.getActions().stream()
            .filter(a -> a.getActionDate() != null)
            .min(java.util.Comparator.comparing(Action::getActionDate))
            .map(a -> {
              if (a.getComment() != null && !a.getComment().isBlank()) {
                return a.getComment();
              }
              return a.getNote(); // fallback to note if comment is empty
            })
            .orElse(null);
  }

  @Mapping(source = "users", target = "internalParticipants")

  public abstract EventModelDTO eventToEventModelDTO(Event event);

}
