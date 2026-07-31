package com.africinvest.erp.service.impl.exportExcelCSV.fundRaising;

import com.africinvest.erp.converters.mappers.FundRaisingMapper;
import com.africinvest.erp.domain.fund.FundRaising;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.investor.InvestorVehicleDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FundRaisingCellBuilder implements ICellBuilder<FundRaising> {

  public static final String FundNameKey = "FUNDRAISING.TABLE.FUND_NAME";
  public static final String InvestorKey = "FUNDRAISING.TABLE.INVESTOR";
  public static final String InvestorVehicleKey = "FUNDRAISING.TABLE.VEHICLE";
  public static final String TempKey = "FUNDRAISING.TABLE.TEMP";
  public static final String FundRaisingStatusKey = "FUNDRAISING.TABLE.FUNDRAISING_STATUS";
  public static final String AmountKey = "FUNDRAISING.TABLE.AMOUNT";
  public static final String LeadsKey = "FUNDRAISING.TABLE.LEADS";
  public static final String NextActionKey = "FUNDRAISING.TABLE.NEXT_ACTION";
  private final IExportBuilder csvExportBuilder;
  private final FundRaisingMapper fundRaisingMapper;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      FundRaising entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForFundName(entity, exportVisibilityListDto);
    createCellForInvestor(entity, exportVisibilityListDto);
    createCellForInvestorVehicle(entity, exportVisibilityListDto);
    createCellForTemp(entity, exportVisibilityListDto);
    createCellForFundRaisingStatus(entity, exportVisibilityListDto);
    createCellForAmount(entity, exportVisibilityListDto);
    createCellForLeads(entity, exportVisibilityListDto);
    createCellForNextAction(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForNextAction(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    String actions =
        fundRaising.getActions().stream()
            .map(source -> String.valueOf(source.getNote()))
            .collect(Collectors.joining(","));
    this.csvExportBuilder.AddCellValue(actions, NextActionKey, exportVisibilityListDto);
  }

  private void createCellForLeads(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {

    String finalLeads =
        fundRaisingMapper.fundRaisingToFundRaisingGridDto(fundRaising).getSource().stream()
            .map(source -> source.getFirstName() + " " + source.getLastName())
            .collect(Collectors.joining(","));
    this.csvExportBuilder.AddCellValue(finalLeads, LeadsKey, exportVisibilityListDto);
  }

  private void createCellForAmount(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    Double amount = fundRaisingMapper.fundRaisingToFundRaisingDto(fundRaising).getAmount();
    this.csvExportBuilder.AddCellValue(String.valueOf(amount), AmountKey, exportVisibilityListDto);
  }

  private void createCellForFundRaisingStatus(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    String status =
        fundRaising.getFundRaisingStatus() == null
            ? ""
            : ExportUtils.csvInjectionProtection(fundRaising.getFundRaisingStatus().getValue());
    this.csvExportBuilder.AddCellValue(status, FundRaisingStatusKey, exportVisibilityListDto);
  }

  private void createCellForTemp(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    String temp = "";
    if (fundRaisingMapper.fundRaisingToFundRaisingDto(fundRaising).getTemperature() != null) {
      temp =
          String.valueOf(
              fundRaisingMapper
                  .fundRaisingToFundRaisingDto(fundRaising)
                  .getTemperature()
                  .getValue());
    }
    this.csvExportBuilder.AddCellValue(temp, TempKey, exportVisibilityListDto);
  }

  private void createCellForInvestorVehicle(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    String investorVehicleName = "";
    InvestorVehicleDto inv =
        fundRaisingMapper.fundRaisingToFundRaisingDto(fundRaising).getInvestorVehicle();
    if (inv != null) {
      investorVehicleName = String.valueOf(inv.getName());
    }
    this.csvExportBuilder.AddCellValue(
        investorVehicleName, InvestorVehicleKey, exportVisibilityListDto);
  }

  private void createCellForInvestor(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    String investorName = fundRaising.getInvestor().getSummary().getName();
    String investorCellName =
        fundRaising.getInvestor() == null || (investorName == null)
            ? ""
            : ExportUtils.csvInjectionProtection(investorName);
    this.csvExportBuilder.AddCellValue(investorCellName, InvestorKey, exportVisibilityListDto);
  }

  private void createCellForFundName(
      FundRaising fundRaising, List<ExportVisibilityDto> exportVisibilityListDto) {
    String fundName =
        fundRaising.getFundName() == null
            ? ""
            : ExportUtils.csvInjectionProtection(fundRaising.getFundName().getShortName());
    this.csvExportBuilder.AddCellValue(fundName, FundNameKey, exportVisibilityListDto);
  }
}
