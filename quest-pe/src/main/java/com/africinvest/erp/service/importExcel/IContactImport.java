package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.contacts.ExtractedContactDto;
import com.africinvest.erp.exception.AfricinvestEntitySummaryNotFoundException;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface IContactImport {

  void importContacts(File file, AIUser user) throws IOException;

  List<ExtractedContactDto> getContactsDynamic(Long id, AIUser user);

  List<EnabledEntity> saveContactsDynamic(Long templateId, Long fileId,
                                          List<ExtractedContactDto> entities, List<EnabledEntity> enabledEntities,
                                          List<String> selectedSheets, List<String> selectedColumns, AIUser user)
      throws IOException, InvalidFormatException, AfricinvestEntitySummaryNotFoundException;
}
