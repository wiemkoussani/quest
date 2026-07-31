package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.domain.parameter.*;
import com.africinvest.erp.dto.parameter.ConfigurationTreeDto;
import com.africinvest.erp.enumerations.ConfigurableOverviewFieldsEnum;
import com.africinvest.erp.repository.committee.CommitteeOperationRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateParameterRepository;
import com.africinvest.erp.repository.impactData.AccidentIndicatorRepository;
import com.africinvest.erp.repository.parameter.*;
import com.africinvest.erp.repository.position.PositionFieldsRepository;
import com.africinvest.erp.service.Parameter.*;
import com.africinvest.erp.service.edm.IEdmService;
import com.africinvest.erp.service.timeSheet.ITimeSheetService;
import com.africinvest.utils.CollectionUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class ConfigurationTreeDeleteServiceImpl implements IConfigurationTreeDeleteService {


  final IParameterService paramService;
  final AccidentIndicatorRepository accidentIndicatorRepository;
  final IUnitService unitService;
  final ITimeSheetService timeSheetService;
  private final MeetingCategoryService meetingCategoryService;
  private final FundStatusParameterRepository fundStatusParameterRepository;
  private final ParameterRepository parameterRepository;
  private final IIndustryService industryService;
  private final IGroupIndustryService groupService;
  private final ForexRepository forexRepo;
  private final RatesRepository ratesRepo;
  private final CountryRepository countryRepository;
  private final ISubRegionService subRegionService;
  private final FinancialTypeRepository financialTypeRepo;
  private final RegionRepository regionRepo;
  private final SectorRepository sectorRepo;
  private final SubIndustryRepository subRepo;
  private final CurrencyRepository currencyRepo;
  private final OfficeRepository officeRepository;
  private final InvestementCashflowTypeRepository investementCashflowTypeRepo;
  private final IEdmService edmService;
  private final InvestorCashflowTypeRepository investorCashflowTypeRepo;
  private final IICApprovalInstrumentTypeService icApprovalInstrumentTypeService;
  private final OtherParameterRepository otherParameterRepository;
  private final CommitteeOperationRepository committeeOperationRepository;
  private final ConfigurableOverviewFieldsRepository configurableOverviewFieldsRepository;
  private final EnvironmentOverviewFieldsRepository environmentOverviewFieldsRepository;
  private final EnvironmentOverviewFieldsConfigurationEnvironmentFieldsRepository environmentOverviewFieldsConfigurationEnvironmentFieldsRepository;
  private final IGrantBenefitNameTypeService grantBenefitNameTypeService;
  private final DelegationRepository delegationRepository;
  private final IGovernorateRepository governorateRepository;
  private final CompanyKeyDateParameterRepository companyKeyDateParameterRepository;
    private final PositionFieldsRepository positionFieldsRepository;
    private final CashflowFieldsRepository cashflowFieldsRepository;



    @Override
  public void deleteOldTreeData(ConfigurationTreeDto tree) {
    deleteCommitteeTreeData(tree);

    deleteLocations(tree);

    deleteSectorGics(tree);

    deleteDealTreeData(tree);

    deleteCurrencyTreeData(tree);

    if (!tree.getDeletedParameters().isEmpty()) {
      parameterRepository.deleteParameters(tree.getDeletedParameters());
    }

    //general
    if (!tree.getDeletedOffices().isEmpty()) {
      officeRepository.deleteOffices(tree.getDeletedOffices());
    }
    //company
    if (!tree.getDeletedFinancialTypes().isEmpty()) {
      financialTypeRepo.deleteFinancialTypes(tree.getDeletedFinancialTypes());
    }
    //status
    if (!tree.getDeletedFundStatusParameter().isEmpty()) {
      fundStatusParameterRepository.deleteFundStatus(tree.getDeletedFundStatusParameter());
    }
    //cashflow
    if (!tree.getDeletedInvestementCashflowType().isEmpty()) {
      investementCashflowTypeRepo.deleteInvestementCashflowType(
          tree.getDeletedInvestementCashflowType());
    }
        //cashflow fields
        if (!tree.getDeletedCashflowField().isEmpty()) {
            cashflowFieldsRepository.deleteCashflowFields(
                    tree.getDeletedCashflowField());
        }
      //position
      if (!tree.getDeletedPositionField().isEmpty()) {
          positionFieldsRepository.deletePositionFields(tree.getDeletedPositionField());

      }
    //investor
    if (!tree.getDeletedInvestorCashflowType().isEmpty()) {
      investorCashflowTypeRepo.deleteInvestorCashflowType(tree.getDeletedInvestorCashflowType());
    }
    //esg
    if (!tree.getDeletedAccidentIndicator().isEmpty()) {
      accidentIndicatorRepository.deleteAccidentIndicators(tree.getDeletedAccidentIndicator());
    }
    //document
    ArrayList<Long> deletedDocumentCategories = tree.getDeletedDocumentCategories();
    if (!deletedDocumentCategories.isEmpty()) {
      for (Long id : deletedDocumentCategories) {
        edmService.deleteCategory(id);
      }
    }
    //work
    List<Long> deletedWorkCategories = tree.getDeletedWorkCategories();
    if (!deletedWorkCategories.isEmpty()) {
      for (Long id : deletedWorkCategories) {
        timeSheetService.deleteWorkCategory(id);
      }
    }
    //metrics
    if (tree.getDeletedUnits() != null) {
      if (!tree.getDeletedUnits().isEmpty()) {
        unitService.deleteUnits(tree.getDeletedUnits());
      }
    }
    //grant
    if (!tree.getDeletedBenefitNameParameters().isEmpty()) {
      grantBenefitNameTypeService.delete(tree.getDeletedBenefitNameParameters());
    }
  }

  public void deleteCommitteeTreeData(ConfigurationTreeDto tree) {
    if (!tree.getDeletedCommitteeMeetingParameters().isEmpty()) {
      parameterRepository.deleteParameters(tree.getDeletedCommitteeMeetingParameters());
      committeeOperationRepository.deleteByCommitteeMeetingType(
          tree.getDeletedCommitteeMeetingParameters());
    }
    List<Long> deletedMeetingTypes = tree.getDeletedMeetingTypes();
    for (Long id : deletedMeetingTypes) {
      meetingCategoryService.deleteMeetingCategory(id);
    }
  }

  public void deleteDealTreeData(ConfigurationTreeDto tree) {
    if (!tree.getDeletedDynamicMainTerms().isEmpty()) {
      deleteDynamicMainTerms(tree.getDeletedDynamicMainTerms());
    }
    if (!tree.getDeletedIcApprovalInstrumentType().isEmpty()) {
      icApprovalInstrumentTypeService.deleteIcApprovalInstrumentType(
          tree.getDeletedIcApprovalInstrumentType());
    }
    if (!tree.getDeletedCompanyKey().isEmpty()) {
      deleteCompanyKeyParameters(tree.getDeletedCompanyKey());
    }
    if (!tree.getDeletedCompanyProfileParams().isEmpty()) {
      otherParameterRepository.deleteOtherParam(tree.getDeletedCompanyProfileParams());
    }
    if (!tree.getDeletedDealInfoParams().isEmpty()) {
      otherParameterRepository.deleteOtherParam(tree.getDeletedDealInfoParams());
    }
  }

  public void deleteDynamicMainTerms(List<Long> ids) {

    deleteRelatedEnvironmentOverviewFields(ConfigurableOverviewFieldsEnum.MAIN_TERMS, ids);
    parameterRepository.deleteParameters(ids);
    paramService.deleteRelatedOverviewFields(ConfigurableOverviewFieldsEnum.MAIN_TERMS, ids);
  }

  @Transactional
  public void deleteCompanyKeyParameters(List<Long> ids) {

    deleteRelatedEnvironmentOverviewFields(ConfigurableOverviewFieldsEnum.KEY_DATE, ids);
    companyKeyDateParameterRepository.setActiveFalseAndUpdateValue(ids);
    paramService.deleteRelatedOverviewFields(ConfigurableOverviewFieldsEnum.KEY_DATE, ids);
  }


  public void deleteCurrencyTreeData(ConfigurationTreeDto tree) {
    if (!tree.getDeletedCurrencies().isEmpty()) {
      currencyRepo.deleteCurrencies(tree.getDeletedCurrencies());
    }
    if (!tree.getDeletedForex().isEmpty()) {
      List<Forex> forex = CollectionUtils.toList(forexRepo.findAllById(tree.getDeletedForex()));
      List<Long> rates = new ArrayList<>();
      for (Forex element : forex) {
        if (!element.getRates().isEmpty()) {
          for (Rates rate : element.getRates()) {
            rates.add(rate.getId());
          }
          ratesRepo.deleteRates(rates);
        }
      }
      forexRepo.deleteForex(tree.getDeletedForex());
    }
  }

  public void deleteSectorGics(ConfigurationTreeDto tree) {
    if (!tree.getDeletedSubIndustries().isEmpty()) {
      subRepo.deleteSubIndustries(tree.getDeletedSubIndustries());
    }
    if (!tree.getDeletedIndustries().isEmpty()) {
      industryService.deleteIndustries(tree.getDeletedIndustries());
    }
    if (!tree.getDeletedGroupIndustries().isEmpty()) {
      groupService.deleteGroupIndustries(tree.getDeletedGroupIndustries());
    }
    if (!tree.getDeletedSectors().isEmpty()) {
      List<Sector> sectors = CollectionUtils.toList(
          sectorRepo.findAllById(tree.getDeletedSectors()));
      List<Long> groups = new ArrayList<>();
      for (Sector element : sectors) {
        if (!element.getGroupIdustries().isEmpty()) {
          for (GroupIndustry indust : element.getGroupIdustries()) {
            groups.add(indust.getId());
          }
          groupService.deleteGroupIndustries(groups);
        }
      }
      sectorRepo.deleteSectors(tree.getDeletedSectors());
    }
  }

  public void deleteLocations(ConfigurationTreeDto tree) {
    if (!tree.getDeletedCountries().isEmpty()) {
      countryRepository.deleteCountries(tree.getDeletedCountries());
    }
    if (!tree.getDeletedSubRegions().isEmpty()) {
      subRegionService.deleteSubRegions(tree.getDeletedSubRegions());
    }
    if (!tree.getDeletedRegions().isEmpty()) {
      List<Region> regions = CollectionUtils.toList(
          regionRepo.findAllById(tree.getDeletedRegions()));
      List<Long> subRegions = new ArrayList<>();
      for (Region element : regions) {
        if (!element.getSubRegions().isEmpty()) {
          for (SubRegion subRegion : element.getSubRegions()) {
            subRegions.add(subRegion.getId());
          }
          subRegionService.deleteSubRegions(subRegions);
        }
      }
      regionRepo.deleteRegions(tree.getDeletedRegions());
    }
    if (!tree.getDeletedGovernorates().isEmpty()) {
      List<Governorate> governorates = CollectionUtils.toList(
          governorateRepository.findAllById(tree.getDeletedGovernorates()));
      List<Long> delegations = new ArrayList<>();
      for (Governorate governorate : governorates) {
        if (!governorate.getDelegations().isEmpty()) {
          for (Delegation delegation : governorate.getDelegations()) {
            delegations.add(delegation.getId());
          }
          delegationRepository.deleteDelegationsByIds(delegations);
        }
      }
      governorateRepository.deleteGovernoratesByIds(tree.getDeletedGovernorates());
    }
    if (!tree.getDeletedDelegations().isEmpty()) {
      delegationRepository.deleteDelegationsByIds(tree.getDeletedDelegations());
    }

  }

  @Transactional
  public void deleteRelatedEnvironmentOverviewFields(ConfigurableOverviewFieldsEnum configurableOverviewFieldsEnum, List<Long> ids) {
    List<ConfigurableOverviewFields> configurableFieldList = configurableOverviewFieldsRepository
        .findByTypeAndParameterIdIn(configurableOverviewFieldsEnum,
            ids);
    List<Long> environmentOverviewFieldsIdsToBeDeleted = configurableFieldList.stream()
        .map(configurableOverviewFields -> configurableOverviewFields.getEnvironmentOverviewFields() != null
            ? configurableOverviewFields.getEnvironmentOverviewFields().getId() : null)
        .filter(Objects::nonNull)
        .toList();
    environmentOverviewFieldsConfigurationEnvironmentFieldsRepository.deleteIfExists(environmentOverviewFieldsIdsToBeDeleted);
    environmentOverviewFieldsRepository.deleteIfExists(environmentOverviewFieldsIdsToBeDeleted);
  }

}
