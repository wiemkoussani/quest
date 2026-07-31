package com.africinvest.erp.service.impl.grantmanagement;

import com.africinvest.erp.converters.mappers.grantmanagement.EconomicSectorsMapper;
import com.africinvest.erp.domain.grantManagement.EconomicSectors;
import com.africinvest.erp.dto.grantmanagement.EconomicSectorsDto;
import com.africinvest.erp.repository.grantmanagement.EconomicSectorsRepository;
import com.africinvest.erp.service.grantmanagement.IEconomicSectorsService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class EconomicSectorsServiceImpl implements IEconomicSectorsService {

  private final EconomicSectorsRepository economicSectorRepository;
  private final EconomicSectorsMapper economicSectorMapper;

  @Override
  public EconomicSectorsDto getEconomicSectors(Long id) {
    EconomicSectors economicSector = findById(id);
    return economicSectorMapper.economicSectorstoEconomicSectorsDto(economicSector);
  }

  public EconomicSectors findById(Long id) {
    return economicSectorRepository.findById(id).orElse(null);
  }
}
