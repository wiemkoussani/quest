package com.africinvest.erp.service.impl.Investor;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.agentic.model.investor.InvestorVehicleModelDTO;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.builder.AfricinvestEntitySummaryBuilder;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.Address;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.investor.KYCInvestor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.AddressDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.dto.investor.InvestorVehicleFilterDto;
import com.africinvest.erp.dto.investor.InvestorVehicleGridDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.AddressRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.followUp.FollowUpRepository;
import com.africinvest.erp.repository.investor.*;
import com.africinvest.erp.repository.specification.InvestorVehicleSpecification;
import com.africinvest.erp.service.ComplianceAlert.IComplianceAlertService;
import com.africinvest.erp.service.Investor.IInvestorVehicleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.chat.IConversationMembersService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.utils.SpecificationUtilsService;
import com.africinvest.utils.constants.PrivilegeLevelsConstants;
import java.util.*;

import jakarta.persistence.EntityNotFoundException;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorVehicleServiceImpl implements IInvestorVehicleService {

  private final InvestorRepository investorRepository;
  private final DocumentRepository documentRepository;
  private final InvestorVehicleRepository investorVehicleRepository;
  private final AddressRepository addressRepository;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final InvestorVehicleMapper investorVehicleMapper;
  private final AddressMapper addressMapper;
  private final AfricinvestEntityMapper africinvestEntityMapper;
  private final LocationMapper locationMapper;
  private final ParameterMapper parameterMapper;
  private final SessionBean sessionBean;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final BankAccountRepository bankRepository;
  private final KYCInvestorRepository kycInvestorRepository;
  private final BenificialOwnerRepository benificialOwnerRepository;
  private final IConversationMembersService conversationMembersService;
  private final IAccessRightsSharingRuleService accessRightsSharingRuleService;
  private final IComplianceAlertService complianceAlertService;
  private final IDocumentService documentService;
  private final DocumentMapper documentMapper;
  private final SpecificationUtilsService specificationUtilsService;
  private final FollowUpRepository followUpRepository;

  private List<String> searchFields = new ArrayList<>(
      Arrays.asList("parentInvestor.investorEntity.name", "name", "type.value", "adress",
          "countries.genericName"));

  @Override
  public ResultListWrapper<InvestorVehicleDto> getVehicleByInvestorId(Long investorId, Integer revisionId,
      int page,
      int itemPerPage) {
    List<InvestorVehicle> investorVehicles = findVehiclesByInvestorFromRepository(investorId, revisionId, page,
        itemPerPage);
    List<InvestorVehicleDto> dto = new ArrayList<>();
    for (InvestorVehicle investorVehicle : investorVehicles) {
      dto.add(investorVehicleMapper.investorVehicleToInvestorVehicleDto(investorVehicle));
    }
    Long count = countVehicles(investorId, revisionId);
    return new ResultListWrapper<>(count, dto);
  }

  @Override
  public List<InvestorVehicleModelDTO> getVehicleByInvestorIdModel(Long investorId) {
    List<InvestorVehicle> investorVehicles = findVehiclesByInvestorFromRepository(investorId, null, 1,
            Integer.MAX_VALUE);
    return investorVehicles.stream()
            .map(investorVehicleMapper::investorVehicleToInvestorVehicleModelDto)
            .toList();

  }

  List<InvestorVehicle> findVehiclesByInvestorFromRepository(Long investorId, Integer revisionId,
      int page,
      int itemPerPage) {
    if (revisionId == null) {
      return investorVehicleRepository
          .findVehicleByInvestor(investorId, PageRequest.of(page - 1, itemPerPage)).getContent();
    } else {
      return investorRepository.findInvestorVehiclesAtSpecificRevision(investorId, revisionId, page,
          itemPerPage);
    }
  }

  Long countVehicles(Long investorId, Integer revisionId) {
    if (revisionId == null) {
      return investorVehicleRepository.countVehicleByInvestor(investorId);
    } else {
      return investorRepository.countInvestorVehiclesAtSpecificRevision(investorId, revisionId);
    }
  }

  @Override
  @Transactional
  public InvestorVehicleDto saveVehicle(InvestorVehicleDto vehicle) {
    Investor investor = investorRepository.findById(vehicle.getParentInvestor().getId()).orElse(null);
    if (investor != null) {
      investor.setAuditField(!investor.getAuditField());
    }
    InvestorVehicle investorVehicle = investorVehicleMapper.investorVehicleDtoToInvestorVehicle(vehicle);
    investorVehicle.setParentInvestor(investor);
    if (investorVehicle.getId() == null) {
      investorVehicle.setCreationDate(new Date());
    } else {
      InvestorVehicle investorVehicleDom = investorVehicleRepository.findById(vehicle.getId()).orElse(null);
      investorVehicle.setAuditField(!investorVehicleDom.getAuditField());
      investorVehicle.setCreationDate(investorVehicleDom.getCreationDate());
      investorVehicle.setDynamicRoleBasedAccessConfiguration(
          investorVehicleDom.getDynamicRoleBasedAccessConfiguration());
      investorVehicle.setConfidential(investorVehicleDom.isConfidential());
      investorVehicle.setInvestorEntity(investorVehicleDom.getInvestorEntity());
      investorVehicle.setDocuments(investorVehicleDom.getDocuments());
    }
    /* save countries */
    Iterator<LocationDto> countryIterator = vehicle.getCountries().iterator();
    Location currentCountry;
    investorVehicle.getCountries().clear(); // if update
    while (countryIterator.hasNext()) {
      currentCountry = locationMapper.locationDtoToLocation(countryIterator.next());
      investorVehicle.getCountries().add(currentCountry);
    }
    /* save placement agent */
    Iterator<AfricinvestEntityDto> placementAgentIterator = vehicle.getPlacementAgent()
        .iterator();
    AfricinvestEntity currentPlacementAgent;
    investorVehicle.getPlacementAgent().clear();
    while (placementAgentIterator.hasNext()) {
      currentPlacementAgent =
          africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(
              placementAgentIterator.next());
      investorVehicle.getPlacementAgent().add(currentPlacementAgent);
    }

    InvestorVehicle finalInvestorVehicle = investorVehicle;
    investorVehicle.getRelations().forEach(relation -> relation.setRelationOwner(finalInvestorVehicle));
    InvestorVehicle savedInvestorVehicle = investorVehicleRepository.save(investorVehicle);
    savedInvestorVehicle.setInvestorEntity(savedInvestorVehicle.getSummary());
    savedInvestorVehicle = investorVehicleRepository.save(savedInvestorVehicle);
    accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.VEHICLE, savedInvestorVehicle.getId());
    saveInvestorVehicleAddress(savedInvestorVehicle, vehicle.getAddresses());
    saveInvestorVehicleAESummary(savedInvestorVehicle);
    if (vehicle.getId() == null) {
      conversationMembersService.addNewConversationToNewInvestorVehicle(savedInvestorVehicle);
    } else {
      conversationMembersService.updateConversationForInvestorVehicle(savedInvestorVehicle);
    }
    return investorVehicleMapper.investorVehicleToInvestorVehicleDto(savedInvestorVehicle);

  }

  public void saveInvestorVehicleAddress(InvestorVehicle investorVehicleToBeSaved, List<AddressDto> investorVehicleAddresses) {

    List<Address> oldAddresses = addressRepository.findAllByInvestorId(investorVehicleToBeSaved.getId());
    deleteUselessAddresses(investorVehicleAddresses, oldAddresses);
    saveVehicleAddresses(investorVehicleToBeSaved, investorVehicleAddresses);
    if (!investorVehicleToBeSaved.getAddresses().isEmpty()) {
      investorVehicleToBeSaved.setFullAddress(investorVehicleToBeSaved.getAddresses().get(0));
    }
  }

  private void deleteUselessAddresses(List<AddressDto> investorVehicleAddresses, List<Address> oldAddresses) {
    List<Address> addressesToDelete = new ArrayList<>();
    if (oldAddresses != null) {
      for (Address oldAddress : oldAddresses) {
        boolean found = false;
        for (AddressDto investorAddress : investorVehicleAddresses) {
          if (investorAddress.getId() != null && investorAddress.getId()
              .equals(oldAddress.getId())) {
            found = true;
            break;
          }
        }
        if (!found) {
          addressesToDelete.add(oldAddress);
        }
      }
      addressRepository.deleteAll(addressesToDelete);
    }
  }

  private void saveVehicleAddresses(InvestorVehicle investorVehicleToBeSaved, List<AddressDto> investorVehicleAddresses) {
    List<Address> addressesToBeSaved = new ArrayList<>();
    if (!investorVehicleAddresses.isEmpty()) {
      investorVehicleAddresses.forEach(addressDto -> {
        if (addressDto.getAddress() != null || addressDto.getType() != null
            || addressDto.getCity() != null || addressDto.getCountry() != null
            || addressDto.getState() != null || addressDto.getZipCode() != null) {
          Address address = addressMapper.addressDtoToAddress(addressDto);
          address.setInvestor(investorVehicleToBeSaved);
          addressesToBeSaved.add(address);
        }
      });
      addressRepository.saveAll(addressesToBeSaved);
      investorVehicleToBeSaved.setAddresses(addressesToBeSaved);

    }
  }

  private void saveInvestorVehicleAESummary(InvestorVehicle investorVehicle) {
    AfricinvestEntitySummary investorSummary = new AfricinvestEntitySummaryBuilder()
        .setId(investorVehicle.getId())
        .setName(investorVehicle.getParentInvestor().getSummary().getName() + "-" + investorVehicle.getName())
        .setType(AfricinvestEntityEnumType.INVESTOR)
        .setSubType(AfricinvestEntityEnumType.VEHICLE.toString())
        .setAfricinvestEntity(investorVehicle)
        .createAfricinvestEntitySummary();
    africinvestEntitySummaryRepository.save(investorSummary);
  }

  @Override
  @Transactional
  public void deleteVehicle(Long vehicleId) {
    if (!investorVehicleRepository.existsById(vehicleId)) {
      throw new EntityNotFoundException("Investor vehicle not found: " + vehicleId);
    }
    conversationMembersService.deleteInvestorVehicleMember(vehicleId);
    bankRepository.deleteWhereEquals("investor.id", vehicleId);
    investorRepository.deleteInvestorEvent(vehicleId);
    deleteKYCInvestor(vehicleId);
    investorRepository.deleteInvestorActivitiesRelatedTo(vehicleId);
    documentRepository.deleteRelatedToBySummaryId(vehicleId);
    followUpRepository.deleteRelatedToBySummaryId(vehicleId);

    complianceAlertService.deleteComplianceAlert(vehicleId, AfricinvestEntityEnumType.VEHICLE);

    investorVehicleRepository.deleteWhereEquals("id", vehicleId);
    africinvestEntitySummaryRepository.deleteWhereEquals("id", vehicleId);
  }
  public void deleteKYCInvestor(Long vehicleId) {
    KYCInvestor kycInvestor = kycInvestorRepository.findByInvestorVehicle(vehicleId);
    if (kycInvestor == null) {
      return;
    }
    benificialOwnerRepository.deleteWhereEquals("kycInvestor.id", kycInvestor.getId());
    kycInvestorRepository.deleteWhereEquals("investorVehicle.id", vehicleId);
  }

  @Override
  public ResultListWrapper<InvestorVehicleDto> getDeletedVehicles(Long id, int page, int itemPerPage) {
    List<InvestorVehicleDto> investorVehicleDtos = new ArrayList<>();
    List<InvestorVehicle> investorVehicles = investorRepository.getRemovedVehicles(id);
    for (InvestorVehicle investorVehicle : investorVehicles) {
      investorVehicleDtos.add(investorVehicleMapper.investorVehicleToInvestorVehicleDto(investorVehicle));
    }
    Long count = Long.valueOf(investorVehicleDtos.size());

    final Page result;
    if (investorVehicleDtos == null || investorVehicleDtos.isEmpty()) {
      result = new PageImpl<>(new ArrayList<>(), PageRequest.of(page, itemPerPage),
          0);
    } else {
      List<?> userSubList = investorVehicleDtos.subList(itemPerPage * (page - 1),
          Math.min(itemPerPage * (page), (investorVehicleDtos.size())));
      result = new PageImpl<>(userSubList, PageRequest.of(page - 1, itemPerPage),
          investorVehicleDtos.size());
    }

    return new ResultListWrapper<InvestorVehicleDto>(count, result.getContent());
  }

  @Override
  @Transactional
  public InvestorVehicleDto getVehicleById(Long vehicleId, Integer revNumber) throws NotFoundException {
    InvestorVehicle investorVehicle = findVehicleFromRepository(vehicleId, revNumber);
    InvestorVehicleDto investorVehicleDto;
    if (investorVehicle != null) {
      investorVehicleDto = investorVehicleMapper.investorVehicleToInvestorVehicleDto(investorVehicle);
    } else {
      throw new NotFoundException("Vehicle not found");
    }

    return investorVehicleDto;
  }

  private InvestorVehicle findVehicleFromRepository(Long vehicleID, Integer revisionNumber) {
    InvestorVehicle investorVehicle;
    if (revisionNumber == null) {
      investorVehicle = investorVehicleRepository.findById(vehicleID).orElse(null);
    } else {
      investorVehicle = investorVehicleRepository.findRevision(vehicleID, revisionNumber).get().getEntity();
    }
    return investorVehicle;
  }


  @Override
  @Transactional
  public ResultListWrapper<InvestorVehicleGridDto> getInvestorVehiclesPage(InvestorVehicleFilterDto filter,
      PageRequest page,
      SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(searchFields);
    Specification<InvestorVehicle> specification = Specification
        .where(new EntitySpecification<>(getInvestorVehicleSpecification(filter), specificationConfig));
    specification = specification.and(
        accessRightsSpecificationService.getInvestorVehicleSpecification(PrivilegeLevelsConstants.LIST_ACCESS));
    List<InvestorVehicle> investorVehicles = investorVehicleRepository.findAll(specification, page).getContent();
    List<InvestorVehicleGridDto> investorVehiclesDto = investorVehicles.stream()
        .map(investorVehicleMapper::investorVehicleToInvestorVehicleGridDto).toList();
    Long count = investorVehicleRepository.count(specification);
    return new ResultListWrapper<>(count, investorVehiclesDto);
  }


  private InvestorVehicleSpecification getInvestorVehicleSpecification(InvestorVehicleFilterDto filter) {
    AIUser currentUser = sessionBean.getUser();
    List<Location> locationDataBase = new ArrayList<>();
    List<Long> locationFilter = new ArrayList<>();
    List<Long> parentInvestors = new ArrayList<>();
    List<Parameter> types = new ArrayList<>();
    for (ParameterDto param : filter.getTypes()) {
      types.add(parameterMapper.parameterDtoToParameter(param));
    }
    for (LocationDto location : filter.getLocations()) {
      locationFilter.add(location.getId());
    }
    locationFilter = specificationUtilsService.getLocationFilter(locationFilter);
    parentInvestors.addAll(filter.getParentInvestors().stream().map(AfricinvestEntityDto::getId).toList());

    return new InvestorVehicleSpecification(currentUser, types, locationFilter, parentInvestors);
  }

  @Override
  @Transactional
  public List<DocumentDto> saveDocuments(Long investorVehicleId, List<DocumentDto> doc) {
    InvestorVehicle investorVehicle = investorVehicleRepository.findById(investorVehicleId).orElse(null);
    investorVehicle.getDocuments().clear();
    for (DocumentDto documentDto : doc) {
      Document document = documentRepository.findById(documentDto.getId()).orElse(null);
      if (document != null) {
        if (documentDto.getDescription() != null) {
          document.setDescription(documentDto.getDescription());
        }
        document.setInvestor(investorVehicle);
        Document nonStagedDoc= documentService.removeStagingTagFromDocument(document);
        if (nonStagedDoc != null) {nonStagedDoc.setDocumentSource(documentMapper.documentSourceDtoToDocumentSource(documentDto.getDocumentSource()));}
        investorVehicle.getDocuments().add(nonStagedDoc);
        if (documentDto.getRelatedTo() != null) {
          Set<AfricinvestEntitySummary> relatedTos = new HashSet<>();
          for (AfricinvestEntityDto africinvestEntityDto: documentDto.getRelatedTo()){
            relatedTos.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntitySummary(africinvestEntityDto));
          }
          document.setRelatedTo(relatedTos);
        }
      }
    }
    investorVehicleRepository.save(investorVehicle);
    return doc;
  }

  @Override
  public Boolean checkNameAndParentInvestorExistence(String name, Long parentInvestorId) {
    Long count = investorVehicleRepository.countByNameAndParentInvestorId(name, parentInvestorId);
    return count > 0;
  }
}
