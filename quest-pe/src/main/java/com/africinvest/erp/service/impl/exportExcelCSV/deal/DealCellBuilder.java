package com.africinvest.erp.service.impl.exportExcelCSV.deal;

import com.africinvest.erp.converters.mappers.DealCompanyMapper;
import com.africinvest.erp.converters.mappers.GICSMapper;
import com.africinvest.erp.converters.mappers.LocationMapper;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class DealCellBuilder implements ICellBuilder<Deal> {

  public static final String CompanyKey = "TABLE.COMPANY";
  public static final String DealTempKey = "TABLE.DEAL_TEMP";
  public static final String FundKey = "TABLE.FUNDS";
  public static final String DealStatusKey = "TABLE.DEAL_STATUS";
  public static final String DealSubStatusKey = "TABLE.SUB_STATUS";
  public static final String TypeKey = "TABLE.TYPE";
  public static final String SectorsKey = "TABLE.SECTORS";
  public static final String RegionKey = "TABLE.REGION";
  public static final String FundInvestmentSizeKey = "DEAL.FUND_INVESTMENT_SIZE";
  public static final String CurrencyKey = "TABLE.CCY";
  public static final String OfficeKey = "TABLE.OFFICE";

  private final IExportBuilder csvExportBuilder;
  private final LocationMapper locationMapper;
  private final DealCompanyMapper dealCompanyMapper;
  private final GICSMapper gICSMapper;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Override
  public List<String> createCellsValue(
      Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    createCellCompany(deal, exportVisibilityDtoList);
    createCellDealTemp(deal, exportVisibilityDtoList);
    createCellFund(deal, exportVisibilityDtoList);
    createCellDealStatus(deal, exportVisibilityDtoList);
    createCellDealSubStatus(deal, exportVisibilityDtoList);
    createCellType(deal, exportVisibilityDtoList);
    createCellSectors(deal, exportVisibilityDtoList);
    createCellRegion(deal, exportVisibilityDtoList);
    createCellFundInvestmentSize(deal, exportVisibilityDtoList);
    createCellCurrency(deal, exportVisibilityDtoList);
    createCellOffice(deal, exportVisibilityDtoList);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityDtoList);
  }


  private void createCellOffice(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    Company company = deal.getCompany();
    String officeCell =
        (company == null || company.getOffice() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(company.getOffice().getOfficeName());
    this.csvExportBuilder.AddCellValue(officeCell, this.OfficeKey, exportVisibilityDtoList);
  }

  private void createCellCurrency(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String currencyCell =
        deal.getCurrency() == null
            ? ""
            : ExportUtils.csvInjectionProtection(deal.getCurrency().getName());
    this.csvExportBuilder.AddCellValue(currencyCell, this.CurrencyKey, exportVisibilityDtoList);
  }

  private void createCellFundInvestmentSize(
      Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    DecimalFormat df = (DecimalFormat) DecimalFormat.getNumberInstance(Locale.FRANCE);

    String fundInvestmentCell =
        (deal.getFirstInvestment() == null || deal.getFirstInvestment().getInvestmentSize() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(
                df.format(deal.getFirstInvestment().getInvestmentSize()).replace('\u202F', ' ')
                    .replace('\u00A0', ' '));
    this.csvExportBuilder.AddCellValue(
        fundInvestmentCell, this.FundInvestmentSizeKey, exportVisibilityDtoList);
  }

  private void createCellRegion(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    Company company = deal.getCompany();
    String regionCell =
        (company.getFullAddress() == null || company.getFullAddress().getCountry() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(
                locationMapper.locationToLocationDto(company.getFullAddress().getCountry()).getName());
    this.csvExportBuilder.AddCellValue(regionCell, this.RegionKey, exportVisibilityDtoList);
  }

  private void createCellSectors(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    Company company = deal.getCompany();

    String sectorCell =
        company == null ? "" : ExportUtils.csvInjectionProtection(sectorName(company));
    this.csvExportBuilder.AddCellValue(sectorCell, this.SectorsKey, exportVisibilityDtoList);
  }

  private void createCellType(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String dealType =
        deal.getOperationType() == null
            ? ""
            : ExportUtils.csvInjectionProtection(deal.getOperationType().getValue());
    this.csvExportBuilder.AddCellValue(dealType, this.TypeKey, exportVisibilityDtoList);
  }

  private void createCellDealSubStatus(
      Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String dealSubStatus =
        deal.getSubStatus() == null
            ? ""
            : ExportUtils.csvInjectionProtection(deal.getSubStatus().getValue());
    this.csvExportBuilder.AddCellValue(
        dealSubStatus, this.DealSubStatusKey, exportVisibilityDtoList);
  }

  private void createCellDealStatus(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String dealStatus =
        deal.getDynamicLifeCycle() == null
            ? ""
            : ExportUtils.csvInjectionProtection(
                deal.getDynamicLifeCycle().getWorkflowInstance().getCurrentStatus().getLabel());
    this.csvExportBuilder.AddCellValue(dealStatus, this.DealStatusKey, exportVisibilityDtoList);
  }

  private void createCellFund(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String fundCell =
        (deal.getFirstInvestment() == null
            || deal.getFirstInvestment().getInvestmentEntity() == null)
            ? ""
            : ExportUtils.csvInjectionProtection(
                deal.getFirstInvestment().getInvestmentEntity().getShortName());
    this.csvExportBuilder.AddCellValue(fundCell, this.FundKey, exportVisibilityDtoList);
  }

  private void createCellDealTemp(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    String dealTemp =
        deal.getHotDeal() == null
            ? ""
            : ExportUtils.csvInjectionProtection(deal.getHotDeal().getValue());
    this.csvExportBuilder.AddCellValue(dealTemp, this.DealTempKey, exportVisibilityDtoList);
  }

  private void createCellCompany(Deal deal, List<ExportVisibilityDto> exportVisibilityDtoList) {
    Company company = deal.getCompany();
    String companyCell =
        company == null ? "" : ExportUtils.csvInjectionProtection(company.getShortName());
    this.csvExportBuilder.AddCellValue(companyCell, this.CompanyKey, exportVisibilityDtoList);
  }

  private String sectorName(Company company) {
    String name = "";
    Set<GICSDto> sectors = this.getCompanySectors(company);
    for (GICSDto sector : sectors) {
      if (sector.getName() != null) {
        name += sector.getName().concat(",");
      }
    }
    name = name.endsWith(",") ? name.substring(0, name.length() - 1) : "";
    return name;
  }

  protected Set<GICSDto> getCompanySectors(Company company) {
    return gICSMapper.getCompanySectors(company);
  }
}
