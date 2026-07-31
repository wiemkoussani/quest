package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.capTable.ExtractedCapTableDto;
import com.africinvest.erp.exception.AlreadyExistException;
import com.africinvest.erp.exception.BooleanException;
import com.africinvest.erp.exception.FundNotFoundException;
import com.africinvest.erp.exception.IncorrectException;
import com.africinvest.erp.exception.InvalidContentException;
import com.africinvest.erp.exception.MandatoryFieldException;
import com.africinvest.erp.exception.NotUniqueResultException;
import com.africinvest.erp.exception.ResultNotFoundException;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.web.multipart.MultipartFile;

public interface IShareholdingImportService {

  void importShareholding(MultipartFile multipartFile, AIUser user, String capTableName,
      Long companyId) throws IOException;

  List<ExtractedCapTableDto> getCapTablesDynamic(Long id, String capTableName, Long companyId,
      AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException;

  List<EnabledEntity> saveCaptablesDynamic(Long templateId,
      List<ExtractedCapTableDto> entities, List<EnabledEntity> enabledEntities, AIUser user)
      throws IOException, InvalidFormatException, FundNotFoundException;
}
