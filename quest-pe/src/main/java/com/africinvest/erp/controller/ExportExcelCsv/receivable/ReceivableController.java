package com.africinvest.erp.controller.ExportExcelCsv.receivable;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.fundRaising.EventCalendarDto;
import com.africinvest.erp.dto.receivable.ReceivableDto;
import com.africinvest.erp.dto.receivable.ReceivableFilterDto;
import com.africinvest.erp.exception.custom.DealNotFoundException;
import com.africinvest.erp.service.Commons.IReceivableService;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/receivables")
public class ReceivableController {

  private final IReceivableService receivableService;
  private final Logger logger = LoggerFactory.getLogger(this.getClass());

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ReceivableDto>> getReceivablePage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "invoiceDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestParam(name = "receivableType", required = false, defaultValue = "all") String receivableType,
      @RequestBody ReceivableFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(
        receivableService.getReceivablesPage(filter, pageRequest, specificationConfig,
            receivableType, null),
        HttpStatus.OK);
  }

  @PostMapping(value = "/page/revision")
  public ResponseEntity<ResultListWrapper<ReceivableDto>> getReceivablePageAtSpecificRevision(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "revisionId", required = false) Integer revisionId,
      @RequestBody ReceivableFilterDto filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    return new ResponseEntity<>(
        receivableService.getReceivablesPage(filter, pageRequest, null,
            null, revisionId),
        HttpStatus.OK);
  }

  @PostMapping(value = "/filter")
  public ResponseEntity<ResultListWrapper<ReceivableDto>> getFilteredReceivables(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemsPerPage", required = false, defaultValue = "20") int itemsPerPage,
      @RequestBody ReceivableFilterDto filter) {
    return new ResponseEntity<>(
        receivableService.getFiltredReceivables(filter, page, itemsPerPage), HttpStatus.OK);
  }

  @GetMapping(value = "/event/calendar")
  public ResponseEntity<List<EventCalendarDto>> getEventReceivables(
      @RequestParam(name = "startDate", required = true) String startDate,
      @RequestParam(name = "endDate", required = true) String endDate) {
    return new ResponseEntity<>(
        receivableService
            .getEventsBetweenDates(new Date(Long.valueOf(startDate)),
                new Date(Long.valueOf(endDate))),
        HttpStatus.OK);
  }

  @PostMapping("/investors")
  @PreAuthorize(value = "hasPermission(#user,'addReceivable')")
  public ResponseEntity<ReceivableDto> savePortfolioReceivableAndNotifyDealTeam(@RequestBody ReceivableDto receivable) {
    ResponseEntity<ReceivableDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      responseEntity = new ResponseEntity<>(
          receivableService.saveInvestorsReceivables(receivable),
          HttpStatus.CREATED);
    } catch (DealNotFoundException e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

  @PostMapping("/convert/amount")
  public ResponseEntity<ReceivableDto> convertAmountToFundCcyAmount(@RequestBody ReceivableDto receivable) {
    ResponseEntity<ReceivableDto> responseEntity = new ResponseEntity<>(
        HttpStatus.BAD_REQUEST);
    try {
      responseEntity = new ResponseEntity<>(
          receivableService.convertAmountToFundCcyAmount(receivable),
          HttpStatus.CREATED);
    } catch (Exception e) {
      logger.error("An error occurred", e);
    }
    return responseEntity;
  }

}
