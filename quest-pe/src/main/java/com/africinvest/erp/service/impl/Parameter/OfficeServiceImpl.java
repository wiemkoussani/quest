package com.africinvest.erp.service.impl.Parameter;

import com.africinvest.erp.converters.mappers.DealCompanyParametersMapper;
import com.africinvest.erp.domain.parameter.Office;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.repository.parameter.OfficeRepository;
import com.africinvest.erp.service.Parameter.IOfficeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OfficeServiceImpl implements IOfficeService {

  final OfficeRepository officeRepo;
  private final OfficeRepository officeRepository;
  private final DealCompanyParametersMapper dealCompanyParametersMapper;

  @Override
  public List<OfficeDto> getAllOffices() {
    List<OfficeDto> list = new ArrayList<>();
    for (Office element : officeRepo.findByActiveTrueOrderBySortRankAsc()) {
      OfficeDto elementDto = dealCompanyParametersMapper.officeToOfficeDto(element);
      list.add(elementDto);
    }
    return list;
  }

  @Override
  public OfficeDto saveOffice(OfficeDto office) {
    Office element = dealCompanyParametersMapper.officeDtoToOffice(office);
    return dealCompanyParametersMapper.officeToOfficeDto(officeRepo.save(element));
  }

  @Override
  public List<OfficeDto> getOffices() {
    List<OfficeDto> officesDto = new ArrayList<>();
    List<Office> offices = officeRepository.findByActiveTrueOrderBySortRankAsc();
    // findByActiveTrue
    Office office;
    Iterator<Office> officeIterator = offices.iterator();
    while (officeIterator.hasNext()) {
      office = officeIterator.next();
      officesDto.add(dealCompanyParametersMapper.officeToOfficeDto(office));
    }
    return officesDto;
  }

}
