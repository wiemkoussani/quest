package com.africinvest.erp.dto.thirdParty;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CommonFileDto {

  private String id;
  private String name;
  private String mimeType;
  private String thumbnailLink;

}
