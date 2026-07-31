package com.africinvest.erp.controller.grantmanagement;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryDto;
import com.africinvest.erp.dto.grantmanagement.ImportExceptionsHistoryFilter;
import com.africinvest.erp.service.grantmanagement.IImportExceptionHistoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/grant/import/exceptions/history")
@RequiredArgsConstructor
public class ImportExceptionsHistoryController {

  private final IImportExceptionHistoryService importExceptionsHistoryService;

  @GetMapping()
  public List<ImportExceptionsHistoryDto> findAll() {
    return importExceptionsHistoryService.findAll();
  }

  @PostMapping(value = "/page")
  public ResponseEntity<ResultListWrapper<ImportExceptionsHistoryDto>> findByPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "id") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "ASC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody ImportExceptionsHistoryFilter filter) {
    PageRequest pageRequest = PageRequest.of(page - 1, itemPerPage);
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(importExceptionsHistoryService.getHistoryPage(filter, pageRequest, specificationConfig), HttpStatus.OK);
  }
}
