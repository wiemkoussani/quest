package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateData;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.task.DeliverableTaskDispatch;
import com.africinvest.erp.domain.task.DeliverableTaskInstanceValidation;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.EmptyMandatoryFieldsLocation;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.TemplateInstanceDto;
import com.africinvest.erp.exception.DeliverableConflictFoundException;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;

public interface IDeliverableTaskMetricsService {

  MetricFilterDto getFilterParameters(Long taskInstanceId, String category);

  List<EmptyMandatoryFieldsLocation> verifyMandatoryFields(Long deliverableTaskInstanceId,
      String category,
      MetricFilterDto filter);

  @Transactional
  TemplateInstanceDto getTaskRelatedTemplateInstance(Long taskId);

  void saveTaskMetrics(int overwriteConflicts, DeliverableTaskInstanceValidation task) throws DeliverableConflictFoundException;

  List<Template> applyTemplateFetchStrategy(Company company, DeliverableTaskDispatch taskDispatch);

  TemplateData initEmptyTemplateData(Template template);

  boolean checkIfTemplateCompanyMetricResponsibleIsEmpty(List<Template> templates, List<Parameter> categoryList, List<Company> companyList,
      List<Parameter> categories);

  Map<AIUser, List<Parameter>> createResponsibleToCategoryMapByCompanyIdAndCategoryIds(Long companyId, List<Long> categoryIds);

  List<AIUser> getCompanyMetricResponsiblesByCompanyIdAndTemplates(List<Template> templates, Long companyId);
}
