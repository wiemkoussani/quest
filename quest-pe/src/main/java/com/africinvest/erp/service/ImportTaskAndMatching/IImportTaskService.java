package com.africinvest.erp.service.ImportTaskAndMatching;

import com.africinvest.erp.dto.ImportTaskAndMatching.ImportTaskDto;
import java.util.List;

public interface IImportTaskService {

  ImportTaskDto saveImportTask(ImportTaskDto importTaskDto);

  ImportTaskDto getImportTask(Long id);

  List<ImportTaskDto> getImportTasks();

  ImportTaskDto deleteImportTask(Long id);

  void deleteImportTasks();

}
