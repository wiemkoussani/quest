package com.africinvest.erp.agentic.tool.contactTool;

import com.africinvest.erp.agentic.model.contact.ContactModelDTO;
import com.africinvest.erp.agentic.model.contact.ContactNameModelDTO;
import com.africinvest.erp.agentic.model.contact.ParameterNameValueModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.crm.ParameterModelDTO;
import com.africinvest.erp.dto.dynmicLink.DynamicCategoryDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IContactSearchTool {

    @Tool(description = """
Returns all available contact types and subtypes.
IMPORTANT: Types are DIFFERENT from categories.
- Type = what kind of entity the contact IS (e.g. a DEAL, an INVESTOR, or OTHER).
- Subtype = further classification within that type.
Both type and subType are always required, never leave either empty.
Always call this before using the types filter in filterContacts.

""")
    List<ParameterNameValueModelDTO> getAllTypes();


    /***  jobs    ***/
    @Tool(description = """
Returns all available job titles in the contact system.
Call this tool when the user refers to a role, position, or profession.
""")    List<ParameterModelDTO> getAllJobTitles();

    /***  categories    ***/
    @Tool(description = """
Returns all available contact categories and their subcategories.
A CATEGORY is a broad grouping of subcategories.
A SUBCATEGORY is a specific role within a category.
 Always call this before using the categories filter in filterContacts.
 Always prefer subCategory values for filtering.
 Use category name only when the user explicitly refers to the broad group
 and no specific subCategory is mentioned.
""")
    List<DynamicCategoryDto> getAllCategories();

    @Tool(description = """
Returns all available office in charge.
""")
    List<String> getAllOfficesInCharge();

    @Tool(description = """
Search and filter contacts using any combination of criteria.
Use this tool when the user wants to find contacts based on one or more of:
- Personal info: fullNames, email, phone
- Professional info: jobTitles, officesInCharge
- Business info: tags, categories, countries
- Organizational info: employerNames, contactOwnerNames, types
All fields are optional. Multiple fields combine as AND logic.
Within each field, values combine as OR logic.
Use getAllTypes(), getAllCountries()
first if you need valid values for types or categories.
Never use ISO codes. If user mentions a region, call getAllCountries()
first and use the exact names returned.
""")
    ExplainableModelResponse<List<ContactModelDTO>> filterContacts(
            @ToolParam(description = "List of fullNames, partial match , firstname or lastname are allowed", required = false)
            List<String> fullNames,
            @ToolParam(description = "Email address", required = false)
            String email,
            @ToolParam(description = "Phone number", required = false)
            String phone,
            @ToolParam(description = "List of tags, contact must have at least one", required = false)
            List<String> tags,
            @ToolParam(description = "List of job titles, e.g. 'CEO', 'Analyst'", required = false)
            List<String> jobTitles,
            @ToolParam(description = "List of office In charge, e.g. 'Paris Office', 'Tunis'", required = false)
            List<String> officesInCharge,
            @ToolParam(description = "List of countries. If user specifies countries directly, dont call getAllCountries(). " +
                    "Never use ISO codes. If user mentions a region/continent, call getAllCountries() first and use the exact names returned.", required = false)
            List<String> countries,
            @ToolParam(description = "List of employer names", required = false)
            List<String> employerShortcuts,
            @ToolParam(description = "List of contact owner names", required = false)
            List<String> contactOwnerShortcuts,
            @ToolParam(description = "Type+subType pairs from getAllTypes(). Both fields required. Expand to all subtypes if none specified.", required = false)
            List<ParameterNameValueModelDTO> types,
            @ToolParam(description = "List of subcategory names from getAllCategories().", required = false)
            List<String> subCategories
    );

    List<ContactNameModelDTO> resolveFullNames(ExplainableModelResponse<?> response, List<String> fullNames);


}
