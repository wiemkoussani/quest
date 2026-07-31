package com.africinvest.erp.service.outlook;

import com.africinvest.erp.dto.commons.OutlookActivityParametersDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.ExcessFileSize;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartHttpServletRequest;

public interface IOutlookActivityService {

  public List<DocumentDto> uploadMultipleDocument(MultipartHttpServletRequest request,
      HttpServletResponse response)
      throws IOException, NotAllowedFileContentType;

  public ResultListWrapper<ActivityDto> getActivitiesByPage(int pageNumber, String username,
      ActivityFilterDto filter);

  public OutlookActivityParametersDto getActivityParameters();


  public ActivityDto saveActivity(ActivityDto activity);


  public DocumentDto uploadDocument(MultipartHttpServletRequest request,
      HttpServletResponse response)
      throws FileNotFoundException, IOException, NotAllowedFileContentType, ExcessFileSize;

}
