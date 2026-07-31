package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.deliverable.Period;
import com.africinvest.erp.exception.DeliverableException;
import com.africinvest.erp.exception.DeliverableTokenIdentifierIsUndefinedException;
import org.apache.poi.ss.usermodel.Cell;
import org.json.JSONObject;

public interface ITemplateDataImportConverterService {

  Object convertValue(Cell cell, JSONObject schema) throws DeliverableException;

  Period createPeriodFromIdentifier(String identifier)
      throws DeliverableTokenIdentifierIsUndefinedException;

}
