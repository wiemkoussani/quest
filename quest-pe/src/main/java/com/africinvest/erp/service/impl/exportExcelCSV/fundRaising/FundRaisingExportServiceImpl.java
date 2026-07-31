package com.africinvest.erp.service.impl.exportExcelCSV.fundRaising;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.FundRaising.FundRaisingExportDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.FundRaisingRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.exportExcelCSV.fundraising.IFundRaisingExportService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.Fund.IFundRaisingSpecificationProvider;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.FileUtils;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundRaisingExportServiceImpl implements IFundRaisingExportService {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final FundRaisingRepository fundRaisingRepository;
  private final FundRaisingRepository fundRaisingRepo;
  private final ParameterMapper parameterMapper;
  private final DocumentRepository documentRepository;
  private final DocumentMapper documentMapper;
  private final ICellBuilder<FundRaising> fundRaisingICellBuilder;
  private final IFundRaisingSpecificationProvider fundRaisingSpecificationProvider;
  private final IAccessRightsSpecificationService accessRightsSpecificationService;
  private final GenericExportService genericExportService;


  @Value("${application.temporaryFileImport}")
  private String exportPath;



  @Override
  public DocumentDto exportFundRaisings(
      HttpServletRequest request,
      HttpServletResponse response,
      FundRaisingExportDto fundRaisingExportDto,
      SpecificationConfig specificationConfig) {
    Specification<FundRaising> specification =
        Specification.where(
            new EntitySpecification<>(
                this.fundRaisingSpecificationProvider.getFundRaisingSpecification(
                    fundRaisingExportDto.getFilterDto(), specificationConfig),
                specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getFundraisingSpecification());
    List<FundRaising> fundRaisingList = fundRaisingRepo.findAll(specification);
    DocumentDto documentDto = new DocumentDto();
      documentDto = genericExportService.createAndSaveExportDocument(
              fundRaisingExportDto, fundRaisingList, this.fundRaisingICellBuilder, "exportFundRaisings.xlsx");

      return documentDto;
  }
}
