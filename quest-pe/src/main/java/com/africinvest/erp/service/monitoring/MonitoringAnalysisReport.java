package com.africinvest.erp.service.monitoring;

import com.africinvest.erp.dto.monitoring.ArticleSignalDTO;
import com.africinvest.erp.dto.monitoring.MonitoringAnalysisDTO;

import java.util.List;

public record MonitoringAnalysisReport(
        MonitoringAnalysisDTO analysis,
        int signalCount,
        int stressSignalCount,
        List<ArticleSignalDTO> articleSignals,
        List<Alert> alerts,
        boolean isPartial,
        List<String> warnings
) {}