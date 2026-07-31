package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.DynamicStatusModificationRequest;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.TransitionItem;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;

import java.util.Collection;
import java.util.List;

public interface DynamicStatusModificationRequestRepository
        extends GenericDeleteRepository<DynamicStatusModificationRequest, Long> {

    List<DynamicStatusModificationRequest> findByCheckListData_IdIn(Collection<Long> ids);

    DynamicStatusModificationRequest findFirstByDealIdAndValidatedIsNullOrderByDateDesc(Long dealId);

    @Modifying
    @NativeQuery("delete from dynamic_status_modification_request where deal_id = ?1")
    void deleteByDeal(Long dealId);

    List<DynamicStatusModificationRequest> findAllByDealIdAndValidatedIsNull(Long dealId);

    List<DynamicStatusModificationRequest> findByValidatedIsNullAndDeal_DynamicLifeCycle_WorkflowDefinitionAndTransitionItemIn(
            WorkflowDefinition workflowDefinition, List<TransitionItem> transitionItemList);

    List<DynamicStatusModificationRequest> findByDeal_DynamicLifeCycle_WorkflowDefinitionAndTransitionItemIn(
            WorkflowDefinition workflowDefinition, List<TransitionItem> transitionItemList);

    List<DynamicStatusModificationRequest> findByDeal_IdAndRequestedStatusAndValidatedIsNull(
            Long dealId,
            Status requestedStatus);

    List<DynamicStatusModificationRequest> findByApplicant(AIUser user);

    List<DynamicStatusModificationRequest> findAllByDealIdAndValidatedIsTrue(Long id);

    List<DynamicStatusModificationRequest> findAllByRequestedStatusId(Long id);

}
