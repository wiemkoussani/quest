package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.deliverable.TemplateInstance;
import com.africinvest.erp.enumerations.DatePeriodEnum;
import com.africinvest.erp.enumerations.MetricReportingFormatEnum;
import com.africinvest.erp.enumerations.PeriodTypeEnum;
import com.africinvest.erp.exception.DeliverableTemplateNotFoundException;
import com.africinvest.erp.exception.DeliverableTokenIdentifierIsUndefinedException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

public interface ITemplateDataImportExtractorService {

  Object initValue(JSONObject schema);

  MetricReportingFormatEnum extractMetricInputType(String key);

  Date extractExactDateFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException;

  DatePeriodEnum extractPeriodOrDateFromIdentifier(String identifier);

  String extractValueFromToken(String token, PeriodTypeEnum periodType)
      throws DeliverableTokenIdentifierIsUndefinedException;

  PeriodTypeEnum extractPeriodTypeEnumFromToken(String token)
      throws DeliverableTokenIdentifierIsUndefinedException;

  Map<String, JSONObject> extractLabelToJSONSchemaMap(JSONObject templateSchemaJSON);

  Map<String, List<String>> extractLabelGroups(JSONObject templateSchemaJSON);

  TemplateInstance extractLastTemplateInstance(String templateName)
      throws DeliverableTemplateNotFoundException;
}
