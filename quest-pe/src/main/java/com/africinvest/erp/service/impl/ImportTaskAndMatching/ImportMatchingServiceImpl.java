package com.africinvest.erp.service.impl.ImportTaskAndMatching;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.ImportMatchingMapper;
import com.africinvest.erp.domain.ImportTaskAndMatching.ImportMatching;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.ImportTaskAndMatching.ImportMatchingDto;
import com.africinvest.erp.dto.importExcel.ImportTypeEnum;
import com.africinvest.erp.repository.importTask.ImportMatchingRepository;
import com.africinvest.erp.service.ImportTaskAndMatching.IImportMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImportMatchingServiceImpl implements IImportMatchingService {

  private final ImportMatchingRepository importMatchingRepository;
  private final SessionBean session;
  private final ImportMatchingMapper importMatchingMapper;

  public ImportMatchingDto saveImportMatching(ImportMatchingDto importMatchingDto) {
    ImportMatching importMatching = importMatchingMapper.importMatchingDtoToImportMatching(importMatchingDto);
    importMatching.setUser(session.getUser());
    if (!importMatchingRepository.existsByNameAndUser(importMatching.getName(),
        session.getUser())) {
      importMatchingRepository.saveAndFlush(importMatching);
    } else {
      ImportMatching existingImportMatching = importMatchingRepository.findByNameAndUser(
          importMatching.getName(), session.getUser());
      importMatching.setId(existingImportMatching.getId());
      importMatchingRepository.saveAndFlush(importMatching);
    }
    return importMatchingMapper.importMatchingToImportMatchingDto(importMatching);
  }

  public ImportMatchingDto getImportMatching(String name) {
    AIUser currentUser = session.getUser();
    ImportMatching importMatching = importMatchingRepository.findByName(name);
    if (importMatching == null || !importMatching.getUser().equals(currentUser)) {
      return null;
    } else {
      return importMatchingMapper.importMatchingToImportMatchingDto(importMatching);
    }
  }

  public List<ImportMatchingDto> getImportMatchingsByType(ImportTypeEnum type) {
    AIUser currentUser = session.getUser();
    List<ImportMatching> importMatchings = importMatchingRepository.findAllByUserAndType(
        currentUser, type);
    List<ImportMatchingDto> importMatchingsDto = new ArrayList<>();
    for (ImportMatching importMatching : importMatchings) {
      importMatchingsDto.add(importMatchingMapper.importMatchingToImportMatchingDto(importMatching));
    }
    return importMatchingsDto;
  }

  public List<ImportMatchingDto> getImportMatchings() {
    AIUser currentUser = session.getUser();
    List<ImportMatching> importMatchings = importMatchingRepository.findAllByUser(currentUser);
    List<ImportMatchingDto> importMatchingsDto = new ArrayList<>();
    for (ImportMatching importMatching : importMatchings) {
      importMatchingsDto.add(importMatchingMapper.importMatchingToImportMatchingDto(importMatching));
    }
    return importMatchingsDto;
  }

  public void deleteImportMatching(Long id) {
    importMatchingRepository.deleteById(id);
  }

  public void deleteImportMatchings() {
    importMatchingRepository.deleteAll();
  }
}
