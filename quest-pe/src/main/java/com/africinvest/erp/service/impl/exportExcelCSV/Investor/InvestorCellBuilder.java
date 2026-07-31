package com.africinvest.erp.service.impl.exportExcelCSV.Investor;

import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Country;
import com.africinvest.erp.domain.parameter.Region;
import com.africinvest.erp.domain.parameter.SubRegion;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.service.exportExcelCSV.generic.ICellBuilder;
import com.africinvest.erp.service.exportExcelCSV.generic.IExportBuilder;
import com.africinvest.utils.ExportUtils;
import com.africinvest.utils.constants.RegexConstants;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvestorCellBuilder implements ICellBuilder<Investor> {

  public static final String SHORT_NAME = "INVESTORS.TABLE.NAME";
  public static final String CATEGORY = "INVESTORS.TABLE.CATEGORY";
  public static final String STATUS = "INVESTORS.TABLE.STATUS";
  public static final String ADDRESS = "INVESTORS.TABLE.ADDRESS";
  public static final String ABOUT = "INVESTORS.TABLE.ABOUT";
  public static final String COUNTRY = "INVESTORS.TABLE.COUNTRY";
  private final IExportBuilder csvExportBuilder;

  @Override
  public List<String> createCellsHeader(List<ExportVisibilityDto> exportVisibilityListDto) {
    return this.csvExportBuilder.getVisibleCellsHeader(exportVisibilityListDto);
  }



  @Transactional
  @Override
  public List<String> createCellsValue(
      Investor entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    createCellForName(entity, exportVisibilityListDto);
    createCellForCategory(entity, exportVisibilityListDto);
    createCellForStatus(entity, exportVisibilityListDto);
    createCellForAddress(entity, exportVisibilityListDto);
    createCellForAbout(entity, exportVisibilityListDto);
    createCellForCountry(entity, exportVisibilityListDto);
    return this.csvExportBuilder.getVisibleCellsValue(exportVisibilityListDto);
  }

  private void createCellForCountry(
      Investor investor, List<ExportVisibilityDto> exportVisibilityListDto) {
    String countriesName = getCountriesName(investor.getCountries());

    this.csvExportBuilder.AddCellValue(countriesName, COUNTRY, exportVisibilityListDto);
  }

  private void createCellForAbout(
      Investor investor, List<ExportVisibilityDto> exportVisibilityListDto) {
    String about = "";
    if (investor.getAbout() != null) {
      org.jsoup.nodes.Document doc = Jsoup.parse(investor.getAbout());
      about = doc.text().replaceAll(RegexConstants.NEWLINE, "");
    }

    this.csvExportBuilder.AddCellValue(about, ABOUT, exportVisibilityListDto);
  }

  private void createCellForAddress(
      Investor investor, List<ExportVisibilityDto> exportVisibilityListDto) {
    String address = "";
    if (investor.getFullAddress() != null) {
      address = investor.getFullAddress().getAddress();
    }
    this.csvExportBuilder.AddCellValue(address, ADDRESS, exportVisibilityListDto);
  }

  private void createCellForStatus(
      Investor entity, List<ExportVisibilityDto> exportVisibilityListDto) {
    String status =
        entity.getStatus() == null
            ? ""
            : ExportUtils.csvInjectionProtection(
                entity.getStatus().toString().replace("_", " ").toLowerCase());

    this.csvExportBuilder.AddCellValue(status, STATUS, exportVisibilityListDto);
  }

  private void createCellForCategory(
      Investor investor, List<ExportVisibilityDto> exportVisibilityListDto) {
    String category =
        investor.getInvestorCategory() == null ? "" : investor.getInvestorCategory().getValue();
    this.csvExportBuilder.AddCellValue(category, CATEGORY, exportVisibilityListDto);
  }

  private void createCellForName(
      Investor investor, List<ExportVisibilityDto> exportVisibilityListDto) {
    String investorName = investor.getSummary().getName();
    investorName = investorName == null ? "" : ExportUtils.csvInjectionProtection(investorName);
    this.csvExportBuilder.AddCellValue(investorName, SHORT_NAME, exportVisibilityListDto);
  }

  private String getCountriesName(List<Location> countries) {
    String name = "";
    int i = 0;
    for (Location country : countries) {
      i++;
      if (country instanceof Region region1) {
        if (i == countries.size()) {
          name = name.concat(region1.getName());
        } else {
          name = name.concat(region1.getName()).concat(",");
        }
      } else if (country instanceof SubRegion region) {
        if (i == countries.size()) {
          name = name.concat(region.getName());
        } else {
          name = name.concat(region.getName()).concat(",");
        }
      } else if (country instanceof Country country1) {
        if (i == countries.size()) {
          name = name.concat(country1.getName());
        } else {
          name = name.concat(country1.getName()).concat(",");
        }
      }
    }
    return name;
  }
}
