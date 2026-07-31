package com.africinvest.erp.service.impl.spv;

import com.africinvest.erp.converters.mappers.SPVMapper;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.shareholding.ShareholdingSPVStats;
import com.africinvest.erp.dto.spv.ShareholdingSPVStatsDto;
import com.africinvest.erp.repository.deal.SPVRepository;
import com.africinvest.erp.repository.shareholding.ShareholdingSPVStatsRepository;
import com.africinvest.erp.service.spv.ISPVShareholdingStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SPVShareholdingStatsServiceImpl implements ISPVShareholdingStatsService {
  private final SPVMapper spvMapper;

  private final SPVRepository spvRepository;

  private final ShareholdingSPVStatsRepository shareholdingSpvStatsRepository;

  @Override
  public ShareholdingSPVStatsDto saveSpvShareholdingStats(Long spvId,
                                                          ShareholdingSPVStatsDto shareholdingStatsDto) {
    SPV spv = spvRepository.findById(spvId).orElse(null);
    ShareholdingSPVStatsDto dto;
    ShareholdingSPVStats savedshareholdingStats = new ShareholdingSPVStats();
    ShareholdingSPVStats shareholdingStatsDom = spvMapper.shareholdingSPVStatsDtoToShareholdingSPVStats(
        shareholdingStatsDto);
    savedshareholdingStats.setSpv(spv);
    savedshareholdingStats = shareholdingSpvStatsRepository.save(shareholdingStatsDom);
    spv.setShareholdingSpvStats(savedshareholdingStats);
    spvRepository.save(spv);
    dto = spvMapper.shareholdingSPVStatsToShareholdingSpvStatsDto(savedshareholdingStats);

    return dto;
  }

  @Override
  public ShareholdingSPVStatsDto getSpvShareholdingStats(Long id) {
    SPV spv = spvRepository.findById(id).orElse(null);
    ShareholdingSPVStatsDto shareholdingStatsDto = new ShareholdingSPVStatsDto();
    ShareholdingSPVStats shareholdingStats = spv.getShareholdingSpvStats();
    if (shareholdingStats != null) {
      shareholdingStatsDto = spvMapper.shareholdingSPVStatsToShareholdingSpvStatsDto(
          shareholdingStats);
    }
    return shareholdingStatsDto;
  }
}
