package com.africinvest.erp.service.exportExcelCSV.deal;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.deal.DealExportDto;
import com.africinvest.erp.dto.document.DisbursementSheetAttachement;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.ImportDealSections;
import com.africinvest.erp.dto.importExcel.TemplateHeader;
import com.africinvest.erp.dto.importExcel.deal.DealParamsHeaders;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.exception.DocumentNotFoundException;
import java.security.Principal;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IDealExportService {

  DocumentDto exportAllDeals(HttpServletRequest request, HttpServletResponse response,
      Principal principal)
      throws DocumentNotFoundException;

  DocumentDto exportDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      DealExportDto dealExportDto,
      SpecificationConfig specificationConfig,
      String displayedFollowOn);

  DocumentDto exportDealTemplate();

  DocumentDto getDealDisbursementSheet(Long dealId, DisbursementSheetAttachement attachement)
      throws DealNotFoundException;

  List<TemplateHeader> getDealTemplateHeaders();

  List<TemplateHeader> getDealSectionHeaders(ImportDealSections section, DealParamsHeaders params);
}
