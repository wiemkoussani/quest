package com.africinvest.erp.service.impl.document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDataAndMimeTypeDto {

  private byte[] data;
  private String mimeType;
}
