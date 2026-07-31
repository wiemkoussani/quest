package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.*;
import java.io.IOException;
import java.io.InputStream;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface INoticeTemplateGenerationService {

  DocumentDto generateTemplateFromFile(InputStream fileInputStream, Long templateId, Long fundId, AIUser user)
      throws InvalidFormatException, IOException, InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, ResultNotFoundException, AlreadyExistException, AccessRightsException;

}
