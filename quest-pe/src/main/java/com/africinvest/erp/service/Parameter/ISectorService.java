package com.africinvest.erp.service.Parameter;

import com.africinvest.erp.dto.parameter.SectorDto;
import java.util.List;

public interface ISectorService {

  List<SectorDto> getAllSectors();

  SectorDto saveSector(SectorDto sector);

}
