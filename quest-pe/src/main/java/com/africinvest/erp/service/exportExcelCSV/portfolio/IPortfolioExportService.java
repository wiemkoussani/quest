package com.africinvest.erp.service.exportExcelCSV.portfolio;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.PortfolioExportDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.PortfolioExportParamDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IPortfolioExportService {

  public DocumentDto exportAllDeals(HttpServletRequest request, HttpServletResponse response,
      PortfolioExportParamDto dateAndFcy)
      throws DocumentNotFoundException, IllegalStatementException;

  public DocumentDto exportFiltredDeals(HttpServletRequest request, HttpServletResponse response,
      PortfolioExportParamDto dateAndFcy)
      throws DocumentNotFoundException, IllegalStatementException;

  public DocumentDto exportFiltredDealsByFund(Long fundId)
      throws DocumentNotFoundException, IllegalStatementException;

  public DocumentDto exportFiltredInvestorPortfolios(HttpServletRequest request,
      HttpServletResponse response,
      PortfolioExportParamDto dateAndFcyAndFilter)
      throws DocumentNotFoundException, IllegalStatementException;

  DocumentDto exportPortfolioDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      PortfolioExportDto portfolioExportDto,
      SpecificationConfig specificationConfig,
      int fcy,
      Date date,
      String displayedFollowOn,
      String portfolioType)
      throws IllegalStatementException;
}
