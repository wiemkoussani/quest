package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.importExcel.notice.noticeFromFile.NoticeFileInfoDto;
import com.africinvest.erp.dto.notice.NoticeImportTemplateDto;
import com.africinvest.erp.exception.AccessRightsException;
import com.africinvest.erp.exception.*;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface INoticeTemplateExportService {

  DocumentDto exportNoticeTemplate(NoticeImportTemplateDto configDto, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException;

  DocumentDto generateNoticeTemplateFromFile(Long fundId,
      List<NoticeFileInfoDto> noticeFileInfoList, AIUser user)
      throws InvalidContentException, IncorrectException, MandatoryFieldException, NotUniqueResultException, BooleanException, IOException, ResultNotFoundException, AlreadyExistException, AccessRightsException;

  DocumentDto exportNoticeTemplate(HttpServletRequest request, HttpServletResponse response,
      NoticeImportTemplateDto configDto) throws DocumentNotFoundException;

}
