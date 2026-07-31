package com.africinvest.erp.service.impl.process;

import com.africinvest.erp.agentic.model.deal.ProcessInstanceSummaryModelDTO;
import com.africinvest.erp.converters.mappers.ProcessMapper;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.dto.workflow.ProcessInstanceSummaryDto;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.document.DocumentRepository;
import com.africinvest.erp.repository.task.ChecklistTaskRepository;
import com.africinvest.erp.repository.task.FillFieldsFormTaskRepository;
import com.africinvest.erp.repository.task.ValidationChecklistTaskRepository;
import com.africinvest.erp.repository.task.ValidationStepTaskRepository;
import com.africinvest.erp.repository.workflow.ProcessInstanceRepository;
import com.africinvest.erp.repository.workflow.UploadArtifactTaskRepository;
import com.africinvest.erp.repository.workflow.ValidationArtifactTaskRepository;
import com.africinvest.erp.repository.workflow.ValidationFieldsFormTaskRepository;
import com.africinvest.erp.service.process.IDealProcessInstanceService;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DealProcessInstanceServiceImpl implements IDealProcessInstanceService {

    private final ProcessInstanceRepository processInstanceRepository;
    private final DealRepository dealRepository;
    private final ProcessMapper processMapper;
    private final ValidationStepTaskRepository validationStepTaskRepository;
    private final UploadArtifactTaskRepository uploadArtifactTaskRepository;
    private final ValidationArtifactTaskRepository validationArtifactTaskRepository;
    private final FillFieldsFormTaskRepository fillFieldsFormTaskRepository;
    private final ValidationFieldsFormTaskRepository validationFieldsFormTaskRepository;
    private final ChecklistTaskRepository checklistTaskRepository;
    private final ValidationChecklistTaskRepository validationChecklistTaskRepository;
    private final DocumentRepository documentRepository;


    @Override
    public List<ProcessInstanceSummaryDto> getProcessInstanceListByDealId(Long dealId,
                                                                          Integer revisionId) {
        List<ProcessInstance> retrievedProcessInstanceList = findRetrievedProcessInstanceListFromRepository(
                dealId, revisionId);
        return processMapper.retrievedProcessInstanceListToProcessInstanceSummaryDtoList(
                retrievedProcessInstanceList);
    }

    private List<ProcessInstance> getProcessInstanceListByDealId(@NotNull Long dealId, @Nullable Integer revisionId, Boolean isStandard) {
        if (!isStandard) {
            return findRetrievedProcessInstanceListFromRepository(
                    dealId, revisionId);
        }
        if (isStandard) {
            return processInstanceRepository.findAllPlannedByDealId(
                    dealId);
        } else {
            return processInstanceRepository.findProcessInstancesByDealIdOrCoInvDealsId(dealId);
        }

    }


    @Override
    public List<ProcessInstanceSummaryModelDTO> getProcessInstanceListModelByDealId(Long dealId, Integer revisionId, Boolean isStandard) {
        List<ProcessInstance> retrievedProcessInstanceList = getProcessInstanceListByDealId(dealId, revisionId, isStandard);
        return processMapper.processInstanceListToProcessInstanceSummaryModelDtoList(retrievedProcessInstanceList);
    }


    @Override
    public List<ProcessInstanceSummaryDto> getPlannedProcessInstanceListByDealId(Long dealId) {
        List<ProcessInstance> retrievedProcessInstanceList = processInstanceRepository.findAllPlannedByDealId(
                dealId);
        return processMapper.retrievedProcessInstanceListToProcessInstanceSummaryDtoList(
                retrievedProcessInstanceList);
    }

    @Override
    public void deleteProcessInstancesByDealId(Long id) {
        List<ProcessInstance> filteredProcessInstanceList = new ArrayList<>();
        List<ProcessInstance> tobeSavedProcessInstanceList = new ArrayList<>();

        List<ProcessInstance> processInstanceList =
                processInstanceRepository.findProcessInstancesByDealIdOrCoInvDealsId(id);

        if (processInstanceList.isEmpty()) {
            return;
        }

        processInstanceList.forEach(processInstance -> {
            if (!processInstance.getCoInvDeals().isEmpty()) {
                if (processInstance.getDeal() != null && processInstance.getDeal().getId().equals(id)) {
                    processInstance.setDeal(processInstance.getCoInvDeals().remove(0));
                } else {
                    processInstance.getCoInvDeals().removeIf(deal -> deal.getId().equals(id));
                }
                tobeSavedProcessInstanceList.add(processInstance);
            } else {
                filteredProcessInstanceList.add(processInstance);
            }
        });

        if (!tobeSavedProcessInstanceList.isEmpty()) {
            processInstanceRepository.saveAll(tobeSavedProcessInstanceList);
        }

        processInstanceList = filteredProcessInstanceList;

        if (processInstanceList.isEmpty()) {
            return;
        }
        List<Long> l1 = validationStepTaskRepository.getValidationStepTaskByProcessInstance(processInstanceList);
        List<Long> l2 = uploadArtifactTaskRepository.getUploadArtifactTaskByProcessInstance(processInstanceList);
        List<Long> l3 = validationArtifactTaskRepository.getValidationArtifactTaskByDeal(processInstanceList);
        List<Long> l4 = fillFieldsFormTaskRepository.getFillFieldsFormTaskByProcessInstance(processInstanceList);
        List<Long> l5 = validationFieldsFormTaskRepository.getValidationFieldsFormTaskByDeal(processInstanceList);
        List<Long> l6 = checklistTaskRepository.getChecklistTaskByProcessInstance(processInstanceList);
        List<Long> l7 = validationChecklistTaskRepository.getValidationChecklistTaskByDeal(processInstanceList);

        Set<Long> ids = processInstanceList.stream()
                .map(ProcessInstance::getId)
                .collect(Collectors.toSet());

        if (!l2.isEmpty()) {
            deleteDocumentsRelatedToProcessArtifactInstanceVersionByUploadArtifactIds(l2);
        }

        if (!ids.isEmpty()) {
            processInstanceRepository.updateDynamicStatusModificationRequestById(ids);
        }

        if (!l1.isEmpty()) {
            validationStepTaskRepository.detachFromDeal(l1);
        }

        if (!l2.isEmpty()) {
            uploadArtifactTaskRepository.detachFromDeal(l2);
        }

        if (!l3.isEmpty()) {
            validationArtifactTaskRepository.detachFromDeal(l3);
        }
        if (!l5.isEmpty()) {
            validationFieldsFormTaskRepository.deleteAllByIds(l5);
        }
        if (!l4.isEmpty()) {
            fillFieldsFormTaskRepository.deleteAllByIds(l4);
        }
        if (!l6.isEmpty()) {
            checklistTaskRepository.deleteAllByIds(l6);
        }

        if (!l7.isEmpty()) {
            validationChecklistTaskRepository.deleteAllByIds(l7);
        }
    }

    private List<ProcessInstance> findRetrievedProcessInstanceListFromRepository(Long dealId,
                                                                                 Integer revisionId) {
        if (revisionId == null) {
            return processInstanceRepository.findAllExtraByDealId(
                    dealId);
        } else {
            List<Long> ids = processInstanceRepository.findExtraIdByDealId(dealId);
            return dealRepository.findDealProcessInstancesAtSpecificRevision(ids, revisionId);
        }
    }

    public void deleteDocumentsRelatedToProcessArtifactInstanceVersionByUploadArtifactIds(
            List<Long> uploadArtifactIds
    ) {
        if (uploadArtifactIds == null || uploadArtifactIds.isEmpty()) {
            return;
        }

        List<Long> documentIds =
                documentRepository.findDocumentIdsByUploadArtifactIds(uploadArtifactIds);

        if (documentIds.isEmpty()) {
            return;
        }

        documentRepository.dissociateDocumentProcessInstanceVersionByDocuments(documentIds);
        documentRepository.dissociateDocumentUsersByDocuments(documentIds);
        documentRepository.deleteWhereIn("id", documentIds);
    }


}
