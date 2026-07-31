package com.africinvest.erp.dto.chat;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.FileTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageDocumentDto {

  private DocumentDto document;

  private FileTypeEnum fileType;
}
