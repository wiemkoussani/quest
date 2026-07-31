package com.africinvest.erp.agentic.rag;

import com.africinvest.erp.agentic.rag.model.RagAnswerDTO;
import java.util.List;

public interface IRagQueryService {

    RagAnswerDTO answerQuestion(String question, List<Long> documentIds);

    RagAnswerDTO answerQuestion(String question, List<Long> documentIds, List<String> documentNames);
}
