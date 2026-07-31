package com.africinvest.erp.converters.mappers.grantmanagement;

import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.converters.mappers.ParameterMapper;
import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.grantManagement.EconomicSectors;
import com.africinvest.erp.dto.grantmanagement.EconomicSectorsDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GlobalMapperConfig.class, uses = {CommonMapperService.class, DocumentMapper.class, ParameterMapper.class, PromoterMapper.class, ProjectMapper.class, InvestmentPlanMapper.class, FinancialPlanMapper.class, UnlockRequestHistoryMapper.class})
public interface EconomicSectorsMapper {

  public EconomicSectors economicSectorsDtotoEconomicSectors(EconomicSectorsDto economicSectorsDto);

  public EconomicSectorsDto economicSectorstoEconomicSectorsDto(EconomicSectors economicSectors);

  public List<EconomicSectorsDto> economicSectorsListtoEconomicSectorsDtoList(List<EconomicSectors> economicSectorss);
}
