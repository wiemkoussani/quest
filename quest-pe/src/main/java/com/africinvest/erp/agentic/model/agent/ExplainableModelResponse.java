package com.africinvest.erp.agentic.model.agent;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExplainableModelResponse<T> {
    private T content;
    private String explanation = "";
    private ResponseStatus status;
    private String suggestionForModel = "";

    public void appendExplanation(String newExplanation) {
        this.explanation = (this.explanation + " " + newExplanation).trim();
    }

    public ExplainableModelResponse<T> success(T content, String newExplanation) {
        this.content = content;
        this.explanation = (this.explanation + " " + newExplanation).trim();
        this.status = ResponseStatus.SUCCESS;
        return this;
    }

    public ExplainableModelResponse<T> error(String newExplanation, String newSuggestion) {
        this.content = null;
        this.explanation = (this.explanation + " " + newExplanation).trim();
        this.suggestionForModel = (this.suggestionForModel + " " + newSuggestion).trim();
        this.status = ResponseStatus.ERROR;
        return this;
    }

    public ExplainableModelResponse<T> noResults(String newExplanation, String newSuggestion) {
        this.content = null;
        this.explanation = (this.explanation + " " + newExplanation).trim();
        if (newSuggestion != null){
            this.suggestionForModel = (this.suggestionForModel + " " + newSuggestion).trim();
        }
        this.status = ResponseStatus.NO_RESULTS;
        return this;
    }

}
