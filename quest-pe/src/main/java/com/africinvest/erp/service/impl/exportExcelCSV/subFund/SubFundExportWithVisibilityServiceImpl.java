package com.africinvest.erp.service.impl.exportExcelCSV.subFund;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.SubFundMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.SubFund;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.FundGridDto;
import com.africinvest.erp.dto.fund.SubFundDto;
import com.africinvest.erp.dto.fund.SubFundExportDto;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.fund.SubFundRepository;
import com.africinvest.erp.repository.specification.SubFundSpecification;
import com.africinvest.erp.service.Fund.ISubFundExportWithVisibilityService;
import com.africinvest.erp.service.Fund.ISubFundService;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.impl.exportExcelCSV.TemplateGenerationServiceImpl;
import com.africinvest.erp.service.impl.exportExcelCSV.generic.GenericExportService;
import com.africinvest.utils.FileUtils;
import lombok.AllArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

@Service
@AllArgsConstructor
public class SubFundExportWithVisibilityServiceImpl implements ISubFundExportWithVisibilityService {

    private final SubFundRepository subFundRepository;
    private final SubFundMapper subFundMapper;
    private final ISubFundService subFundService;
    private final ICellBuilder<SubFundDto> cellBuilder;
    private final DocumentMapper documentMapper;
    private final DocumentRepository documentRepository;
    @Value("${application.temporaryFileImport}")
    private String exportPath;
    private  final TemplateGenerationServiceImpl  templateGenerationService;
    private static final int NUMBER_OF_COLUMNS_PER_RATIO = 5;



    @Override
    public DocumentDto exportSubFunds(SpecificationConfig specificationConfig, SubFundExportDto subFundExportDto, Date date,Long fundId) {
        Specification<SubFund> spec ;
        if(fundId!=null)
        {
            spec= Specification.where(SubFundSpecification.hasFundId(fundId));
        }
        else
        {
            spec=Specification.where(null);
        }
         spec=spec.and(SubFundSpecification.isActiveTrue())  ;

        specificationConfig.setSearchFields(Arrays.asList("fund.name","releaseYear","usageEndDate","repaymentStartDate")) ;
        Specification<SubFund> specification = Specification.where(
                new EntitySpecification<>(specificationConfig));
        spec=spec.and(specification);
        List<SubFund> subFunds=subFundRepository.findAll(spec);
        List<SubFundDto> subFundDtos=subFunds.stream().map(subFundMapper::subFundToSubFundDto).toList();
        subFundService.getLatestSubFundsStateForAllFunds(subFundDtos,date);

        return createAndSaveExportDocument(
                subFundExportDto, subFundDtos, this.cellBuilder, "subFunds.xlsx");
    }

    private DocumentDto createAndSaveExportDocument(SubFundExportDto subFundExportDto, List<SubFundDto> subFundDtos, ICellBuilder<SubFundDto> cellBuilder, String documentName) {
        String uniqueName = FileUtils.generateUniqueFileName();
        String filePath = exportPath + uniqueName + ".xlsx";
        Locale.setDefault(Locale.FRANCE);

        try (
                Workbook workbook = new XSSFWorkbook();
                FileOutputStream fos = new FileOutputStream(filePath)
        ) {

            Sheet sheet = workbook.createSheet("Export");

            int rowIndex = 0;
            Row firstHeaderRow = sheet.createRow(rowIndex++);

            CellStyle style = templateGenerationService.createMergedGrayStyleWithBorder(workbook);
            int firstColNum = 0;
            int lastColNum = NUMBER_OF_COLUMNS_PER_RATIO ;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "", firstColNum, lastColNum);
            firstColNum += NUMBER_OF_COLUMNS_PER_RATIO+1;
            lastColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "Ratio réglementaire", firstColNum, lastColNum);
            firstColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            lastColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "Ratio fiscal", firstColNum, lastColNum);
            firstColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            lastColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "Ratio hors catalogue", firstColNum, lastColNum);
            firstColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            lastColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "Ratio libre", firstColNum, lastColNum);
            firstColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            lastColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "Ratio OCA", firstColNum, lastColNum);
            firstColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            lastColNum += NUMBER_OF_COLUMNS_PER_RATIO;
            createDealMergedHeaderCell(sheet, firstHeaderRow, style, "Ratio OCA Catalogue", firstColNum, lastColNum);



            List<String> headers =
                    cellBuilder.createCellsHeader(subFundExportDto.getExportVisibilityListDto());

            Row headerRow = sheet.createRow(rowIndex++);

            for (int colIndex = 0; colIndex < headers.size(); colIndex++) {
                Cell cell = headerRow.createCell(colIndex);
                cell.setCellValue(headers.get(colIndex));
            }

            for (SubFundDto SubFundDto : subFundDtos) {

                List<String> values =
                        cellBuilder.createCellsValue(
                                SubFundDto,
                                subFundExportDto.getExportVisibilityListDto());

                Row row = sheet.createRow(rowIndex++);

                for (int colIndex = 0; colIndex < values.size(); colIndex++) {
                    Cell cell = row.createCell(colIndex);

                    String value = values.get(colIndex);

                    if (value != null) {
                        cell.setCellValue(value);
                    }
                }
            }
            workbook.write(fos);

            Document document =
                    new Document(
                            documentName,
                            uniqueName + ".xlsx",
                            filePath
                    );

            return documentMapper.documentToDocumentDto(
                    documentRepository.save(document)
            );


        } catch (  IOException e) {
            throw new RuntimeException(e);

        }
    }
    private void createDealMergedHeaderCell(Sheet sheet, Row row, CellStyle style, String title,
                                            int firstColNum, int lastColNum) {
        if (lastColNum - firstColNum >= 1) {
            CellRangeAddress cellRangeAddress = new CellRangeAddress(0, 0, firstColNum, lastColNum);
            sheet.addMergedRegion(cellRangeAddress);
            RegionUtil.setBorderTop(BorderStyle.THIN, cellRangeAddress, sheet);
            RegionUtil.setBorderBottom(BorderStyle.THIN, cellRangeAddress, sheet);
            RegionUtil.setBorderLeft(BorderStyle.THIN, cellRangeAddress, sheet);
            RegionUtil.setBorderRight(BorderStyle.THIN, cellRangeAddress, sheet);
        }
        Cell cell = row.createCell(firstColNum);
        cell.setCellValue(title);
        cell.setCellStyle(style);
    }


}
