package com.africinvest.erp.controller.ImportTaskAndMatching;

import com.africinvest.erp.dto.ImportTaskAndMatching.ImportMatchingDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.service.ImportTaskAndMatching.IImportMatchingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/matching")
public class ImportMatchingController {

  private final IImportMatchingService importMatchingService;


  @PostMapping()
  public @ResponseBody ResponseEntity<ImportMatchingDto> saveImportMatching(
      @RequestBody ImportMatchingDto importMatchingDto) {
    ImportMatchingDto importMatching = importMatchingService.saveImportMatching(importMatchingDto);
    return new ResponseEntity<>(importMatching, HttpStatus.OK);
  }

  @GetMapping("/{name}")
  public @ResponseBody ResponseEntity<ImportMatchingDto> getImportMatching(
      @PathVariable String name) {
    ImportMatchingDto importMatching = importMatchingService.getImportMatching(name);
    if (importMatching == null) {
      return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    } else {
      return new ResponseEntity<>(importMatching, HttpStatus.OK);
    }
  }

  @GetMapping("/all")
  public @ResponseBody ResponseEntity<List<ImportMatchingDto>> getImportMatchings() {
    List<ImportMatchingDto> importMatchingDtos = importMatchingService.getImportMatchings();
    return new ResponseEntity<>(importMatchingDtos, HttpStatus.OK);
  }

  @GetMapping("/all/{type}")
  public @ResponseBody ResponseEntity<List<ImportMatchingDto>> getImportMatchingsByType(
      @PathVariable ImportTypeEnum type) {
    List<ImportMatchingDto> importMatchingDtos = importMatchingService.getImportMatchingsByType(
        type);
    return new ResponseEntity<>(importMatchingDtos, HttpStatus.OK);
  }

  @DeleteMapping("/{id}")
  public @ResponseBody ResponseEntity<Void> deleteImportMatching(@PathVariable Long id) {
    importMatchingService.deleteImportMatching(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @DeleteMapping("/all")
  public @ResponseBody ResponseEntity<Void> deleteImportTasks() {
    importMatchingService.deleteImportMatchings();
    return new ResponseEntity<>(HttpStatus.OK);
  }

}
