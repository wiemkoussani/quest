package com.africinvest.erp.agentic.tool.commun;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.parameter.RegionModelDTO;
import org.jspecify.annotations.Nullable;
import org.springframework.ai.tool.annotation.Tool;

import java.util.List;

public interface ICommonService {

    /***  countries    ***/
    @Tool(description = """
Returns all available countries grouped by region and subregion.
Call this tool ONLY when the user refers to a region, subregion, or continent
(e.g. 'Africa', 'North Africa', 'Sub-Saharan Africa', 'MENA', 'Europe').
Use Only the country names.
Do NOT call this tool if the user already specifies exact country names —
in that case, pass them directly to filter.
""")
    List<RegionModelDTO> getAllCountries();


    List<String> resolveCountries(ExplainableModelResponse<?> response, List<String> countries);

    @Nullable List<Long> resolveCountryIds(ExplainableModelResponse<?> response, List<String> countries);

    boolean isNullOrEmpty(List<String> list);

    List<String> resolveAll(List<String> inputs);

}
