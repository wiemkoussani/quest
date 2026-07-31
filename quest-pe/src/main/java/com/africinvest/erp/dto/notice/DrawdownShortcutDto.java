package com.africinvest.erp.dto.notice;

import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DrawdownShortcutDto {

  private Long id;

  private String label;

  private int orderInNotice;

  private Date date;

  private NoticeShortcutDto notice;

  private List<DrawdownSubTypeDto> drawdownSubTypeList = new ArrayList<DrawdownSubTypeDto>();

  private Map<String, DrawdownDistributionStatsDto> statsByInvestor = new HashMap<String, DrawdownDistributionStatsDto>();

  private List<DrawdownDistributionStatsDto> stats = new ArrayList<DrawdownDistributionStatsDto>();

  private NoticeSubTypeEnum type;

  public DrawdownShortcutDto() {

  }
}
