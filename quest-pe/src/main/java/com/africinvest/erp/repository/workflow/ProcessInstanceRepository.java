package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.enumerations.ProcessInstanceStateEnum;
import java.util.List;
import java.util.Set;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface ProcessInstanceRepository extends CrudRepository<ProcessInstance, Long>,
    RevisionRepository<ProcessInstance, Long, Integer> {

  @Query("select processInstance from ProcessInstance as processInstance left join  processInstance.coInvDeals as coInvDeals where processInstance.dynamicStatusModificationRequest is null and (processInstance.deal.id = ?1 or coInvDeals.id = ?1)")
  public List<ProcessInstance> findAllExtraByDealId(Long dealId);

  @Query("select processInstance.id from ProcessInstance as processInstance left join  processInstance.coInvDeals as coInvDeals where processInstance.dynamicStatusModificationRequest is null and (processInstance.deal.id = ?1 or coInvDeals.id = ?1)")
  public List<Long> findExtraIdByDealId(Long dealId);


  @Query("select processInstance from ProcessInstance as processInstance left join  processInstance.coInvDeals as coInvDeals where processInstance.dynamicStatusModificationRequest is not null and (processInstance.deal.id = ?1 or coInvDeals.id = ?1)")
  public List<ProcessInstance> findAllPlannedByDealId(Long dealId);

  @Query("select processInstance from ProcessInstance as processInstance where processInstance.processDefinition.id = ?1 ")
  public List<ProcessInstance> findByProcessDefinition(Long id);

  @Modifying
  @Query(value = "update ProcessInstance as processInstance set processInstance.dynamicStatusModificationRequest = null,processInstance.deal = null  where processInstance.id in ?1")
  void updateDynamicStatusModificationRequestById(Set<Long> ids);

  @Query("select p from ProcessInstance p left join p.coInvDeals coInvDeals where p.deal.id = ?1 or coInvDeals.id = ?1")
  List<ProcessInstance> findProcessInstancesByDealIdOrCoInvDealsId(Long id);

  List<ProcessInstance> findProcessInstancesByDealId(Long id);


  Boolean existsProcessInstancesByDealIdAndStateIn(Long dealId, List<ProcessInstanceStateEnum> ongoingProcess);

}
