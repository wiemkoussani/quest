package com.africinvest.erp.controller.ImportTaskAndMatching;

import com.africinvest.erp.dto.ImportTaskAndMatching.ImportTaskDto;
import com.africinvest.erp.service.ImportTaskAndMatching.IImportTaskService;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/import/tasks")
public class ImportTaskController {

  private final IImportTaskService importTaskService;


  @PostMapping()
  public @ResponseBody ResponseEntity<ImportTaskDto> saveImportTask(
      @RequestBody ImportTaskDto importTaskDto) {
    ImportTaskDto importTask = importTaskService.saveImportTask(importTaskDto);
    return new ResponseEntity<>(importTask, HttpStatus.OK);
  }

  @GetMapping("/{id}")
  public @ResponseBody ResponseEntity<ImportTaskDto> getImportTask(@PathVariable Long id) {
    ImportTaskDto importTask = importTaskService.getImportTask(id);
    if (importTask == null) {
      return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
    } else {
      return new ResponseEntity<>(importTask, HttpStatus.OK);
    }
  }

  @GetMapping("/date/{id}")
  public @ResponseBody ResponseEntity<LocalDate> getImportTaskCreationDate(@PathVariable Long id) {
    ImportTaskDto importTask = importTaskService.getImportTask(id);
    return new ResponseEntity<>(
        LocalDate.ofInstant(importTask.getCreationDate().toInstant(), ZoneId.systemDefault()),
        HttpStatus.OK);
  }

  @GetMapping("/all")
  public @ResponseBody ResponseEntity<List<ImportTaskDto>> getImportTasks() {
    List<ImportTaskDto> importTasks = importTaskService.getImportTasks();
    return new ResponseEntity<>(importTasks, HttpStatus.OK);
  }

  @DeleteMapping("/{id}")
  public @ResponseBody ResponseEntity<ImportTaskDto> deleteImportTask(@PathVariable Long id) {
    ImportTaskDto importTaskDto = importTaskService.deleteImportTask(id);
    return new ResponseEntity<>(importTaskDto, HttpStatus.OK);
  }

  @DeleteMapping("/all")
  public @ResponseBody ResponseEntity<Void> deleteImportTasks() {
    importTaskService.deleteImportTasks();
    return new ResponseEntity<>(HttpStatus.OK);
  }

}


