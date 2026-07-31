package com.africinvest.erp.controller.shared.dynamicTable;

import com.africinvest.erp.domain.shared.TableColumn;
import com.africinvest.erp.dto.shared.dynamicTable.TableColumnDto;
import com.africinvest.erp.dto.shared.dynamicTable.TableVisibilityDetailsDto;
import com.africinvest.erp.enumerations.ComponentIdentifierForVisibilityEnum;
import com.africinvest.erp.service.impl.shared.dynamicTable.ITableVisibilityService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/erp/dynamic-table")
@RequiredArgsConstructor
public class TableVisibilityController {

  private final ITableVisibilityService dynamicTableService;

  @GetMapping
  public ResponseEntity<TableVisibilityDetailsDto> getDynamicTableColumnParam(
      @RequestParam ComponentIdentifierForVisibilityEnum qTableType) {
    return this.dynamicTableService.getTableColumnVisibility(qTableType);
  }

  @PostMapping
  public void setTableColumns(@RequestBody TableVisibilityDetailsDto dynamicTableProperties) {
    this.dynamicTableService.initVisibilityForTableColumns(dynamicTableProperties);
  }

  @PostMapping("/init-all")
  public void initVisibilityForTableColumnsList(
      @RequestBody TableVisibilityDetailsDto[] dynamicTableProperties) {
    this.dynamicTableService.initVisibilityForTableColumnsList(dynamicTableProperties);
  }

  @PutMapping
  public ResponseEntity<TableColumnDto> updateTemplate(
      @RequestBody TableColumn tableColumn, @RequestParam ComponentIdentifierForVisibilityEnum qTableType, @RequestParam Long configId) {
    return new ResponseEntity<>(
        this.dynamicTableService.updateVisibilityForOneColumn(tableColumn, qTableType, configId),
        HttpStatus.OK);
  }


  @PostMapping("/table-visibility-details")
  public void saveTableVisibilityDetails(
      @RequestBody TableVisibilityDetailsDto dynamicTableProperties) {
    this.dynamicTableService.saveTableVisibilityDetailsDto(dynamicTableProperties);
  }

  @PutMapping("/table-visibility-details")
  public void putTableVisibilityDetails(
      @RequestBody TableVisibilityDetailsDto dynamicTableProperties) {
    this.dynamicTableService.updateTableVisibilityDetailsDto(dynamicTableProperties);
  }


  @DeleteMapping("/table-visibility-details/{id}")
  public void deleteTableVisibilityDetails(@PathVariable Long id) {
    this.dynamicTableService.deleteTableVisibilityDetailsDto(id);
  }

  @GetMapping("/table-visibility-details")
  public ResponseEntity<List<TableVisibilityDetailsDto>> getTableVisibilityDetails(@RequestParam ComponentIdentifierForVisibilityEnum qTableType) {
    return new ResponseEntity<>(this.dynamicTableService.getAllTableVisibilityDetailsDto(qTableType), HttpStatus.OK);
  }


}
