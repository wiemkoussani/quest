package com.africinvest.erp.agentic.tool.commun;

import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.dto.parameter.CountryDto;
import com.africinvest.erp.dto.parameter.RegionDto;
import com.africinvest.erp.dto.parameter.RegionModelDTO;
import com.africinvest.erp.dto.parameter.SubRegionModelDTO;
import com.africinvest.erp.service.Crm.IContactParameterService;
import com.africinvest.erp.service.Parameter.IRegionService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class CommonServiceImpl implements ICommonService {
    private final IRegionService regionService;
    private final IContactParameterService iContactParameterService;

    public CommonServiceImpl(IRegionService regionService, IContactParameterService iContactParameterService) {
        this.regionService = regionService;
        this.iContactParameterService = iContactParameterService;
    }

    /**
     * Retrieves all regions and their associated countries for model consumption.
     *
     * @return list of regions with nested subregions and countries
     */
    @Override
    public List<RegionModelDTO> getAllCountries(){
        log.info("[MODEL TOOL] Model called getContactRegionsAndCountries");
        List<RegionModelDTO> regions = regionService.getRegionsForModel();
        log.debug("[MODEL TOOL] Countries fetched: {}", regions.size());
        return regions;
    }


    /**
     * Resolves countries using fuzzy matching.
     *
     * @param countries user input countries
     * @return matched valid countries
     */
    @Override
    public List<String> resolveCountries(ExplainableModelResponse<?> response, List<String> countries){
        if (isNullOrEmpty(countries)) return List.of();

        List<RegionModelDTO> allRegions = getAllCountries();
        List<String> allCountries= new ArrayList<>();
        for (RegionModelDTO region : allRegions) {

            if (region == null) continue;

            // REGION → countries

            allCountries.addAll(region.getSubRegions().stream()
                    .filter(Objects::nonNull)
                    .flatMap(sr -> sr.getCountries().stream())
                    .filter(Objects::nonNull).toList());

        }

        List<String> matchedCountries = AgenticUtils.resolveMatchesWithSimilaritySearch(countries, allCountries, 0.93);
        if (matchedCountries.isEmpty()){
            response.error("No matching countries in the system for :" + countries,"Existing countries are : " +  matchedCountries);
            return null;
        }
        response.appendExplanation(" Matched countries " + matchedCountries +
                " based on input " + countries+".");
        return matchedCountries;
    }

    /**
     * Resolves countries using fuzzy matching.
     *
     * @param countries user input countries
     * @return matched valid countries
     */
    @Override
    public @Nullable List<Long> resolveCountryIds(ExplainableModelResponse<?> response, List<String> countries) {
        if (isNullOrEmpty(countries)) return List.of();

        List<RegionDto> allRegions = regionService.getAllRegions();


        Map<String, Long> countryToId = allRegions.stream()
                .filter(Objects::nonNull)
                .flatMap(region -> region.getSubRegions().stream())
                .filter(Objects::nonNull)
                .flatMap(subRegion -> subRegion.getCountries().stream())
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(
                        CountryDto::getName,
                        CountryDto::getId,
                        (existing, duplicate) -> existing
                ));


        List<String> matchedCountries = AgenticUtils.resolveMatchesWithSimilaritySearch(
                countries, new ArrayList<>(countryToId.keySet()), null);

        List<Long> matchedCountryIds = matchedCountries.stream()
                .map(countryToId::get)
                .filter(Objects::nonNull)
                .toList();

        // if user requested countries but none matched → return null
        if (matchedCountryIds.isEmpty()) {
            log.warn("[MODEL TOOL] No matching countries found for input: {}", countries);
            response.error("No matching countries in the system for :" + countries, "Existing funds are : " + countryToId.keySet());
            return null;
        } else {
            response.appendExplanation(" Matched countries " + matchedCountries +
                    " based on input " + countries);

        }

        return matchedCountryIds;
    }

    /**
     * Checks if a list contains usable values.
     *
     * @param list input list
     * @return true if not null and not empty
     */
    @Override
    public boolean isNullOrEmpty(List<String> list) {
        return list == null || list.isEmpty();
    }

    @Override
    public List<String> resolveAll(List<String> inputs) {
        if (inputs == null) return List.of();

        List<RegionModelDTO> regions = regionService.getRegionsForModel();
        Map<String, List<String>> regionMap = buildRegionMap(regions);
        Map<String, List<String>> subregionMap = buildSubregionMap(regions);

        Set<String> allKeys = new HashSet<>();
        allKeys.addAll(regionMap.keySet());
        allKeys.addAll(subregionMap.keySet());

        return inputs.stream()
                .flatMap(input -> resolve(input, regionMap, subregionMap, allKeys).stream())
                .distinct()
                .toList();
    }

    private List<String> resolve(String input,
                                 Map<String, List<String>> regionMap,
                                 Map<String, List<String>> subregionMap,
                                 Set<String> allKeys) {
        if (input == null || input.isBlank()) return List.of();

        String normalized = input.toLowerCase().trim();

        if (subregionMap.containsKey(normalized))
            return subregionMap.get(normalized);

        if (regionMap.containsKey(normalized))
            return regionMap.get(normalized);

        String bestKey = findClosestKey(normalized, allKeys);
        if (bestKey != null)
            return subregionMap.containsKey(bestKey)
                    ? subregionMap.get(bestKey)
                    : regionMap.get(bestKey);

        return List.of(input);
    }

    private Map<String, List<String>> buildRegionMap(List<RegionModelDTO> regions) {
        Map<String, List<String>> map = new HashMap<>();
        for (RegionModelDTO region : regions) {
            List<String> allCountries = region.getSubRegions().stream()
                    .flatMap(sub -> sub.getCountries().stream())
                    .distinct()
                    .toList();
            map.put(region.getName().toLowerCase().trim(), allCountries);
        }
        return map;
    }

    private Map<String, List<String>> buildSubregionMap(List<RegionModelDTO> regions) {
        Map<String, List<String>> map = new HashMap<>();
        for (RegionModelDTO region : regions) {
            for (SubRegionModelDTO sub : region.getSubRegions()) {
                map.put(sub.getName().toLowerCase().trim(), sub.getCountries());
            }
        }
        return map;
    }

    private String findClosestKey(String input, Set<String> keys) {
        String best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (String key : keys) {
            int dist = levenshtein(input, key);
            int threshold = Math.max(2, key.length() / 3);
            if (dist < bestDistance && dist <= threshold) {
                bestDistance = dist;
                best = key;
            }
        }
        return best;
    }

    private int levenshtein(String a, String b) {
        int[] dp = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++) dp[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int prev = dp[0];
            dp[0] = i;
            for (int j = 1; j <= b.length(); j++) {
                int temp = dp[j];
                dp[j] = a.charAt(i - 1) == b.charAt(j - 1)
                        ? prev
                        : 1 + Math.min(prev, Math.min(dp[j], dp[j - 1]));
                prev = temp;
            }
        }
        return dp[b.length()];
    }
}
