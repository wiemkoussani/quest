package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.GroupIndustryMapper;
import com.africinvest.erp.converters.mappers.IndustryMapper;
import com.africinvest.erp.converters.mappers.SectorMapper;
import com.africinvest.erp.converters.mappers.SubIndustryMapper;
import com.africinvest.erp.domain.parameter.GroupIndustry;
import com.africinvest.erp.domain.parameter.Industry;
import com.africinvest.erp.domain.parameter.Sector;
import com.africinvest.erp.domain.parameter.SubIndustry;
import com.africinvest.erp.dto.parameter.GroupIndustryDto;
import com.africinvest.erp.dto.parameter.IndustryDto;
import com.africinvest.erp.dto.parameter.SectorDto;
import com.africinvest.erp.dto.parameter.SubIndustryDto;
import com.africinvest.erp.repository.parameter.GroupIndustryRepository;
import com.africinvest.erp.repository.parameter.IndustryRepository;
import com.africinvest.erp.repository.parameter.SectorRepository;
import com.africinvest.erp.repository.parameter.SubIndustryRepository;
import com.africinvest.erp.service.Parameter.ISectorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


@Service
@RequiredArgsConstructor
public class SectorServiceImpl implements ISectorService {

  final SectorRepository sectorRepo;

  final GroupIndustryRepository groupIndustryRepo;

  final IndustryRepository industryRepo;

  final SubIndustryRepository subIndustryRepo;
  private final SubIndustryMapper subIndustryMapper;
  private final IndustryMapper industryMapper;
  private final GroupIndustryMapper groupIndustryMapper;
  private final SectorMapper sectorMapper;


  @Override
  public List<SectorDto> getAllSectors() {
    List<SectorDto> sectors = new ArrayList<>();
    for (Sector element : sectorRepo.findByActiveTrueOrderBySortRankAsc()) {
      sectors.add(sectorMapper.sectorToSectorDto(element));
    }
    return sectors;
  }


  @Override
  @Transactional
  public SectorDto saveSector(SectorDto sector) {
    Sector sectorDom = sectorMapper.sectorDtoToSector(sector);
    sectorDom = sectorRepo.save(sectorDom);
    Iterator<GroupIndustryDto> iteratorGroupIndustry = sector.getGroupIdustries().iterator();
    GroupIndustry currentgroup;
    while (iteratorGroupIndustry.hasNext()) {
      GroupIndustryDto groupDto = iteratorGroupIndustry.next();
      currentgroup = groupIndustryMapper.groupIndustryDtoToGroupIndustry(groupDto);
      currentgroup.setSector(sectorDom);
      currentgroup = groupIndustryRepo.save(currentgroup);
      Industry currentindustry;
      Iterator<IndustryDto> iteratorIndustry = groupDto.getIndustries().iterator();
      while (iteratorIndustry.hasNext()) {
        IndustryDto industryDto = iteratorIndustry.next();
        currentindustry = industryMapper.industryDtoToIndustry(industryDto);
        currentindustry.setGroupIndustry(currentgroup);
        currentindustry = industryRepo.save(currentindustry);
        Iterator<SubIndustryDto> iteratorSubIndustry = industryDto.getSubIdustries().iterator();
        SubIndustry currentSub;
        while (iteratorSubIndustry.hasNext()) {
          currentSub = subIndustryMapper.subIndustryDtoToSubIndustry(iteratorSubIndustry.next());
          currentSub.setIndustry(currentindustry);
          currentindustry.getSubIdustries().add(currentSub);
        }
        subIndustryRepo.saveAll(
            currentindustry.getSubIdustries());
        currentgroup.getIndustries().add(currentindustry);
      }

      sectorDom.getGroupIdustries().add(currentgroup);
    }
    return sectorMapper.sectorToSectorDto(sectorDom);
  }

}
