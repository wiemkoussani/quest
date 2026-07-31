package com.africinvest.erp.agentic.tool.contactTool;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import com.africinvest.erp.agentic.model.alert.AlertModelDTO;
import com.africinvest.erp.agentic.model.alert.ComplianceAlertModelDTO;
import com.africinvest.erp.agentic.model.contact.ContactDetailsModelDTO;
import com.africinvest.erp.agentic.model.contact.ContactMiniModelDTO;
import com.africinvest.erp.agentic.model.contact.ContactNameModelDTO;
import com.africinvest.erp.agentic.model.contact.KycContactModelDTO;
import com.africinvest.erp.agentic.model.followUp.FollowUpModelDTO;
import com.africinvest.erp.agentic.model.agent.EntityResponseModelDTO;
import com.africinvest.erp.agentic.model.agent.ExplainableModelResponse;
import com.africinvest.erp.dto.relations.DynamicRelationDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

public interface IContactTool {

    @Tool(description = "Returns the number of contacts in the system.")
    int countContacts();

    @Tool(description = """
            Returns ALL contacts with their names: { firstName: string, lastName: string }.
            Use ONLY when the user explicitly asks to list, browse, or count ALL contacts.
            NEVER call this tool when looking up a specific contact — use verifyContactName instead.
            NEVER call this tool in the same request as verifyContactName.
            """)
    List<ContactNameModelDTO> getAllContactNames();


    @Tool(description = """
            Returns all relationships of all contacts matching the given name.
            Each relation contains the linked entity name, type, and the nature of the relationship.
            Use this when the user asks about a contact's connections, roles, employer, or relationships.
             Never expose linkId or internal type codes (e.g. CONTACTS.ADD_CONTACT_CONTACT_OWNER) in responses.
             Use entityType, entityName and linkType to present results in a human-readable way.
            """)
    ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<DynamicRelationDto>>>> getContactRelationsByContactName(
            @ToolParam(description = "First name of the contact. Partial match allowed.") String fullName
    );

    @Tool(description = "Returns KYC (Know Your Customer) information for all contacts matching the given name. " +
            "Each result includes basic contact identity details and the associated KYC data. ")
    ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, KycContactModelDTO>>>
    getContactKnowYourCustomerInfo(
            @ToolParam(description = "full name of the contact. Partial match, firstname or lastname are allowed.") String fullName);

    @Tool(description = "Returns the list of activities for contacts matching the given first name and last name. "
            + "Each result includes basic contact identity details and the associated activities. ")
    ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<ActivityModelDTO>>>> getContactActivities(
            @ToolParam(description = "full name of the contact. Partial match, firstname or lastname are allowed.") String fullName);

    @Tool(
            description = """
                    Returns detailed information about contacts including : name , email , phone, type , addresses, tags, job, office, employer, contact owner, introducers, activities, categories, socialMedia(linkedin, instagram, whatsup) and other dates,
                    matching the given firstname and lastname.
                    """
    )
    ExplainableModelResponse<List<ContactDetailsModelDTO>> getContactDetails(
            @ToolParam(description = "full name of the contact. Partial match, firstname or lastname are allowed.") String fullName);

    @Tool(description = "Returns follow ups for all contacts matching the given name. " +
            "Each result includes basic contact identity details and the associated followups data. ")
    ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<FollowUpModelDTO>>>> getContactFollowUps(
            @ToolParam(description = "full name of the contact. Partial match, firstname or lastname are allowed.") String fullName);

    @Tool(description = "Returns reminders for all contacts matching the given name. " +
            "Each result includes basic contact identity details and the associated reminders data. ")
    ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<AlertModelDTO>>>> getContactReminders(
            @ToolParam(description = "full name of the contact. Partial match, firstname or lastname are allowed.") String fullName);
            

    @Tool(description = "Returns compliance alerts for all contacts matching the given name. " +
            "Each result includes basic contact identity details and the associated compliance alert data. ")
    ExplainableModelResponse<List<EntityResponseModelDTO<ContactMiniModelDTO, List<ComplianceAlertModelDTO>>>> getContactComplianceAlerts(
            @ToolParam(description = "full name of the contact. Partial match, firstname or lastname are allowed.") String fullName);


}
