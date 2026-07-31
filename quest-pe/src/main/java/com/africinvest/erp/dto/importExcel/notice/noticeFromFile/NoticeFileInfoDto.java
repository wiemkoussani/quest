package com.africinvest.erp.dto.importExcel.notice.noticeFromFile;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NoticeFileInfoDto {

  private NoticeMainInfoDto mainInfo;

  private DrawDistDto drawdown;

  private DrawDistDto distribution;

}
