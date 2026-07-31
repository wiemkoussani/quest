package com.africinvest.erp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResultMessageDto {

  private String message;
  private Object data;

  public ResultMessageDto() {
  }

  public ResultMessageDto(String message) {
    this.message = message;
  }

  public ResultMessageDto(String message, Object data) {
    this.message = message;
    this.data = data;
  }
}
