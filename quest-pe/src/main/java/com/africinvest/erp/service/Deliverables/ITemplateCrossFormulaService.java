package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.deliverables.CrossFormulaDto;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueDto;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueReqDto;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ITemplateCrossFormulaService {
  CrossFormulaDto saveCrossFormula(CrossFormulaDto crossFormulaReq);

  CrossFormulaDto getCrossFormulaById(Long id);

  @Transactional
  boolean deleteCrossFormulaById(Long id);


  ResultListWrapper<CrossFormulaDto> getCrossFormulaPage(PageRequest pageRequest,
                                                         SpecificationConfig specificationConfig);

  List<CrossFormulaDto> getCrossFormulaList();


  CrossFormulaDto getCrossFormulaByIdentifier(String identifier);

  CrossFormulaValueDto getCrossFormulaValueByIdentifier(CrossFormulaValueReqDto identifier);

}
