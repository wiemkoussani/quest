package com.africinvest.erp.service.impl.Company;

import com.africinvest.erp.builder.AfricinvestEntitySummaryBuilder;
import com.africinvest.erp.converters.mappers.*;
import com.africinvest.erp.domain.commons.*;
import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.dto.company.CompanyKeyDateDto;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.loan.LocationParticipationDto;
import com.africinvest.erp.dto.parameter.CurrencyDto;
import com.africinvest.erp.dto.parameter.GICSParticipationDto;
import com.africinvest.erp.enumerations.AccessRightsModuleEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.LocationParticipationRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.company.AffiliateRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.repository.investor.InvestorRepository;
import com.africinvest.erp.repository.investor.InvestorVehicleRepository;
import com.africinvest.erp.repository.userManagement.RoleRepository;
import com.africinvest.erp.service.Company.ICompanyUpdateService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.DynamicLink.ICompanyDynamicLinkService;
import com.africinvest.erp.service.accessRights.IAccessRightsSharingRuleService;
import com.africinvest.erp.service.dealAndCompanyOpportunity.ICompanyOpportunityListenerService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.utils.CollectionUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompanyUpdateServiceImpl implements ICompanyUpdateService {

    private final TagRepository tagRepository;

    private final CompanyRepository companyRepository;

    private final GICSParticipationRepository gicsParticipationRepository;

    private final LocationParticipationRepository locationParticipationRepository;

    private final InvestorRepository investorRepository;

    private final InvestorVehicleRepository investorVehicleRepository;

    private final AffiliateRepository affiliateRepository;

    private final FicheESGRepository ficheESGRepository;

    private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

    private final DealRepository dealRepository;

    private final CompanyKeyDateRepository companyKeyDateRepository;

    private final ContactInfoRepository contactInfoRepository;

    private final RoleRepository roleRepository;

    private final IMetricsAllocationRulesService metricsAllocationRulesService;

    private final ISubmittedFormService submittedFormService;

    private final AfricinvestEntityMapper africinvestEntityMapper;

    private final CompanyMapper companyMapper;

    private final DealCompanyParametersMapper dealCompanyParametersMapper;

    private final GICSMapper gICSMapper;

    private final LocationMapper locationMapper;

    private final DocumentMapper documentMapper;

    private final IDocumentService documentService;

    private final IAccessRightsSharingRuleService accessRightsSharingRuleService;

    private final ICompanyDynamicLinkService companyDynamicLinkService;

    private final ICompanyOpportunityListenerService iCompanyOpportunityListenerService;

    private final CurrencyMapper currencyMapper;

    @Transactional
    @Override
    public CompanyDetailsDto updateCompany(CompanyDetailsDto companyDetails) throws AfricinvestEntitySummaryNotFoundException {
        CompanyDetailsDto companyDetailsDto = null;
        Company originalCompany = companyRepository.findById(companyDetails.getId()).orElse(null);
        Company savedCompany = companyMapper.companyDetailsDtoToCompany(companyDetails);
        if (savedCompany.getUniqueIdentifier() != null && savedCompany.getUniqueIdentifier().trim().isEmpty()) {
            savedCompany.setUniqueIdentifier(null);
        }
        // Save Submitted Form :
        if (companyDetails.getSubmittedForm() != null) {
            SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(companyDetails.getSubmittedForm());
            savedCompany.setSubmittedForm(submittedForm);
        }

        if (savedCompany.getId() != null) {
            updateCompanyInformation(originalCompany, savedCompany, companyDetails);
            companyDynamicLinkService.deleteRemovedContactsDynamicLinks(companyDetails, originalCompany);
        }
        savedCompany.setCategory(originalCompany.getCategory());
        savedCompany.setDynamicCompanyStatus(originalCompany.getDynamicCompanyStatus());
        savedCompany.setFicheESG(originalCompany.getFicheESG());
        updateCompanyTags(savedCompany, companyDetails.getTags());
        updateCompanyFicheESG(savedCompany);
        savedCompany.setInvestor(originalCompany.getInvestor());
        savedCompany = companyRepository.save(savedCompany);
        updateCompanyLegalFiles(savedCompany, companyDetails.getLegalFiles());
        updateCompanySectorParticipation(savedCompany, companyDetails.getSectors());
        updateCompanyCountriesParticipation(savedCompany, companyDetails.getCountriesOfOperations());
        if (companyDetails.getContacts() != null) {
            Set<AfricinvestEntity> africinvestEntities = new HashSet<>();
            companyDetails.getContacts()
                    .forEach(c -> africinvestEntities.add(africinvestEntityMapper.africinvestEntityDtoToAfricinvestEntity(c)));
            savedCompany.setContacts(africinvestEntities);
        }
        updateCompanyKeyDates(savedCompany, companyDetails.getCompanyKeys());
        updateCompanyLogo(savedCompany, companyDetails);
        savedCompany = companyRepository.save(savedCompany);
        accessRightsSharingRuleService.updateAccessRightsForSharingRuleByModule(AccessRightsModuleEnum.COMPANY, savedCompany.getId());

        if (savedCompany.getCategory().equals(AfricinvestEntityCategoryEnum.INVESTOR) && savedCompany.getInvestor() != null) {
            updateInvestorByCompany(savedCompany);
            updateInvestorAESummary(savedCompany, originalCompany.getCategory());
            relateFullAddressToRelatedInvestor(savedCompany);
        }
        updateCompanyAESummary(savedCompany, originalCompany.getCategory());
        updateGeneratedRoleFromDealCompany(savedCompany.getId());
        companyDynamicLinkService.updateCompanyDynamicLinks(savedCompany);
        saveParentGroupLinks(savedCompany);
        companyDetailsDto = companyMapper.companyToCompanyDetailsDto(savedCompany);
        metricsAllocationRulesService.applyTemplateAllocationRules(originalCompany);
        iCompanyOpportunityListenerService.updateCompaniesOpportunityByCompany(savedCompany);
        return companyDetailsDto;
    }

    @Override
    public void saveParentGroupLinks(Company savedCompany) {

        Optional<AfricinvestEntitySummary> companyEntityOptional = africinvestEntitySummaryRepository.findById(savedCompany.getId());
        if (savedCompany.getParentGroup() != null && savedCompany.getParentGroup().getId() != null) {
            Optional<Company> parentGroupCompany = companyRepository.findById(savedCompany.getParentGroup().getId());
            if (companyEntityOptional.isPresent() && parentGroupCompany.isPresent()) {
                companyDynamicLinkService.createDynamicLinkForCurrentCompany(companyEntityOptional, parentGroupCompany);
                companyDynamicLinkService.createDynamicLinkForParentGroup(savedCompany);
                updateCompanyAffiliate(savedCompany, parentGroupCompany.get());
            }
        } else {
            companyDynamicLinkService.deleteRecentLinkIfExistForCurrentCompany(companyEntityOptional);
            companyDynamicLinkService.deleteRecentLinkIfExistForParentCompany(savedCompany);
        }
    }

    private void relateFullAddressToRelatedInvestor(Company savedCompany) {
        savedCompany.getFullAddress().setInvestor(savedCompany.getInvestor());
    }

    private void updateInvestorByCompany(Company savedCompany) {
        Investor investor = investorRepository.findById(savedCompany.getInvestor().getId()).orElse(null);
        investor.setWebsite(savedCompany.getWebsite());
        investor.setInvestorCategory(savedCompany.getType());
        investorRepository.save(investor);
    }

    private void updateCompanyAffiliate(Company savedCompany, Company parentGroupCompany) {
        Affiliate affiliate = new Affiliate();
        affiliate.setCompany(parentGroupCompany);
        affiliate.setName(savedCompany);
        parentGroupCompany.getAffiliates().add(affiliateRepository.save(affiliate));
    }

    @Override
    public void updateCompanyLegalFiles(Company company, List<DocumentDto> legalFiles) {
        company.getLegalFiles().clear();
        if (company.getLegalFiles() != null) {
            company.setLegalFiles(legalFiles.stream().map(documentMapper::documentDtoToDocument).collect(Collectors.toList()));
        }
    }

    @Override
    public void updateCompanySectorParticipation(Company company, List<GICSParticipationDto> sectorsParticipationDto) {
        if (company.getSectorsParticipation() != null) {
            List<GICSParticipation> sectorsParticipation = new ArrayList<>();
            List<GICS> sectors = new ArrayList<>();
            GICS sector;
            GICSParticipation sectorParticipation;
            for (GICSParticipationDto sectorParticipationDto : sectorsParticipationDto) {
                sectorParticipation = gICSMapper.gicsParticipationDtoToGICSParticipation(sectorParticipationDto);
                sector = gICSMapper.gicsDtoToGICS(sectorParticipationDto.getSectorDto());
                sectorsParticipation.add(gicsParticipationRepository.save(sectorParticipation));
                sectors.add(sector);
            }
            company.getSectorsParticipation().clear();
            company.getSectors().clear();
            company.getSectorsParticipation().addAll(sectorsParticipation);
            company.getSectors().addAll(sectors);
        }
    }

    @Override
    public void updateCompanyCountriesParticipation(Company company, List<LocationParticipationDto> locationParticipationDtos) {
        if (company.getCountriesParticipationOfOperations() != null) {
            List<LocationParticipation> locationsParticipation = new ArrayList<>();
            List<Location> locations = new ArrayList<>();
            Location location;
            LocationParticipation locationParticipation;
            for (LocationParticipationDto locationParticipationDto : locationParticipationDtos) {
                locationParticipation = locationMapper.locationParticipationDtoToLocationParticipation(locationParticipationDto);
                location = locationMapper.locationDtoToLocation(locationParticipationDto.getLocationDto());
                locationsParticipation.add(locationParticipationRepository.save(locationParticipation));
                locations.add(location);
            }
            company.getCountriesParticipationOfOperations().clear();
            company.getCountriesOfOperations().clear();
            company.getCountriesParticipationOfOperations().addAll(locationsParticipation);
            company.getCountriesOfOperations().addAll(locations);
        }
    }

    @Override
    public void updateCompanyTags(Company company, List<AfricinvestEntityDto> tagsDtos) {
        List<Tag> tags = new ArrayList<>();
        for (AfricinvestEntityDto tag : tagsDtos) {
            tags.add(tag.getId() == null ? new Tag(tag.getName()) : tagRepository.findById(tag.getId()).orElse(null));
        }
        Iterable<Tag> savedTags = tagRepository.saveAll(tags);
        Set<AfricinvestEntitySummary> tagSummaryList = new HashSet<>();
        AfricinvestEntitySummary tagSummary;
        for (Tag tg : savedTags) {
            tagSummary = new AfricinvestEntitySummary(tg.getId(), tg.getValue(), AfricinvestEntityEnumType.TAG, "TAG");
            tagSummary.setAfricinvestEntity(tg);
            tagSummaryList.add(tagSummary);
        }
        company.setTags(tagSummaryList);
        africinvestEntitySummaryRepository.saveAll(tagSummaryList);
        // }
    }

    @Override
    public void updateCompanyKeyDates(Company company, List<CompanyKeyDateDto> keyDatesDto) {
        if (company.getCompanyKeyDates() != null) {
            List<CompanyKeyDate> companyKeyDates = new ArrayList<>();
            for (CompanyKeyDateDto companyKeyDateDto : keyDatesDto) {
                if (companyKeyDateDto.getCompanyKeyParameter().isYearDate()) {
                    this.updateYearDatesYearOnly(company, companyKeyDateDto);
                }
                CompanyKeyDate companyKeyDate = dealCompanyParametersMapper.companyKeyDateDtoToCompanyKeyDate(companyKeyDateDto);
                companyKeyDate.setCompany(company);
                companyKeyDates.add(companyKeyDate);
            }
            company.getCompanyKeyDates().clear();
            company.getCompanyKeyDates().addAll(CollectionUtils.toList(companyKeyDateRepository.saveAll(companyKeyDates)));
        }
    }

    private void updateCompanyLogo(Company company, CompanyDetailsDto dto) {
        if (dto.getCompanyLogo() != null) {
            Document doc = documentService.removeStagingTagFromDocument(company.getCompanyLogo());
            company.setCompanyLogo(doc);
        }
    }

    private void updateYearDatesYearOnly(Company company, CompanyKeyDateDto companyKeyDateDto) {
        CompanyKeyDate oldCompanyKeyDate = company.getCompanyKeyDates().stream().filter(
                        companyKeyDate -> companyKeyDate.getCompanyKeyParameter() != null && companyKeyDateDto.getCompanyKeyParameter() != null
                                && companyKeyDate.getCompanyKeyParameter().getValue().equals(companyKeyDateDto.getCompanyKeyParameter().getValue())).findFirst()
                .orElse(null);
        if (oldCompanyKeyDate != null && oldCompanyKeyDate.getDate() != null && companyKeyDateDto.getDate() != null) {
            Calendar newDateCal = Calendar.getInstance();
            newDateCal.setTime(companyKeyDateDto.getDate());
            Calendar oldDateCal = Calendar.getInstance();
            oldDateCal.setTime(oldCompanyKeyDate.getDate());
            oldDateCal.set(Calendar.YEAR, newDateCal.get(Calendar.YEAR));
            companyKeyDateDto.setDate(oldDateCal.getTime());
        }
    }

    private void updateCompanyInformation(Company originalCompany, Company company, CompanyDetailsDto dto) {
        List<Long> infoIds = new ArrayList<>();
        boolean hasMainPhone = false;
        for (ContactInfo info : company.getInfo()) {
            infoIds.add(info.getId());
            if (info.getInfoType().equals(ContactInfoEnum.PHONE) && info.isMain()) {
                hasMainPhone = true;
            }
        }

        for (ContactInfo info : originalCompany.getInfo()) {
            if (!infoIds.contains(info.getId()) && !dto.getDeletedInfos().contains(info.getId())) {
                if (info.getInfoType().equals(ContactInfoEnum.PHONE) && hasMainPhone) {
                    info.setMain(false);
                }
                company.getInfo().add(contactInfoRepository.save(info));
            }
        }
    }

    private void updateCompanyFicheESG(Company company) {
        FicheESG ficheESG = ficheESGRepository.findFicheESGByCompany_Id(company.getId());
        if (ficheESG != null) {
            ficheESG.setEAndgCategory(company.getEAndgCategory());
            ficheESGRepository.save(company.getFicheESG());
        }
    }

    private void updateInvestorAESummary(Company company, AfricinvestEntityCategoryEnum category)
            throws AfricinvestEntitySummaryNotFoundException {
        AfricinvestEntitySummary investorSummary = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(company.getInvestor().getId());
        if (investorSummary != null) {
            investorSummary.setName(company.getShortName());
            investorSummary.setSubType(category.equals(AfricinvestEntityCategoryEnum.DEAL) ? company.getDynamicCompanyStatus().toString()
                    : company.getType().getValue());
            saveRelatedVehiclesSummaries(company.getInvestor(), investorSummary);
        } else {
            throw new AfricinvestEntitySummaryNotFoundException();
        }
    }

    private void saveRelatedVehiclesSummaries(Investor savedInvestor, AfricinvestEntitySummary investorSummary) {
        List<InvestorVehicle> vehicles = investorVehicleRepository.findVehiclesByInvestor(savedInvestor.getId());
        List<AfricinvestEntitySummary> vehiclesSummaries = new ArrayList<>();
        vehicles.forEach(v -> vehiclesSummaries.add(getInvestorVehicleAESummary(v, investorSummary)));
        africinvestEntitySummaryRepository.saveAll(vehiclesSummaries);
    }

    private AfricinvestEntitySummary getInvestorVehicleAESummary(InvestorVehicle investorVehicle, AfricinvestEntitySummary investorSummary) {
        return new AfricinvestEntitySummaryBuilder().setId(investorVehicle.getId())
                .setName(investorSummary.getName() + "-" + investorVehicle.getName()).setType(AfricinvestEntityEnumType.INVESTOR)
                .setSubType(AfricinvestEntityEnumType.VEHICLE.toString()).setAfricinvestEntity(investorVehicle).createAfricinvestEntitySummary();
    }

    private void updateCompanyAESummary(Company company, AfricinvestEntityCategoryEnum category)
            throws AfricinvestEntitySummaryNotFoundException {

        AfricinvestEntitySummary companySummary = africinvestEntitySummaryRepository.findByAfricinvestEntity_Id(company.getId());
        if (companySummary != null) {
            companySummary.setName(company.getShortName());
            companySummary.setExtraDetails(new CompanyExtraDetails(company));
            companySummary.setSubType(category.equals(AfricinvestEntityCategoryEnum.DEAL) ? company.getDynamicCompanyStatus().toString()
                    : company.getType().getValue());
        } else {
            throw new AfricinvestEntitySummaryNotFoundException();
        }
    }

    private void updateGeneratedRoleFromDealCompany(Long companyId) {
        List<Deal> dealsByCompany = dealRepository.findDealByCompanyId(companyId);
        List<Role> updatedRoles = new ArrayList<>();
        dealsByCompany.stream().filter(deal -> deal.getDynamicRoleBasedAccessConfiguration() != null).forEach(deal -> {
            Role role = deal.getDynamicRoleBasedAccessConfiguration().getGeneratedRole();
            if (role != null) {
                role.setRole("DT_" + deal.getDealShortName());
                updatedRoles.add(role);
            }
        });
        roleRepository.saveAll(updatedRoles);
    }

    @Override
    public CompanyDetailsDto updateCompanyCurrency(Long companyId, CurrencyDto currency) {
        Company company = companyRepository.findById(companyId).orElse(null);
        if (company != null) {
            company.setCurrency(currencyMapper.currencyDtoToCurrency(currency));
            return companyMapper.companyToCompanyDetailsDto(company);
        }
        return null;
    }


}
