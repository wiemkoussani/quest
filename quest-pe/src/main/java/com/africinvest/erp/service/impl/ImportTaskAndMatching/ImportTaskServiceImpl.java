package com.africinvest.erp.service.impl.ImportTaskAndMatching;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ImportTaskMapper;
import com.africinvest.erp.domain.ImportTaskAndMatching.ImportTask;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.ImportTaskAndMatching.ImportTaskDto;
import com.africinvest.erp.repository.importTask.ImportTaskRepository;
import com.africinvest.erp.service.ImportTaskAndMatching.IImportTaskService;
import com.africinvest.erp.service.document.IDocumentService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImportTaskServiceImpl implements IImportTaskService {

  private final ImportTaskRepository importTaskRepository;
  private final SessionBean session;
  private final ImportTaskMapper importTaskMapper;
  private final IDocumentService documentService;

  public ImportTaskDto saveImportTask(ImportTaskDto importTaskDto) {
    importTaskDto.setCreationDate(new Date());
    ImportTask importTask = importTaskMapper.importTaskDtoToImportTask(importTaskDto);
    documentService.removeStagingTagFromDocument(importTask.getFile());
    documentService.removeStagingTagFromDocument(importTask.getTemplate());
    importTask.setUser(session.getUser());
    importTaskRepository.saveAndFlush(importTask);
    return importTaskMapper.importTaskToImportTaskDto(importTask);
  }

  public ImportTaskDto getImportTask(Long id) {
    AIUser currentUser = session.getUser();
    ImportTask importTask = importTaskRepository.findById(id).orElse(null);
    if (importTask == null || !importTask.getUser().equals(currentUser)) {
      return null;
    } else {
      return importTaskMapper.importTaskToImportTaskDto(importTask);
    }
  }

  public List<ImportTaskDto> getImportTasks() {
    AIUser currentUser = session.getUser();
    List<ImportTask> importTasks = importTaskRepository.findAllByUserOrderByCreationDateDesc(
        currentUser);
    List<ImportTaskDto> importTasksDto = new ArrayList<>();
    for (ImportTask importTask : importTasks) {
      importTasksDto.add(importTaskMapper.importTaskToImportTaskDto(importTask));
    }
    return importTasksDto;
  }

  public ImportTaskDto deleteImportTask(Long id) {
    ImportTaskDto importTaskDto = this.getImportTask(id);
    importTaskRepository.deleteById(id);
    return importTaskDto;
  }

  public void deleteImportTasks() {
    importTaskRepository.deleteAll();
  }

}
