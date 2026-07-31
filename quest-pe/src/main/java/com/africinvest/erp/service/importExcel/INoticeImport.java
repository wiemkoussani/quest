package com.africinvest.erp.service.importExcel;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.importExcel.EnabledEntity;
import com.africinvest.erp.dto.importExcel.notice.ExtractedNoticeDto;
import com.africinvest.erp.exception.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;

public interface INoticeImport {

  void importNotices(File file, AIUser user) throws IOException;

  List<ExtractedNoticeDto> getNoticesDynamic(Long id, AIUser user);

  List<EnabledEntity> saveNoticesDynamic(Long templateId, Long fileId,
      List<ExtractedNoticeDto> entities, List<EnabledEntity> enabledEntities, AIUser user)
      throws IOException, InvalidFormatException, FundNotFoundException;

}
