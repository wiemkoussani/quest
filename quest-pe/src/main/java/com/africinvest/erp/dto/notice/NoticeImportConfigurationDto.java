package com.africinvest.erp.dto.notice;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeImportConfigurationDto {

  private String name;

  private List<NoticeImportBlocDto> blocs;

  public NoticeImportConfigurationDto() {
    this.blocs = new ArrayList<>();
  }
}
