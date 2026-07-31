package com.africinvest.erp.dto.chat;

import lombok.Data;

@Data
public class MessageSeenDto {
  Long memberId;
  Long dateOfSight;

  public MessageSeenDto(Long memberId, Long dateOfSight) {
    this.memberId = memberId;
    this.dateOfSight = dateOfSight;
  }
  public MessageSeenDto() {
  }
}
