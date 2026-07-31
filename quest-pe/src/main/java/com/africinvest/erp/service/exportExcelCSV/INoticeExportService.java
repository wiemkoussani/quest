package com.africinvest.erp.service.exportExcelCSV;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.notice.NoticeFilterDto;
import com.africinvest.erp.dto.notice.NoticePdfDataDto;
import java.io.IOException;
import org.springframework.transaction.annotation.Transactional;

public interface INoticeExportService {

  DocumentDto exportNoticeDetails(NoticeFilterDto filter) throws IOException;

  @Transactional
  DocumentDto getNoticeDocument(NoticePdfDataDto noticeData);

}
