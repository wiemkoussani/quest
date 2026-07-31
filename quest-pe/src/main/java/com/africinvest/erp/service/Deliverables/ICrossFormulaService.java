package com.africinvest.erp.service.Deliverables;

import com.africinvest.erp.domain.deliverable.CrossFormula;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.dto.deliverables.CrossFormulaInputsDomain;
import com.africinvest.erp.dto.deliverables.CrossFormulaValueReqDto;

import java.util.List;

public interface ICrossFormulaService {

  List<MetricTemplateInstance> findYearlyInputs(CrossFormulaValueReqDto req,
                                                CrossFormula crossFormula);

  List<MetricTemplateInstance> findInputsByPeriodValues(CrossFormulaValueReqDto req,
                                                        CrossFormula crossFormula,
                                                        CrossFormulaInputsDomain domain);

  CrossFormulaInputsDomain extractMonthlyDomain(CrossFormulaValueReqDto req,
                                                CrossFormula crossFormula);

  CrossFormulaInputsDomain extractQuarterlyDomain(CrossFormulaValueReqDto req,
                                                  CrossFormula crossFormula);

  CrossFormulaInputsDomain extractHalfYearlyDomain(CrossFormulaValueReqDto req,
                                                   CrossFormula crossFormula);
}
