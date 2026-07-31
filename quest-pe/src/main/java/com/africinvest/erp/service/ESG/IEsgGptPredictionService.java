package com.africinvest.erp.service.ESG;

import com.africinvest.erp.dto.esg.APSValuationDto;

import java.security.Principal;

/**
 * Performs an ESG (Environmental, Social, Governance) analysis using an AI provider.
 *
 * <p>This method aggregates all required ESG data (impact data, company information,
 * applicable SDGs, performance standards, enhancements, and certifications) into a
 * unified structure. It then sends the compiled information to the selected AI provider
 * (OpenAI, Gemini, or QuestAI) to generate ESG-related APS risks and opportunities.
 *
 * @param dealId        the ID of the deal whose ESG profile is being analyzed
 * @param apsValuation  the APS valuation object containing selected APS indicators
 * @param principal     the authenticated user performing the analysis
 * @param aiProvider    the AI provider to use for generating predictions
 *
 * @return the APS valuation enriched with AI-driven predictions
 */
public interface IEsgGptPredictionService {

  APSValuationDto analyseEsgUsingAi(Long dealId, APSValuationDto apsValuation, Principal principal);
}
