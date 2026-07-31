package com.africinvest.erp.controller.ExportExcelCsv.committee;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.exportCSVExcel.committee.CommitteeExportDto;
import com.africinvest.erp.service.committee.ICommitteeExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("erp/committee")
public class CommitteeExportController {
  private final ICommitteeExportService committeeExportService;

  @PostMapping("export")
  public ResponseEntity<DocumentDto> getCommitteesPage(
      @RequestParam(name = "page", required = false, defaultValue = "1") int page,
      @RequestParam(name = "itemPerPage", required = false, defaultValue = "20") int itemPerPage,
      @RequestParam(name = "sortField", required = false, defaultValue = "date") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm,
      @RequestBody CommitteeExportDto committeeExportDto)
      throws NoSuchFieldException {

    SpecificationConfig specificationConfig =
        new SpecificationConfig(sortField, order, groupByField, searchTerm);
    return new ResponseEntity<>(
        committeeExportService.exportCommittee(specificationConfig, committeeExportDto),
        HttpStatus.OK);
  }
}
