package com.africinvest.erp.service.impl.Investor;

import com.africinvest.erp.converters.mappers.AfricinvestEntityMapper;
import com.africinvest.erp.converters.mappers.ContactMapper;
import com.africinvest.erp.converters.mappers.InvestorVehicleMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ContactNameDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.fundRaising.FundRaisingParametersDto;
import com.africinvest.erp.dto.investor.*;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.crm.ContactRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Crm.IActivityParameterService;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.Fund.IFundRaisingService;
import com.africinvest.erp.service.Fund.IFundService;
import com.africinvest.erp.service.Investor.IInvestorParametersService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorParametersServiceImpl implements IInvestorParametersService {

  private final IParameterService parametersService;

  private final IActivityService activityService;

  private final IFundService fundService;

  private final IFundRaisingService fundRaisingService;

  private final ContactRepository contactRepository;

  private final AfricinvestEntityRepository africinvestEntityRepository;

  private final InvestorRepository investorRepository;
  private final InvestorVehicleRepository investorVehicleRepository;

  private final InvestorVehicleMapper investorVehicleMapper;


  private final ContactMapper contactMapper;

  private final AfricinvestEntityMapper africinvestEntityMapper;

  private final IParameterTypesService parameterTypesService;
  private final IAfricinvestEntityService africinvestEntityService;
  private final IActivityParameterService activityParameterService;


  @Override
  @Transactional
  public InvestorParametersDto getInvestorParameters(Long investorId) {
    InvestorParametersDto investorParametersDto = new InvestorParametersDto();
    investorParametersDto.setInvestorCategory(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    investorParametersDto.setActivityType(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.ACTIVITY_TYPE));
    investorParametersDto.setFundRaisingStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_RAISING_STATUS));
    investorParametersDto.setProbabilityOfClosing(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.PROBABILITY_OF_CLOSING));
    investorParametersDto.setRelationRole(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.RELATION_ROLE));
    investorParametersDto.setRelationType(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.RELATION_TYPE));
    investorParametersDto.setInvestorStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_STATUS));
    investorParametersDto.setVehicleType(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.VEHICLE_TYPE));
    investorParametersDto.setRegions(parametersService.getRegions());
    investorParametersDto.setInternalParticipants(activityParameterService.getInternalParticipantsList());
    investorParametersDto.setExternalParticipants(activityParameterService.getExternalParticipantsList());
    investorParametersDto.setRelatedTo(activityParameterService.getRelatedToList());
    investorParametersDto.setActivityOwner(activityParameterService.getActivityOwnersList());
    investorParametersDto.setFunds(fundService.getFundList(""));
    investorParametersDto.setFundRaisings(fundRaisingService.getFundRaisings(investorId));
    investorParametersDto.setRelationsNamesList(getRelationsNames());
    investorParametersDto.setVehicles(getvehicles(investorId));
    investorParametersDto.setContacts(getInvestorContactsParam());

    return investorParametersDto;
  }

  private List<ContactNameDto> getInvestorContactsParam() {
    List<Contact> contacts;
    List<ContactNameDto> param = new ArrayList<>();
    contacts = contactRepository.findAllByDisabledFalseAndMainMailNotNullAndEmployeeNotNull();
    for (Contact contact : contacts) {
      param.add(contactMapper.contactToContactNameDto(contact));
    }
    return param;
  }

  private List<AfricinvestEntityDto> getRelationsNames() {
    List<AfricinvestEntityDto> relationsNamesList = new ArrayList<>();
    List<AfricinvestEntity> africinvestEntity = africinvestEntityRepository.findAll();
    for (AfricinvestEntity entity : africinvestEntity) {
      if (entity instanceof Contact) {
        relationsNamesList.add(africinvestEntityMapper.africinvestEntityToAfricinvestEntityDto(entity));
      }
    }
    return relationsNamesList;
  }

  @Override
  public List<InvestorVehicleDto> getvehicles(Long investorId) {
    List<InvestorVehicleDto> vehiclesDto = new ArrayList<>();
    List<InvestorVehicle> investorVehicles;
    Investor investor = investorRepository.findById(investorId).orElse(null);
    if (investor != null) {
      investorVehicles = investorVehicleRepository.findVehiclesByInvestor(investor.getId());
      for (InvestorVehicle investorVehicle : investorVehicles) {
        vehiclesDto.add(investorVehicleMapper.investorVehicleToInvestorVehicleDto(investorVehicle));
      }
    }
    return vehiclesDto;
  }

  @Override
  public InvestorSearchParameterDto getInvestorSearchParameterDto() {
    InvestorSearchParameterDto investorSearchParameterDto = new InvestorSearchParameterDto();
    investorSearchParameterDto.setCategories(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    investorSearchParameterDto.setRegions(parametersService.getRegions());
    return investorSearchParameterDto;

  }

  @Override
  public InvestorProfileParametersDto getInvestorProfileParameters() {
    InvestorProfileParametersDto investorsParameters = new InvestorProfileParametersDto();
    investorsParameters.setInvestorCategory(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.INVESTOR_CATEGORY));
    investorsParameters.setRegions(parametersService.getRegions());

    return investorsParameters;
  }

  @Override
  public VehicleParametersDto getVehicleParameters() throws InterruptedException {
    VehicleParametersDto vehicleParameters = new VehicleParametersDto();
    vehicleParameters.setVehicleType(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.VEHICLE_TYPE));
    vehicleParameters.setInvestors(africinvestEntityService.getFoundParentInvestor());
    return vehicleParameters;
  }

  @Override
  @Transactional
  public FundRaisingParametersDto getFundRaisingParameters(Long investorId) {
    FundRaisingParametersDto fundRaisingParameters = new FundRaisingParametersDto();
    fundRaisingParameters.setFundRaisingStatus(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.FUND_STATUS));
    fundRaisingParameters.setTemperature(
        parametersService.getOrderedCollectionByType(ParameterTypeEnum.HOT_DEAL));
    // -----------------------------------------------------------------------

    return fundRaisingParameters;
  }

  @Override
  @Transactional
  public InvestorRelationParametesDto getRelationParameters() {
    InvestorRelationParametesDto parameters = new InvestorRelationParametesDto();
    parameters.setRelationRole(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.RELATION_ROLE));
    parameters.setRelationType(
        parameterTypesService.getCollectionByType(ParameterTypeEnum.RELATION_TYPE));
    parameters.setFunds(fundService.getFundList(""));

    return parameters;
  }

  @Override
  @Transactional
  public BankAccountParametersDto getBankAccountParameters(Long investorId) {
    BankAccountParametersDto parameters = new BankAccountParametersDto();
    parameters.setFundRaisings(fundRaisingService.getFundRaisings(investorId));
    return parameters;
  }

  @Override
  @Transactional
  public BankAccountParametersDto getVehicleBankAccountParameters(Long investorVehicleId) {
    BankAccountParametersDto parameters = new BankAccountParametersDto();
    parameters.setFundRaisings(fundRaisingService.getVehicleFundRaisings(investorVehicleId));
    return parameters;
  }


  @Override
  public InvestorContactParametersDto getContactParameters() {
    InvestorContactParametersDto parameters = new InvestorContactParametersDto();
    parameters.setContacts(getInvestorContactsParam());
    parameters.setFunds(fundService.getFundList(""));
    return parameters;
  }

  @Override
  public List<String> getCategories() {
    List<String> types = new ArrayList<>();
    for (ParameterDto param : parameterTypesService.getCollectionByType(
        ParameterTypeEnum.INVESTOR_CATEGORY)) {
      types.add(param.getValue());
    }
    return types;
  }

}
