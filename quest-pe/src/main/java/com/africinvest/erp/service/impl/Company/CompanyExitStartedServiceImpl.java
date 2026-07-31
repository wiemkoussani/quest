package com.africinvest.erp.service.impl.Company;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.CompanyMapper;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.company.ExitOutlook;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.company.CompanyExitStarted;
import com.africinvest.erp.repository.company.ExitOutlookRepository;
import com.africinvest.erp.repository.specification.ExitStartedSpecification;
import com.africinvest.erp.service.Company.ICompanyExitStartedService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanyExitStartedServiceImpl implements ICompanyExitStartedService {

  private final ExitOutlookRepository exitRepository;

  private final CompanyMapper companyMapper;

  @Override
  @Transactional
  public ResultListWrapper<CompanyExitStarted> getExitStartedPage(PageRequest pageRequest,
                                                                  SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("deal.company.name", "dateStartProcess", "potential",
            "expectedExitQuarter"));
    Specification<ExitOutlook> specification = Specification
        .where(new EntitySpecification<ExitOutlook>(getExitStartedSpecification(),
            specificationConfig));

    List<ExitOutlook> exits = exitRepository.findAll(specification, pageRequest).getContent();
    List<CompanyExitStarted> exitsDto = new ArrayList<>();
    for (ExitOutlook exit : exits) {

      exitsDto.add(companyMapper.exitOutlookToCompanyExitStarted(exit));
    }
    Long count = exitRepository.count(specification);
    return new ResultListWrapper<>(count, exitsDto);
  }

  private ExitStartedSpecification getExitStartedSpecification() {
    return new ExitStartedSpecification();
  }
}
