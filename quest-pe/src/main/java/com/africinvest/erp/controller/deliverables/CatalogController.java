package com.africinvest.erp.controller.deliverables;

import com.africinvest.erp.domain.deliverable.MetricDefinition;
import com.africinvest.erp.dto.deliverables.CatalogConfigurationDto;
import com.africinvest.erp.dto.deliverables.MetricDto;
import com.africinvest.erp.dto.deliverables.MetricExcelLikeRow;
import com.africinvest.erp.dto.deliverables.MetricSectionDto;
import com.africinvest.erp.service.Deliverables.ICatalogService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/catalog/metrics")
public class CatalogController {

  private final ICatalogService catalogService;


  @PostMapping()
  public ResponseEntity<List<MetricSectionDto>> saveCatalog(
      @RequestBody CatalogConfigurationDto catalogConfig) {

    return new ResponseEntity<>(catalogService.saveCatalog(catalogConfig),
        HttpStatus.CREATED);
  }


  @PostMapping(value = "/companies/{companyId}")
  public ResponseEntity<MetricExcelLikeRow> addCompanySpecificMetric(@PathVariable Long companyId,
      @RequestBody MetricDto metricDto) {
    return new ResponseEntity<>(
        catalogService.addCompanySpecificMetric(companyId, metricDto),
        HttpStatus.CREATED);
  }

  @GetMapping()
  public ResponseEntity<List<MetricSectionDto>> getCatalog() {
    return new ResponseEntity<>(catalogService.getCatalog(), HttpStatus.OK);

  }

  @GetMapping(value = "/filter")
  public ResponseEntity<List<MetricSectionDto>> getFiltredCatalog(
      @RequestParam(name = "filterWord", required = false) String filterWord) {
    return new ResponseEntity<>(catalogService.getfiltredCatalog(filterWord),
        HttpStatus.OK);

  }


  @GetMapping(value = "/definitions/{id}")
  public ResponseEntity<List<MetricDefinition>> getMetricDefinition(@PathVariable Long id) {
    return new ResponseEntity<>(catalogService.getMetricDefinition(id),
        HttpStatus.OK);
  }

}
