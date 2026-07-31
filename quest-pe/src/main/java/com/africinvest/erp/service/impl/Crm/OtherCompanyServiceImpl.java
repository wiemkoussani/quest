package com.africinvest.erp.service.impl.Crm;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.converters.mappers.OtherCompanyMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.crm.OtherCompany;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.OtherCompanyDto;
import com.africinvest.erp.dto.crm.OtherCompanyParametersDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.ParameterTypeEnum;
import com.africinvest.erp.exception.OtherCompanyNotFoundException;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.ContactInfoRepository;
import com.africinvest.erp.repository.crm.OtherCompanyRepository;
import com.africinvest.erp.repository.specification.OtherCompanySpecification;
import com.africinvest.erp.service.Commons.IAfricinvestEntityService;
import com.africinvest.erp.service.Crm.IOtherCompanyService;
import com.africinvest.erp.service.Parameter.IParameterService;
import com.africinvest.erp.service.Parameter.IParameterTypesService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OtherCompanyServiceImpl implements IOtherCompanyService {

  private final IParameterTypesService parameterTypesService;
  private final IParameterService paramService;
  private final OtherCompanyRepository otherCompanyRepo;
  private final OtherCompanyMapper otherCompanyMapper;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ContactInfoRepository contactInfoRepository;
  private final IAfricinvestEntityService africinvestEntityService;
  private final LocationMapper locationMapper;

  @Override
  public OtherCompanyParametersDto getOtherCompanyParameters() {
    OtherCompanyParametersDto companyParams = new OtherCompanyParametersDto();
    companyParams.setCountries(paramService.getRegions());
    companyParams.setTypes(parameterTypesService.getCollectionByType(ParameterTypeEnum.OTHER_COMPANY_TYPE));
    return companyParams;
  }

  @Override
  @Transactional
  public ResultListWrapper<OtherCompanyDto> getOtherCompanyPage(PageRequest pageRequest,
                                                                SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(Arrays.asList("name", "type.value", "countries.genericName"));
    Specification<OtherCompany> specification = Specification
        .where(
            new EntitySpecification<>(getActivitySpecification(), specificationConfig));
    List<OtherCompany> otherCompany = otherCompanyRepo.findAll(specification, pageRequest)
        .getContent();
    List<OtherCompanyDto> otherCompanyDto = new ArrayList<>();
    for (OtherCompany company : otherCompany) {
      otherCompanyDto.add(otherCompanyMapper.otherCompanyToOtherCompanyDto(company));
    }
    Long count = otherCompanyRepo.count(specification);
    return new ResultListWrapper<>(count, otherCompanyDto);
  }

  private OtherCompanySpecification getActivitySpecification() {
    return new OtherCompanySpecification();
  }

  @Override
  @Transactional
  public OtherCompanyDto saveOtherCompany(OtherCompanyDto company) {
    OtherCompany companyDom1 = otherCompanyMapper.otherCompanyDtoToOtherCompany(
        company);

    if (companyDom1.getId() != null) {
      OtherCompany companyDom = otherCompanyRepo.findById(companyDom1.getId()).orElse(null);
      List<Long> infoIds = new ArrayList<>();
      boolean hasMainPhone = false;
      for (ContactInfo info : companyDom1.getInfo()) {
        infoIds.add(info.getId());
        if (info.getInfoType().equals(ContactInfoEnum.PHONE) && info.isMain()) {
          hasMainPhone = true;
        }
      }
      if (companyDom != null) {
        for (ContactInfo info : companyDom.getInfo()) {
          if (!infoIds.contains(info.getId()) && !company.getDeletedInfos()
              .contains(info.getId())) {
            if (info.getInfoType().equals(ContactInfoEnum.PHONE) && hasMainPhone) {
              info.setMain(false);
            }
            companyDom1.getInfo().add(contactInfoRepository.save(info));
          }
        }
      }
    }
    // save Countries
    Iterator<LocationDto> countryIterator = company.getCountries().iterator();
    Location currentCountry;
    companyDom1.getCountries().clear(); // if update
    while (countryIterator.hasNext()) {
      currentCountry = locationMapper.locationDtoToLocation(countryIterator.next());
      companyDom1.getCountries().add(currentCountry);
    }

    OtherCompany savedCompany = otherCompanyRepo.save(companyDom1);

    AfricinvestEntitySummary otherCompanySummary = new AfricinvestEntitySummary(
        savedCompany.getId(),
        savedCompany.getName(), AfricinvestEntityEnumType.OTHER_COMPANY,
        savedCompany.getType().getValue());
    otherCompanySummary.setAfricinvestEntity(savedCompany);
    africinvestEntitySummaryRepository.save(otherCompanySummary);
    return otherCompanyMapper.otherCompanyToOtherCompanyDto(savedCompany);
  }

  @Override
  @Transactional
  public OtherCompanyDto getOtherCompany(Long id) throws OtherCompanyNotFoundException {
    OtherCompany otherCompany = otherCompanyRepo.findById(id).orElse(null);
    if (otherCompany == null) {
      throw new OtherCompanyNotFoundException();
    }
    return otherCompanyMapper.otherCompanyToOtherCompanyDto(otherCompany);
  }

  @Override
  public ResultListWrapper<OtherCompanyDto> getOtherCompanyList(int pageNumber, int itemPerPage) {
    int pageSize = itemPerPage;
    List<OtherCompany> otherCompany = otherCompanyRepo.findByActiveTrue(
            PageRequest.of(pageNumber - 1, pageSize))
        .getContent();

    List<OtherCompanyDto> otherCompanyDto = new ArrayList<>();
    for (OtherCompany company : otherCompany) {
      otherCompanyDto.add(otherCompanyMapper.otherCompanyToOtherCompanyDto(company));
    }
    Long count = otherCompanyRepo.count();
    return new ResultListWrapper<>(count, otherCompanyDto);
  }

  @Override
  @Transactional
  public void deleteOtherCompany(Long id) throws OtherCompanyNotFoundException {

    OtherCompany otherCompany = otherCompanyRepo.findById(id).orElse(null);
    if (otherCompany == null) {
      throw new OtherCompanyNotFoundException();
    }
    africinvestEntityService.deleteAfricinvestEntity(otherCompany);
  }

  @Override
  public Boolean checkNameExistence(String name) {
    return otherCompanyRepo.countByName(name) > 0;
  }

}
