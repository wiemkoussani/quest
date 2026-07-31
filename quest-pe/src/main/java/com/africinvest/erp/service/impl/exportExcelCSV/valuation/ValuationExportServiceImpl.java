package com.africinvest.erp.service.impl.exportExcelCSV.valuation;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.ValuationHistory;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.valuation.ValuationExportDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.repository.accessRights.specifications.AccessRightsValuationSpecification;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.ValuationHistoryRepository;
import com.africinvest.erp.repository.specification.ValuationSpecification;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.valuation.IValuationExportService;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.FileUtils;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValuationExportServiceImpl implements IValuationExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final DocumentRepository documentRepository;
  private final ValuationHistoryRepository valuationHistoryRepository;
  private final DocumentMapper documentMapper;
  private final SessionBean sessionBean;
  private final ICellBuilder<ValuationHistory> cellBuilder;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final GenericExportService genericExportService;

  @Value("${application.temporaryFileImport}")
  private String exportPath;

  @Override
  public DocumentDto exportEnhancedValuationList(HttpServletRequest request, HttpServletResponse response,
      ValuationExportDto valuationExportDto, SpecificationConfig specificationConfig, PageRequest pageRequest)
      throws DocumentNotFoundException {

    ValuationSpecification valuationSpecification = new ValuationSpecification(valuationExportDto.getFilterDto());
    specificationConfig.setSearchFields(Arrays.asList("calculationDate", "fund.name", "fund.shortName"));
    Specification<ValuationHistory> specification = Specification.where(
        new EntitySpecification(valuationSpecification, specificationConfig));

    AccessRightsValuationSpecification accessRightsValuationSpecification = accessRightsSpecificationService.getFundValuationSpecification();
    specification = specification.and(accessRightsValuationSpecification);
    List<ValuationHistory> valuationHistories = valuationHistoryRepository.findAll(specification, pageRequest).getContent();
    DocumentDto documentDto = new DocumentDto();
      documentDto = genericExportService.createAndSaveExportDocument(
              valuationExportDto, valuationHistories, this.cellBuilder, "exportValuation.xlsx");
      return documentDto;
  }


}
