package com.africinvest.erp.service.outlook;

import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.MeetingDto;
import com.africinvest.erp.dto.company.OutlookMeetingParametersDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.task.ManualTaskDto;
import com.africinvest.erp.exception.NotAllowedFileContentType;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.FileNotFoundException;
import java.io.IOException;

public interface IOutlookService {


  public ManualTaskDto saveManualTask(ManualTaskDto manualTask);


  public DocumentDto uploadDocumentWithOwner(HttpServletRequest request,
      HttpServletResponse response)
      throws FileNotFoundException, IOException, NotAllowedFileContentType;


  public boolean saveSentMails(MimeMessage message) throws MessagingException;

  public OutlookMeetingParametersDto getMeetingParameters();

  public ResultListWrapper<MeetingDto> getMeetingsByPage(int pageNumber);

}
