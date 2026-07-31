package com.africinvest.erp.service.impl.outlook;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.OutlookActivityParametersDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.ActivityFilterDto;
import com.africinvest.erp.dto.crm.ActivityParametersDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.exception.ExcessFileSize;
import com.africinvest.erp.exception.NotAllowedFileContentType;
import com.africinvest.erp.service.Crm.IActivityParameterService;
import com.africinvest.erp.service.Crm.IActivityService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.outlook.IOutlookActivityService;
import java.io.IOException;
import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@Service
@RequiredArgsConstructor
public class OutlookActivityServiceImpl implements IOutlookActivityService {

  public static final int PAGE_SIZE = 20;
  private final IActivityService activityService;
  private final IDocumentService documentService;
  private final OutlookUtilsService outlookUtilsService;
  private final IActivityParameterService activityParameterService;

  @Override
  @Transactional
  public OutlookActivityParametersDto getActivityParameters() {
    ActivityParametersDto activityParameters = activityParameterService.getActivityParameters();
    OutlookActivityParametersDto outlookActivityParameters = new OutlookActivityParametersDto();
    outlookActivityParameters.setActivityTypes(activityParameters.getActivityTypes());
    outlookActivityParameters.setExternalParticipantsList(
        activityParameters.getExternalParticipantsList());
    outlookActivityParameters.setInternalParticipantsList(
        activityParameters.getInternalParticipantsList());
    outlookActivityParameters.setActivityOwnersList(activityParameters.getActivityOwnersList());
    outlookActivityParameters.setRelatedToList(outlookUtilsService.getRelatedToList());
    return outlookActivityParameters;
  }

  @Override
  @Transactional
  public ActivityDto saveActivity(ActivityDto activity) {
    return activityService.saveActivity(activity);
  }


  @Override
  @Transactional
  public DocumentDto uploadDocument(MultipartHttpServletRequest request,
      HttpServletResponse response) throws IOException, NotAllowedFileContentType, ExcessFileSize {
    return documentService.uploadDocument(request, response, null);
  }

  @Override
  @Transactional
  public List<DocumentDto> uploadMultipleDocument(MultipartHttpServletRequest request,
      HttpServletResponse response) throws IOException, NotAllowedFileContentType {
    return documentService.uploadMultipleDocuments(request, response, null);
  }


  @Override
  public ResultListWrapper<ActivityDto> getActivitiesByPage(int pageNumber, String username,
      ActivityFilterDto filter) {
    SpecificationConfig specificationConfig = new SpecificationConfig("creationDate", "DESC", "",
        "");
    return activityService.getActivityPage(filter, PageRequest.of(pageNumber - 1, PAGE_SIZE),
        specificationConfig, "", null, null, -1L, true);

  }
}
