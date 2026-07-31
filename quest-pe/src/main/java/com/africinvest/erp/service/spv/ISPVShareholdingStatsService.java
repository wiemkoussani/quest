package com.africinvest.erp.service.spv;

import com.africinvest.erp.dto.spv.ShareholdingSPVStatsDto;

public interface ISPVShareholdingStatsService {

  public ShareholdingSPVStatsDto saveSpvShareholdingStats(Long spvId,
                                                          ShareholdingSPVStatsDto shareholdingStatsDto);

  public ShareholdingSPVStatsDto getSpvShareholdingStats(Long id);
}
