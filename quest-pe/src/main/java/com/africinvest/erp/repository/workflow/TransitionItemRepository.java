package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.domain.workflow.TransitionSnapshot;
import com.africinvest.erp.enumerations.MandatoryFieldsEnum;
import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface TransitionItemRepository extends CrudRepository<TransitionItem, Long>,
    RevisionRepository<TransitionItem, Long, Integer> {

  List<TransitionItem> findByChecklistInstanceNotNull();

  TransitionItem findByTransitionSnapshotAndSourceIdAndDestinationId(
      TransitionSnapshot transitionSnapshot,
      Long sourceStatusId, Long destinationStatusId);

  List<TransitionItem> findBySourceAndTransitionSnapshot(Status source,
      TransitionSnapshot transitionSnapshot);

  List<TransitionItem> findAllByProcessDefinition_Id(Long oldProcessId);

  List<TransitionItem> findTransitionItemByMandatoryFieldsContaining(
      MandatoryFieldsEnum mandatoryFieldsEnum);

  List<TransitionItem> findBySource_IdOrDestination_Id(Long id, Long id1);
}
