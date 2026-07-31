package com.africinvest.erp.service.process;

import com.africinvest.erp.agentic.model.deal.ProcessInstanceSummaryModelDTO;
import com.africinvest.erp.dto.workflow.ProcessInstanceSummaryDto;
import jakarta.annotation.Nullable;

import javax.validation.constraints.NotNull;
import java.util.List;

public interface IDealProcessInstanceService {

  List<ProcessInstanceSummaryDto> getProcessInstanceListByDealId(Long dealId, Integer revisionId);

  /**
   * Retrieves a list of process instance summaries for a given deal,
   * with optional filtering by revision and process type.
   *
   * @param dealId     the ID of the deal whose process instances are to be retrieved; must not be null
   * @param revisionId the specific team revision ID to filter by for exceptional processes; if null, no revision filter is applied
   * @param isStandard whether to filter by process type:
   *                   {@code true} returns only standard processes,
   *                   {@code false} returns only exceptional processes,
   *                   {@code null} returns all processes regardless of type
   * @return a list of {@link ProcessInstanceSummaryModelDTO} representing the matching process instances;
   *         never null, but may be empty if no matches are found
   */
  List<ProcessInstanceSummaryModelDTO> getProcessInstanceListModelByDealId(
          @NotNull Long dealId,
          @Nullable Integer revisionId,
          @Nullable Boolean isStandard
  );

  List<ProcessInstanceSummaryDto> getPlannedProcessInstanceListByDealId(Long dealId);

  void deleteProcessInstancesByDealId(Long id);
}
