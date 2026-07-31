package com.africinvest.erp.dto.notice;

import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticeImportBlocDto {

  private NoticeSubTypeEnum type;

  private Integer nbOfSubTypes;

  public NoticeImportBlocDto() {

  }
}
