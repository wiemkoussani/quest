package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.CompanyProfile;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.TemplateDataDto;
import com.africinvest.erp.dto.deliverables.TemplateDecimalParameters;
import com.africinvest.erp.dto.deliverables.TemplateDto;
import com.africinvest.erp.dto.deliverables.TemplateRepresentationDto;

import java.util.List;
import java.util.Set;

public interface ITemplateService {

  TemplateDto saveTemplate(TemplateDto templateToSaveDto);

  ResultListWrapper<TemplateDto> getTemplatePage(int page, int itemPerPage,
      String sortField, String order, String groupByField, String searchTerm);

  TemplateDto updateTemplate(Long templateId, TemplateDto templateToUpdate);

  Void saveTemplateRepresentation(Long templateId, TemplateRepresentationDto dto);

  void saveRepresentation(Template template, TemplateRepresentationDto dto);

  // TemplateData saveTemplateData(Long templateInstanceId, String submission);


  TemplateData saveTemplateData(TemplateDataDto templateDataDto);

  // TemplateDataDto getLastSubmissionByTemplateId(Long templateId);

  List<TemplateDto> getAllTemplates();

  public List<Template> getTemplatesByCategory(Parameter categoryParam);


  TemplateDecimalParameters getTemplateDecimalParameters();


  TemplateDto cloneTemplate(TemplateDto templateDto);

  Boolean validName(String templateName);


  List<TemplateDto> getTemplatesByMetricCategory(String category);


  List<Company> fetchCompaniesByProfile(Set<CompanyProfile> profiles);
}
