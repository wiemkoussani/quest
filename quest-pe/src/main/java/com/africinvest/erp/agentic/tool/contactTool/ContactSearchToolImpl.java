package com.africinvest.erp.agentic.tool.contactTool;

import com.africinvest.erp.agentic.model.contact.ContactModelDTO;
import com.africinvest.erp.agentic.model.contact.ContactNameModelDTO;
import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.agentic.tool.commun.ICommonService;
import com.africinvest.erp.agentic.utils.AgenticUtils;
import com.africinvest.erp.dto.crm.ContactAgentFilterDTO;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.service.Crm.IContactParameterService;
import com.africinvest.erp.service.Crm.IContactSearchService;
import com.africinvest.erp.service.Parameter.IOfficeService;
import com.africinvest.erp.service.relations.IDynamicLinkService;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.*;


@Slf4j
@Component
public class ContactSearchToolImpl implements IContactSearchTool {
    private final IContactParameterService contactParameterService;
    private final IOfficeService officeService;
    private final IDynamicLinkService dynamicLinkService;
    private final IContactSearchService contactSearchService;
    private final ICommonService communService;



    public ContactSearchToolImpl(IContactParameterService contactParameterService, IOfficeService officeService, IDynamicLinkService dynamicLinkService, IContactSearchService contactSearchService, ICommonService commonService) {
        this.contactParameterService = contactParameterService;
        this.officeService = officeService;
        this.dynamicLinkService = dynamicLinkService;
        this.contactSearchService = contactSearchService;
        this.communService = commonService;
    }



    /**
     * Retrieves all available job titles used for semantic matching.
     *
     * @return list of job title parameters
     */
    @Override
    public List<ParameterModelDTO> getAllJobTitles(){
        log.info("[MODEL TOOL] Model called getContactJobTitles");
        List<ParameterModelDTO> jobs = contactParameterService.getContactJobTitlesForModel();
        log.debug("[MODEL TOOL] Jobs fetched: {}", jobs.size());
        return jobs;
    }

    /**
     * Retrieves all dynamic contact categories.
     *
     * @return list of categories with subcategories
     */
    @Override
    public List<DynamicCategoryDto> getAllCategories(){
        log.info("[MODEL TOOL] Model called getCategories");
        List<DynamicCategoryDto> dtos = dynamicLinkService.getAllCategories().getBody();
        log.debug("[MODEL TOOL] categories fetched: {}", dtos.size());
        return dtos;
    }

    /**
     * Retrieves all office names used for matching "office in charge".
     *
     * @return list of office names
     */
    @Override
    public List<String> getAllOfficesInCharge() {
        log.info("[MODEL TOOL] Model called getContactOffices");
        List<OfficeDto> officeDtos = officeService.getAllOffices();
        List<String> result=new ArrayList<>();
        officeDtos.forEach(officeDto -> result.add(officeDto.getOfficeName()));
        log.debug("[MODEL TOOL] offices fetched: {}", officeDtos.size());

        return result;
    }

    /**
     * Retrieves all contact types used in filtering (DEAL, INVESTOR, OTHER).
     *
     * @return list of type parameters
     */
    @Override
    public List<ParameterNameValueModelDTO> getAllTypes() {
        log.info("[MODEL TOOL] Model called getContactTypes");
        List<ParameterNameValueModelDTO> result = contactParameterService.getContactTypesForModel();
        log.debug("[MODEL TOOL] types fetched: {}", result);
        return result;
    }

    /**
     * Builds and executes a semantic contact search based on user inputs.
     *
     * <p>This method:
     * <ul>
     *     <li>Resolves fuzzy full names, job titles, and offices</li>
     *     <li>Normalizes categories and subcategories</li>
     *     <li>Builds a structured {@link ContactAgentFilterDTO}</li>
     *     <li>Delegates search execution to contactSearchService</li>
     * </ul>
     *
     * @return list of matching contacts for LLM consumption
     */
    @Override
    public ExplainableModelResponse<List<ContactModelDTO>> filterContacts(
            @ToolParam(required = false) List<String> fullNames,
            @ToolParam(required = false) String email,
            @ToolParam(required = false) String phone,
            @ToolParam(required = false) List<String> tags,
            @ToolParam(required = false) List<String> jobTitles,
            @ToolParam(required = false) List<String> officesInCharge,
            @ToolParam(required = false) List<String> countries,
            @ToolParam(required = false) List<String> employerNames,
            @ToolParam(required = false) List<String> contactOwnerNames,
            @ToolParam(required = false) List<ParameterNameValueModelDTO> types,
            @ToolParam(required = false) List<String> subCategories

    ){
        log.info("[MODEL TOOL] filterContacts called | fullNames='{}' email='{}' phone='{}' " +
                        "tags={} jobTitles={} officesInCharge={} countries={} employerNames={} " +
                        "contactOwnerNames={} types={} subCategories={}",
                fullNames, email, phone,
                tags, jobTitles, officesInCharge, countries,
                employerNames, contactOwnerNames, types, subCategories);
        ExplainableModelResponse<List<ContactModelDTO>> response = new ExplainableModelResponse<>();

        List<DynamicCategoryDto> foundCategories = new ArrayList<>();

        if (subCategories !=null && !subCategories.isEmpty()){
            foundCategories = dynamicLinkService.findCategoriesByNames(subCategories);
            if (foundCategories.isEmpty()) return null;
        }

        // Check if at least one parameter is filled
        boolean hasAtLeastOne = (fullNames != null && !fullNames.isEmpty())
                || StringUtils.isNotBlank(email)
                || StringUtils.isNotBlank(phone)
                || (tags != null && !tags.isEmpty())
                || (jobTitles != null && !jobTitles.isEmpty())
                || (officesInCharge != null && !officesInCharge.isEmpty())
                || (countries != null && !countries.isEmpty())
                || (employerNames != null && !employerNames.isEmpty())
                || (contactOwnerNames != null && !contactOwnerNames.isEmpty())
                || (types != null && !types.isEmpty())
                || (foundCategories != null && !foundCategories.isEmpty());

        if (!hasAtLeastOne) {
            response.error(
                    "No filters were provided. Please specify at least one criterion such as fullName, email, phone, tag, job title, office in charge , country, employer name, contactOwner name, type or category",
                    "rectify and recall this tool");
            return response;
        }

        jobTitles = resolveJobTitle(response, jobTitles);
        if (jobTitles == null) return response;

        officesInCharge = resolveOfficesInCharge(response, officesInCharge);
        if (officesInCharge == null) return response;

        List<ContactNameModelDTO> names = resolveFullNames(response, fullNames);
        if (names == null) return response;

        countries = communService.resolveCountries(response, countries);
        if (countries == null) return response;


        ContactAgentFilterDTO filter = ContactAgentFilterDTO.builder()
                .fullNames(names)
                .mainMail(email)
                .mainPhone(phone)
                .tags(tags)
                .jobTitles(jobTitles)
                .officesInCharge(officesInCharge)
                .countries(countries)
                .employerShortcuts(employerNames)
                .contactOwnerShortcuts(contactOwnerNames)
                .types(types)
                .categories(foundCategories)
                .build();

        List<ContactModelDTO> results = contactSearchService.getContactForLLM(filter, null);

        if (results.isEmpty()) {
            response.noResults("No Contacts found.",null);
            return response;
        }

        log.debug("[MODEL TOOL] Contact fetched: {}", results.size());
        response.success(results,  " Found : " + results.size() + " Contacts.");
        return response;

    }

    /**
     * Resolves user-provided full names to existing contacts using similarity matching.
     *
     * <p>Performs fuzzy matching against stored firstName + lastName combinations.
     *
     * @param response
     * @param fullNames list of input full names
     * @return matched structured contact name DTOs
     */
    @Override
    public List<ContactNameModelDTO> resolveFullNames(ExplainableModelResponse<?> response, List<String> fullNames) {
        if (isNullOrEmpty(fullNames)) return List.of();

        List<ContactNameModelDTO> allContacts =
                contactSearchService.getContactNames(null, null);

        Map<String, ContactNameModelDTO> fullNameMap = new HashMap<>();

        for (ContactNameModelDTO c : allContacts) {
            if (c == null) continue;

            String key = c.getFirstName() + " " + c.getLastName();
            fullNameMap.put(key, c);
        }

        List<String> matchedNames =
                AgenticUtils.resolveMatchesWithSimilaritySearch(
                        fullNames,
                        new ArrayList<>(fullNameMap.keySet()),
                        null
                );
        if (matchedNames.isEmpty()){
            response.error("No matching fullNames in the system for :" + fullNames,"Existing fullNames are : " +  matchedNames);
            return null;
        }
        response.appendExplanation(" Matched full names " + matchedNames +
                " based on input " + fullNames+".");
        return matchedNames.stream()
                .map(fullNameMap::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Resolves job titles using similarity search against known job titles.
     *
     * @param response
     * @param jobTitles user input job titles
     * @return matched job titles
     */
    public List<String> resolveJobTitle(ExplainableModelResponse<?> response, List<String> jobTitles){
        if (isNullOrEmpty(jobTitles)) return List.of();

        List<String> allJobTitles = getAllJobTitles().stream().map(ParameterModelDTO::getValue).toList();
        List<String> matchedJobs = AgenticUtils.resolveMatchesWithSimilaritySearch(jobTitles, allJobTitles, null);
        if (matchedJobs.isEmpty()){
            response.error("No matching job titles in the system for :" + jobTitles,"Existing job titles are : " +  allJobTitles);
            return null;
        }
        response.appendExplanation(" Matched job titles " + matchedJobs +
                " based on input " + jobTitles+".");
        return matchedJobs;
    }

    /**
     * Resolves office names ("office in charge") using fuzzy matching.
     *
     * @param response
     * @param officesInCharge user input office names
     * @return matched valid office names
     */
    public List<String> resolveOfficesInCharge(ExplainableModelResponse<?> response, List<String> officesInCharge){
        if (isNullOrEmpty(officesInCharge)) return List.of();

        List<String> allOfficeNames = getAllOfficesInCharge();
        List<String> matchedOffices = AgenticUtils.resolveMatchesWithSimilaritySearch(officesInCharge, allOfficeNames, null);
        if (matchedOffices.isEmpty()){
            response.error("No matching offices in charge in the system for :" + officesInCharge,"Existing offices in charge are : " +  matchedOffices);
            return null;
        }
        response.appendExplanation(" Matched offices in charge " + matchedOffices +
                " based on input " + officesInCharge+".");
        return matchedOffices;
    }


    /**
     * Checks if a list contains usable values.
     *
     * @param list input list
     * @return true if not null and not empty
     */
    private boolean isNullOrEmpty(List<String> list) {
        return list == null || list.isEmpty();
    }

}
