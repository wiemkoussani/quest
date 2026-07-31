package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.deliverables.MetricFilterDto;
import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.exception.*;
import java.io.File;
import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.json.JSONException;
import org.json.JSONObject;

public interface IMetricTemplateInstanceDataImportService {

  void importMetricTemplateInstance(File file, AIUser user, String category, Long companyId,
      MetricFilterDto filter);

  MetricTemplateInstance createMetricTemplateInstance(Company company, XSSFSheet sheet,
      int c, String templateFullPeriodIdentifier, TemplateInstance templateInstance,
      JSONObject submissionJSON) throws DeliverableTokenIdentifierIsUndefinedException;

  Map<String, List<String>> findAllMetricsLabel(List<List<MetricValueDto>> metricsValues);

  void importMetrics(File file, AIUser user, String category)
      throws IOException, CompanyNotFoundException, MultipleValuesFoundException, MandatoryFieldException,
      DeliverableTemplateNotFoundException, JSONException, DeliverableException, ParseException;

  public String constructSubmissionFomTemplate(Template template);

  List<MetricValueDto> findAllMetricsLabelFromLastInstance(
      List<List<MetricValueDto>> metricsValues);

  List<String> extractNamesFromMap(Map<String, List<String>> labelTemplateList);

  List<Integer> extractGroupPositionsFromLabelList(List<String> fullTemplatesAndGroups);
}
