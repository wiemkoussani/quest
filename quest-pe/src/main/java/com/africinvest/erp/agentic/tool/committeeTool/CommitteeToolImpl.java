package com.africinvest.erp.agentic.tool.committeeTool;

import com.africinvest.erp.agentic.model.committee.CommitteeMeetingDetailsModelDTO;
import com.africinvest.erp.agentic.model.committee.CommitteeMeetingMiniModelDTO;
import com.africinvest.erp.agentic.model.document.DocumentModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.agent.ResponseStatus;
import com.africinvest.erp.agentic.model.signature.SignatureModelDTO;
import com.africinvest.erp.agentic.model.presenceForm.PresenceFormModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.followUp.CommitteeFollowUpModelDTO;
import com.africinvest.erp.agentic.model.user.CommitteeParticipantModelDTO;
import com.africinvest.erp.converters.mappers.CommitteeMapper;
import com.africinvest.erp.converters.mappers.DocumentMapper;
import com.africinvest.erp.domain.committee.CommitteeMeeting;
import com.africinvest.erp.dto.committee.CommitteeFilterDto;
import com.africinvest.erp.service.committee.ICommitteeFollowUpService;
import com.africinvest.erp.service.committee.ICommitteeMeetingService;
import com.africinvest.erp.service.committee.ICommitteeSignaturesService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
@Transactional(readOnly = true)
public class CommitteeToolImpl implements ICommitteeTool{
    private final ICommitteeMeetingService committeeMeetingService;
    private final CommitteeMapper committeeMapper;
    private final ICommitteeSearchTool committeeSearchTool;
    private final ICommitteeFollowUpService committeeFollowUpService;
    private final DocumentMapper documentMapper;
    private final ICommitteeSignaturesService iCommitteeSignaturesService;

    public CommitteeToolImpl(ICommitteeMeetingService committeeMeetingService, CommitteeMapper committeeMapper, ICommitteeSearchTool committeeSearchTool, ICommitteeFollowUpService committeeFollowUpService, DocumentMapper documentMapper, ICommitteeSignaturesService iCommitteeSignaturesService) {
        this.committeeMeetingService = committeeMeetingService;
        this.committeeMapper = committeeMapper;
        this.committeeSearchTool = committeeSearchTool;
        this.committeeFollowUpService = committeeFollowUpService;
        this.documentMapper = documentMapper;
        this.iCommitteeSignaturesService = iCommitteeSignaturesService;
    }

    private Date parseDate(String date) {
        if (date == null || date.isBlank()) return null;
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(date.trim());
        } catch (ParseException e) {
            log.warn("[MODEL TOOL] Could not parse date '{}', ignoring", date);
            return null;
        }
    }

    @Override
    public List<CommitteeMeetingMiniModelDTO> getAllCommitteeList(){
        log.info("[MODEL TOOL] getAllCommitteeList called");
        CommitteeFilterDto filter = new CommitteeFilterDto();
        List<CommitteeMeetingMiniModelDTO> committees = committeeMeetingService.getCommitteeForModel(filter)
                .stream()
                .map(committeeMapper::committeeMeetingToCommitteeMeetingMiniModelDTO)
                .toList();
        log.debug("[MODEL TOOL] {} Committees fetched", committees.size());
        return committees;
    }


    @Override
    public ExplainableModelResponse<List<CommitteeMeetingDetailsModelDTO>> getCommitteeDetails(List<String> types, List<String> dealNames, String date){
        log.info("[MODEL TOOL] Model called getCommitteeDetails");
        ExplainableModelResponse<List<CommitteeMeetingDetailsModelDTO>> response = new ExplainableModelResponse<>();
        CommitteeFilterDto filter = committeeSearchTool.fuzzyMatchFilter(response, types, dealNames ,null, parseDate(date), null ,null);
        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }
        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);

        if (committees.isEmpty()) {
            log.debug("[MODEL TOOL] getCommitteeDetails returns empty list");
            response.setStatus(ResponseStatus.NO_RESULTS);
            response.setExplanation("No matching committees found.");
            return response;
        }
        List<CommitteeMeetingDetailsModelDTO> results = committees.stream().map(committeeMapper::committeeMeetingToCommitteeMeetingDetailsModelDTO).toList();
        response.setContent(results);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setExplanation(" Found "+results.size() + " committee meetings in the system");
        log.debug("[MODEL TOOL] {} Committees fetched", results.size());

        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeParticipantModelDTO>>>> getCommitteeParticipants(List<String> types, List<String> dealNames, String date){
        log.info("[MODEL TOOL] Model called getCommitteeParticipants");

        ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeParticipantModelDTO>>>> response = new ExplainableModelResponse<>();
        CommitteeFilterDto filter = committeeSearchTool.fuzzyMatchFilter(response, types, dealNames ,null, parseDate(date), null ,null);

        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }

        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);

        if (committees.isEmpty()) {
            log.debug("[MODEL TOOL] getCommitteeParticipants returns empty list");
            response.setStatus(ResponseStatus.NO_RESULTS);
            response.setExplanation("No matching committees found.");
            return response;
        }

        List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeParticipantModelDTO>>> results = committees.stream()
                .map(committee -> {
                    CommitteeMeetingMiniModelDTO committeeModelDTO = committeeMapper.committeeMeetingToCommitteeMeetingMiniModelDTO(committee);
                    List<CommitteeParticipantModelDTO> participants =
                            committee.getCommitteeParticipants()
                                    .stream()
                                    .map(committeeMapper::committeeParticipantToCommitteeParticipantModelDTO)
                                    .toList();
                    return new EntityResponseModelDTO<>(committeeModelDTO, participants);
                })
                .toList();

        response.setContent(results);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setExplanation(" Found "+results.size() + " committee meetings in the system");
        log.debug("[MODEL TOOL] {} Committees fetched", results.size());
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<DocumentModelDTO>>>> getCommitteeDocuments(List<String> types, List<String> dealNames, String date){
        log.info("[MODEL TOOL] Model called getCommitteeDocuments");
        ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<DocumentModelDTO>>>> response = new ExplainableModelResponse<>();

        CommitteeFilterDto filter = committeeSearchTool.fuzzyMatchFilter(response, types, dealNames ,null, parseDate(date), null ,null);
        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }

        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);

        if (committees.isEmpty()) {
            log.debug("[MODEL TOOL] getCommitteeDocuments returns empty list");
            response.setStatus(ResponseStatus.NO_RESULTS);
            response.setExplanation("No matching committees found.");
            return response;
        }

        List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<DocumentModelDTO>>> results = committees.stream()
                .map(committee -> {
                    CommitteeMeetingMiniModelDTO committeeModelDTO = committeeMapper.committeeMeetingToCommitteeMeetingMiniModelDTO(committee);
                    List<DocumentModelDTO> documents = committee.getDocuments().stream().map(documentMapper::documentToDocumentModelDto).toList();
                    return new EntityResponseModelDTO<>(committeeModelDTO, documents);
                })
                .toList();

        response.setContent(results);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setExplanation(" Found "+results.size() + " committee meetings in the system");
        log.debug("[MODEL TOOL] {} Committees fetched", results.size());
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeFollowUpModelDTO>>>> getCommitteeFollowUps(List<String> types, List<String> dealNames, String date){
        log.info("[MODEL TOOL] Model called getCommitteeFollowUps");

        ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeFollowUpModelDTO>>>> response = new ExplainableModelResponse<>();
        CommitteeFilterDto filter = committeeSearchTool.fuzzyMatchFilter(response, types, dealNames ,null, parseDate(date), null ,null);
        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }
        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);

        if (committees.isEmpty()) {
            log.debug("[MODEL TOOL] getCommitteeFollowUps returns empty list");
            response.setStatus(ResponseStatus.NO_RESULTS);
            response.setExplanation("No matching committees found.");
            return response;
        }

        List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<CommitteeFollowUpModelDTO>>> results =  committees.stream()
                .map(committee -> {
                    CommitteeMeetingMiniModelDTO committeeModelDTO = committeeMapper.committeeMeetingToCommitteeMeetingMiniModelDTO(committee);
                    List<CommitteeFollowUpModelDTO> followUpDTO = committeeFollowUpService.getCommitteeFollowUpByCommitteeId(committee.getId()).stream().map(committeeMapper::committeeFollowUpToCommitteeFollowUpModelDTO).toList();
                    return new EntityResponseModelDTO<>(committeeModelDTO, followUpDTO);
                })
                .toList();
        response.setContent(results);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setExplanation(" Found "+results.size() + " committee meetings in the system");
        log.debug("[MODEL TOOL] {} Committees fetched", results.size());
        return response;
    }



    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<SignatureModelDTO>>>> getCommitteeSignature(List<String> types, List<String> dealNames, String date){

        log.info("[MODEL TOOL] Model called getCommitteeSignature");

        ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<SignatureModelDTO>>>> response = new ExplainableModelResponse<>();
        CommitteeFilterDto filter = committeeSearchTool.fuzzyMatchFilter(response, types, dealNames ,null, parseDate(date), null ,null);
        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }
        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);

        if (committees.isEmpty()) {
            log.debug("[MODEL TOOL] getCommitteeSignature returns empty list");
            response.setStatus(ResponseStatus.NO_RESULTS);
            response.setExplanation("No matching committees found.");
            return response;         }

        List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<SignatureModelDTO>>> results = committees.stream()
                .map(committee -> {
                    CommitteeMeetingMiniModelDTO committeeModelDTO = committeeMapper.committeeMeetingToCommitteeMeetingMiniModelDTO(committee);
                    List<SignatureModelDTO> signatureModelDTO = iCommitteeSignaturesService.getSignatures(committee);
                    return new EntityResponseModelDTO<>(committeeModelDTO, signatureModelDTO);
                })
                .toList();
        response.setContent(results);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setExplanation(" Found "+results.size() + " committee meetings in the system");
        log.debug("[MODEL TOOL] {} Committees fetched", results.size());
        return response;
    }

    @Override
    public ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<PresenceFormModelDTO>>>> getCommitteePresenceForm(List<String> types, List<String> dealNames, String date){
        log.info("[MODEL TOOL] Model called getCommitteePresenceForm");

        ExplainableModelResponse<List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<PresenceFormModelDTO>>>> response = new ExplainableModelResponse<>();
        CommitteeFilterDto filter = committeeSearchTool.fuzzyMatchFilter(response, types, dealNames ,null, parseDate(date), null ,null);
        if (filter == null) {
            log.warn("[MODEL TOOL] Filter resolution failed — no matching results");
            return response;
        }
        List<CommitteeMeeting> committees = committeeMeetingService.getCommitteeForModel(filter);

        if (committees.isEmpty()) {
            log.debug("[MODEL TOOL] getCommitteePresenceForm returns empty list");
            response.setStatus(ResponseStatus.NO_RESULTS);
            response.setExplanation("No matching committees found.");
            return response;
        }

        List<EntityResponseModelDTO<CommitteeMeetingMiniModelDTO, List<PresenceFormModelDTO>>> results = committees.stream()
                .map(committee -> {
                    CommitteeMeetingMiniModelDTO committeeModelDTO = committeeMapper.committeeMeetingToCommitteeMeetingMiniModelDTO(committee);
                    List<PresenceFormModelDTO> committeePresenceForm =committee.getPresenceForms().stream().map(committeeMapper::presenceFormToCommitteePresenceFormModelDTO).toList();                    return new EntityResponseModelDTO<>(committeeModelDTO, committeePresenceForm);
                })
                .toList();
        response.setContent(results);
        response.setStatus(ResponseStatus.SUCCESS);
        response.setExplanation(" Found "+results.size() + " committee meetings in the system");
        log.debug("[MODEL TOOL] {} Committees fetched", results.size());
        return response;
    }
}
