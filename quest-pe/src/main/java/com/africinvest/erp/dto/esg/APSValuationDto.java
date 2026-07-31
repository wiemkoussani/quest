package com.africinvest.erp.dto.esg;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * Data Transfer Object representing the valuation of IFC Performance Standards (APS).
 *
 * <p>This object groups all APS-related items used during ESG assessment and AI-driven
 * prediction processes. Each field corresponds to a specific Performance Standard,
 * encapsulated in an {@link APSItemDto} which contains details such as whether the
 * standard is applicable, selected, or associated with identified risks and opportunities.
 *
 * <p>This DTO is typically populated before sending data to AI providers and after receiving
 * AI-generated APS predictions.
 */
@Getter
@Setter
@NoArgsConstructor
public class APSValuationDto {

  /**
   * Unique identifier of the APS valuation record.
   * <p>
   * Although annotated with JPA annotations, this DTO is not persisted directly;
   * the field is present for structural symmetry with the domain entity.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /**
   * Performance Standard 6 – Biodiversity Conservation and Sustainable
   * Management of Natural Resources.
   */
  private APSItemDto bioConvAndSustNatResMan;

  /**
   * Performance Standard 4 – Community Health, Safety, and Security.
   */
  private APSItemDto commHealthSafeSec;

  /**
   * Performance Standard 8 – Cultural Heritage.
   */
  private APSItemDto culturalHeritage;

  /**
   * Performance Standard 7 – Indigenous Peoples.
   */
  private APSItemDto indigenousPeoples;

  /**
   * Performance Standard 2 – Labor and Working Conditions.
   */
  private APSItemDto labAndworkCond;

  /**
   * Performance Standard 5 – Land Acquisition and Involuntary Resettlement.
   */
  private APSItemDto landAquiAndInvolReset;

  /**
   * Performance Standard 3 – Pollution Prevention and Resource Efficiency.
   */
  private APSItemDto pollPrevent;

  /**
   * Performance Standard 1 – Social and Environmental Assessment and Management Systems.
   */
  private APSItemDto socialAndEnvirAssess;
}
