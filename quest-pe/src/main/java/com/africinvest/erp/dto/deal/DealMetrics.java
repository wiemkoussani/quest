package com.africinvest.erp.dto.deal;

import com.africinvest.erp.dto.deliverables.MetricValueDto;
import com.africinvest.erp.dto.deliverables.TemplateGroupPair;
import java.util.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DealMetrics {

  private List<String> sortedIdentifiers = new ArrayList<>();
  private Map<String, Set<String>> disabledIdentifiers = new HashMap<>();
  private Map<String, List<MetricValueDto>> excelLikeData;
  private Set<Date> entree = new TreeSet<>();
  private String atEntryIdentifier;
  private String atExitIdentifier;
  private boolean hasSpecificMetrics;
  private List<TemplateGroupPair> emptyGroups = new ArrayList<>();
  private List<String> invalidForexRatePeriods = new ArrayList<>();
  private Map<String, String> identifierRateMap = new HashMap<>();
}
