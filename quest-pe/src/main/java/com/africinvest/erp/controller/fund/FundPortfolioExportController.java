package com.africinvest.erp.controller.fund;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.PortfolioExportDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.fund.PortfolioExportParamDto;
import com.africinvest.erp.exception.DocumentNotFoundException;
import com.africinvest.erp.exception.IllegalStatementException;
import com.africinvest.erp.service.exportExcelCSV.portfolio.IPortfolioExportService;
import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/funds/export-portfolios")
public class FundPortfolioExportController {

  private final Logger logger = LoggerFactory.getLogger(this.getClass());
  private final IPortfolioExportService portfolioExportService;

  @PostMapping(value = "/filter")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportFundPortfolioToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportFiltredDeals(HttpServletRequest request,
      HttpServletResponse response, @RequestBody PortfolioExportParamDto dateAndFcyAndFilter) {
    try {
      DocumentDto document = portfolioExportService.exportFiltredDeals(request, response,
          dateAndFcyAndFilter);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @PostMapping(value = "/{fundId}")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportFundPortfolioToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportFiltredDealsByFund(
      @PathVariable Long fundId) {
    try {
      DocumentDto document = portfolioExportService.exportFiltredDealsByFund(fundId);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }


  @PostMapping("/all")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportFundPortfolioToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportAllDeals(HttpServletRequest request,
      HttpServletResponse response, @RequestBody PortfolioExportParamDto dateAndFcy) {
    try {
      DocumentDto document = portfolioExportService.exportAllDeals(request, response, dateAndFcy);
      return new ResponseEntity<>(document, HttpStatus.OK);
    } catch (DocumentNotFoundException e) {
      // TODO Auto-generated catch block
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }

  @PostMapping(value = "/deals/export")
  @ResponseStatus(value = HttpStatus.OK)
  @PreAuthorize(value = "hasPermission(#user,'exportFundPortfolioToExcel')")
  public @ResponseBody ResponseEntity<DocumentDto> exportPortfolioDeals(
      HttpServletRequest request,
      HttpServletResponse response,
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "creationDate")
      String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "fcy", required = false, defaultValue = "1") int fcy,
      @RequestParam(name = "date", required = false) Long calculationDate,
      @RequestParam(name = "displayedFollowOn", required = false, defaultValue = "false")
      String displayedFollowOn,
      @RequestParam(name = "portfolioType", required = false, defaultValue = "all")
      String portfolioType,
      @RequestBody PortfolioExportDto portfolioExportDto) {
    Date date;
    if (calculationDate == null) {
      date = new Date();
    } else {
      date = new Date(calculationDate);
    }
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    DocumentDto document;
    try {
      document = portfolioExportService.exportPortfolioDeals(request, response, portfolioExportDto,
          specificationConfig, fcy, date, displayedFollowOn, portfolioType);
    } catch (IllegalStatementException e) {
      logger.error("An error occurred", e);
      return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    return new ResponseEntity<>(document, HttpStatus.OK);
  }

}
