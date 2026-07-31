package com.africinvest.erp.service.impl.importExcel;

import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.company.CompanyKeyDate;
import com.africinvest.erp.domain.esg.FicheESG;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.dto.company.CompanyDetailsDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.CompanyDynamicStatusEnum;
import com.africinvest.erp.enumerations.CompanyStatusEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.GICSParticipationRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.company.CompanyKeyDateRepository;
import com.africinvest.erp.repository.company.CompanyRepository;
import com.africinvest.erp.repository.esg.FicheESGRepository;
import com.africinvest.erp.service.Deliverables.IMetricUtilsService;
import com.africinvest.erp.service.Deliverables.IMetricsAllocationRulesService;
import com.africinvest.erp.service.formBuilder.ISubmittedFormService;
import com.africinvest.erp.service.roleBasedAccessManagemet.IRoleBasedAccessManagementService;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class CompanySaveImpl {

  private final TagRepository tagRepository;
  private final GICSParticipationRepository gicsParticipationRepository;
  private final FicheESGRepository ficheESGRepository;
  private final CompanyKeyDateRepository companyKeyDateRepository;
  private final CompanyRepository companyRepository;
  private final IRoleBasedAccessManagementService roleBasedAccessManagementService;
  private final IMetricUtilsService metricUtilsService;
  private final IMetricsAllocationRulesService metricsAllocationRulesService;
  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;
  private final ISubmittedFormService submittedFormService;
  private final CompanyMapper companyMapper;

  public Company saveCompany(CompanyDetailsDto companyToSaveDto) {
    Company companyToSave = companyMapper.companyDetailsDtoToCompany(companyToSaveDto);
    // Save Submitted Form :
    if (companyToSaveDto.getSubmittedForm() != null) {
      SubmittedForm submittedForm = submittedFormService.saveSubmittedFormWithoutConversion(
          companyToSaveDto.getSubmittedForm());
      companyToSave.setSubmittedForm(submittedForm);
    }
    FicheESG ficheESG = new FicheESG();
    ficheESG.setEAndgCategory(companyToSave.getEAndgCategory());
    ficheESGRepository.save(ficheESG);
    companyToSave.setFicheESG(ficheESG);
    if (companyToSave.getCategory().equals(AfricinvestEntityCategoryEnum.DEAL)) {
      companyToSave.setCompanyStatus(CompanyStatusEnum.PIPELINE);
    }
    companyToSave.setDynamicCompanyStatus(CompanyDynamicStatusEnum.NONE);
    Company company = companyRepository.saveAndFlush(companyToSave);
    roleBasedAccessManagementService.generateAfricinvestEntityDynamicRoleBasedConfiguration(
        company);
    this.saveCompanyKeyDates(company);
    this.saveTags(company);
    gicsParticipationRepository.saveAll(company.getSectorsParticipation());
    metricsAllocationRulesService.applyTemplateAllocationRules(company);
    return company;
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void saveCompanySummary(Company company) {
    AfricinvestEntitySummary aeSummary = new AfricinvestEntitySummary(company.getId(),
        company.getShortName(), AfricinvestEntityEnumType.COMPANY,
        company.getDynamicCompanyStatus().toString());
    aeSummary.setAfricinvestEntity(company);
    aeSummary.setCategory(AfricinvestEntityCategoryEnum.DEAL);
    africinvestEntitySummaryRepository.save(aeSummary);
  }

  private void saveCompanyKeyDates(Company company) {
    for (CompanyKeyDate cmpKeyDate : company.getCompanyKeyDates()) {
      cmpKeyDate.setCompany(company);
      companyKeyDateRepository.save(cmpKeyDate);
    }
  }

  private void saveTags(Company company) {
    List<Tag> tags = new ArrayList<>();
    for (AfricinvestEntitySummary tag : company.getTags()) {
      if (tag.getId() == null) {
        tags.add(new Tag(tag.getName()));
      } else {
        tags.add(tagRepository.findById(tag.getId()).orElse(null));
      }
      Iterable<Tag> savedTags = tagRepository.saveAll(tags);
      Set<AfricinvestEntitySummary> tagSummaryList = new HashSet<>();
      AfricinvestEntitySummary tagSummary;
      for (Tag tg : savedTags) {
        tagSummary = new AfricinvestEntitySummary(tg.getId(), tg.getValue(),
            AfricinvestEntityEnumType.TAG, "TAG");
        tagSummary.setAfricinvestEntity(tg);
        tagSummaryList.add(tagSummary);
      }
      company.setTags(tagSummaryList);
      africinvestEntitySummaryRepository.saveAll(tagSummaryList);
    }
  }
}
