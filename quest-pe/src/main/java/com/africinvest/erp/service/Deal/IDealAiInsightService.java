package com.africinvest.erp.service.Deal;

import com.africinvest.erp.dto.ai.AiInsightDTO;

import java.security.Principal;
/**
 * Interface for a service that provides AI-driven insights and analysis
 * for a specific business deal.
 * * Implementations of this service are responsible for taking a deal ID
 * and user context to generate analytical output (e.g., a summary,
 * risk assessment, or forecast).
 */
public interface IDealAiInsightService {

  /**
   * Performs a comprehensive AI analysis on the specified deal.
   *
   * @param dealId The unique identifier of the deal to analyze.
   * @param principal The security principal representing the user requesting
   * the analysis; used for access control and context.
   * @return A string containing the AI-generated analysis or insight report.
   */
  AiInsightDTO analyseDeal(Long dealId, Principal principal);
}