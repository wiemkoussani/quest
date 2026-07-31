package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.agentic.model.investor.InvestorVehicleModelDTO;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.formBuilder.SubmittedFormMapper;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {RelationMapper.class, ParameterMapper.class,
    AfricinvestEntityMapper.class, AIUserMapper.class,
    ContactMapper.class, SubmittedFormMapper.class,
    LocationMapper.class, DocumentMapper.class, AddressMapper.class, InvestorMapper.class})
public abstract class InvestorVehicleMapper {

  @Autowired
  protected AddressMapper addressMapper;
  @Autowired
  protected AfricinvestEntityMapper africinvestEntityMapper;
  @Autowired
  protected AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  @Autowired
  protected InvestorVehicleRepository investorVehicleRepository;

  @Mapping(target = "kyc", source = "kycInvestor")
  @Mapping(target = "fullAddress", source = "investorVehicle", qualifiedByName = "getFullAddressFromInvestorVehicle")
  @Mapping(target = "investorEntity", ignore = true)
  @Mapping(target = "investorEntityType", ignore = true)
  @Mapping(target = "investorOwners", ignore = true)
  @Mapping(target = "parentInvestor", source = "investorVehicle", qualifiedByName = "getParentInvestor")
  public abstract InvestorVehicleDto investorVehicleToInvestorVehicleDto(InvestorVehicle investorVehicle);

  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "placementAgent", ignore = true)
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "fullAddress", ignore = true)
  @Mapping(target = "shortName", ignore = true)
  @Mapping(target = "institutionName", ignore = true)
  @Mapping(target = "investorEntity", ignore = true)
  @Mapping(target = "investorEntityType", ignore = true)
  @Mapping(target = "investorOwners", ignore = true)
  @Mapping(target = "parentInvestor", ignore = true)
  public abstract InvestorVehicle investorVehicleDtoToInvestorVehicle(InvestorVehicleDto investorVehicle);

  @Mapping(target = "type", source = "type.value")
  @Mapping(target = "parentInvestor", source = "parentInvestor.investorEntity.name")
  @Mapping(target = "owners", source = "owners", qualifiedByName = "mapOwnerNames")
  @Mapping(target = "address", source = "fullAddress.address")
  @Mapping(target = "city", source = "fullAddress.city")
  @Mapping(target = "state", source = "fullAddress.state")
  @Mapping(target = "country", source = "fullAddress.country.genericName")
  public abstract InvestorVehicleModelDTO investorVehicleToInvestorVehicleModelDto(InvestorVehicle investorVehicle);

  @Named("mapOwnerNames")
  public List<String> mapOwnerNames(List<AIUser> owners) {
    if (owners == null) return List.of();
    return owners.stream()
            .map(u -> u.getFirstName() + " " + u.getLastName())
            .toList();
  } ;

  @Named("getFullAddressFromInvestorVehicle")
  AddressDto getFullAddressFromInvestorVehicle(InvestorVehicle investorVehicle) {
    if (investorVehicle.getFullAddress() != null) {
      return addressMapper.addressToAddressDto(investorVehicle.getFullAddress());
    } else {
      return new AddressDto();
    }
  }

  @Mapping(target = "investorVehicles", source = "investor", qualifiedByName = "getInvestorVehicles")
  public abstract InvestorNameVehiclesDto investorToInvestorNameVehiclesDto(Investor investor);

  @Mapping(target = "category", source = "investorCategory")
  @Mapping(target = "parentInvestor", source = "investorVehicle", qualifiedByName = "getParentInvestor")
  public abstract InvestorVehicleGridDto investorVehicleToInvestorVehicleGridDto(InvestorVehicle investorVehicle);

  public abstract InvestorVehicleNameDto investorVehicleToInvestorVehicleNameDto(InvestorVehicle investorVehicle);


  @Named("getParentInvestor")
  AfricinvestEntityDto getParentInvestor(InvestorVehicle investorVehicle) {
    if (investorVehicle.getParentInvestor() != null) {
      return africinvestEntityMapper.africinvestEntitySummaryToAfricinvestEntityDto(
          africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(investorVehicle.getParentInvestor().getId()));
    } else {
      return new AfricinvestEntityDto();
    }
  }

  @Named("getInvestorVehicles")
  List<InvestorVehicleDto> getInvestorVehicles(Investor investor) {
    List<InvestorVehicle> vehicles = investorVehicleRepository.findVehiclesByInvestor(investor.getId());
    return vehicles.stream().map(this::investorVehicleToInvestorVehicleDto).toList();

  }

  @Mapping(target = "countries", ignore = true)
  @Mapping(target = "placementAgent", ignore = true)
  @Mapping(target = "documents", ignore = true)
  @Mapping(target = "submittedForm", ignore = true)
  @Mapping(target = "fullAddress", ignore = true)
  @Mapping(target = "shortName", ignore = true)
  @Mapping(target = "institutionName", ignore = true)
  @Mapping(target = "investorEntity", ignore = true)
  @Mapping(target = "investorEntityType", ignore = true)
  @Mapping(target = "investorOwners", ignore = true)
  @Mapping(target = "parentInvestor", ignore = true)
  public abstract InvestorVehicle investorVehicleMemberDtoToInvestorVehicle(InvestorVehicleMemberDto investorVehicleMemberDto);

  @Named("investorVehicleToInvestorVehicleMemberDto")
  @Mapping(target = "kyc", ignore = true)
  @Mapping(target = "fullAddress", ignore = true)
  @Mapping(target = "investorEntity", ignore = true)
  @Mapping(target = "investorEntityType", ignore = true)
  @Mapping(target = "investorOwners", ignore = true)
  @Mapping(target = "parentInvestor", source = "investorVehicle", qualifiedByName = "getParentInvestor")
  public abstract InvestorVehicleMemberDto investorVehicleToInvestorVehicleMemberDto(InvestorVehicle investorVehicle);
}
