package com.africinvest.erp.dto.mailing;

import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MailingMergeTagsDto {

  private Long id;

  private String tagName;

  private String tagValue;

  private String tagReplacement;

  private MailingTagsTypeEnum type;
}
