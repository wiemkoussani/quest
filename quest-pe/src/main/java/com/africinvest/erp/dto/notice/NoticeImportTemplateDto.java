package com.africinvest.erp.dto.notice;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeImportTemplateDto {

  private Long fundId;

  private List<NoticeImportConfigurationDto> noticeConfigurations;

  public NoticeImportTemplateDto() {
    this.noticeConfigurations = new ArrayList<NoticeImportConfigurationDto>();
  }
}
