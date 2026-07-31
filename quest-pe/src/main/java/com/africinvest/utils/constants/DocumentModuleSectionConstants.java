package com.africinvest.utils.constants;

import com.africinvest.erp.dto.document.DocumentSourceNameDto;
import java.util.List;
import java.util.Map;

public class DocumentModuleSectionConstants {

  public static final String UPLOAD_COMPONENT_PREFIX = "UploadFileInputComponent";
  public static final List<String> DEAL_PROFILE_STATIC_SUBSECTIONS = List.of("DEAL.DEAL_ITEMS.DOCUMENTS", "DEAL.STAKEHOLDERS",
      "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS", "DEAL.DEAL_ITEMS.SHAREHOLDERS_AND_GOVERNANCE");

  public static final List<String> DEAL_ESG_STATIC_SUBSECTIONS = List.of("ESG.ESGFIRSTTAP", "ESG.IMPACT_DATA", "ESG.DOCUMENTS");

  public static final List<String> FUND_ACTIVITIES_AND_FUNDRAISING_STATIC_SUBSECTIONS = List.of(
      "FUND.FUND_ITEMS.MEETINGS", "FUND.FUND_ITEMS.FUNDRAISING", "FUND.FUND_ITEMS.EVENT");

  public static final List<String> FUND_MANAGEMENT_STATIC_SUBSECTIONS = List.of(
      "FUND.FUND_ITEMS.CASHFLOWS");

  public static final List<String> COMPANY_PROFILE_STATIC_SUBSECTIONS = List.of("COMPANY.DOCUMENTS", "COMPANY.ACTIVITIES_AND_MEETINGS");

  public static final List<String> INVESTOR_PROFILE_STATIC_SUBSECTIONS = List.of("INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS",
      "INVESTORS.PROFILE_ITEMS.MAIN", "INVESTORS.PROFILE_ITEMS.KYC");

  public static final List<String> VEHICLE_PROFILE_STATIC_SUBSECTIONS = List.of("INVESTORS.PROFILE_ITEMS.KYC_DOCUMENTS",
      "INVESTORS.PROFILE_ITEMS.MAIN", "INVESTORS.PROFILE_ITEMS.KYC");

  public static final Map<String, List<String>> SHARED_SECTIONS = Map.of(
      "DEAL", List.of("DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW", "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS"),
      "FUND", List.of("FUND.FUND_ITEMS.CASHFLOWS", "FUND.FUND_ITEMS.MEETINGS"),
      "COMPANY", List.of("COMPANY.ACTIVITIES_AND_MEETINGS"),
      "INVESTOR", List.of("INVESTORS.ACTIVITIES"),
      "CONTACT", List.of("CONTACTS.CONTACTS_ITEMS.ACTIVITIES"),
      "VEHICLE", List.of("INVESTORS.ACTIVITIES")
  );

  public static final Map<String, Map<String, List<DocumentSourceNameDto>>> CROSS_MODULE_SECTION_MAPPING = Map.of(
      "DEAL", Map.of(
          "DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW", List.of(
              new DocumentSourceNameDto("FUND", "FUND.FUND_ITEMS.CASHFLOWS")
          ),
          "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS", List.of(
              new DocumentSourceNameDto("FUND", "FUND.FUND_ITEMS.MEETINGS"),
              new DocumentSourceNameDto("COMPANY", "COMPANY.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("INVESTOR", "INVESTORS.ACTIVITIES"),
              new DocumentSourceNameDto("CONTACT", "CONTACTS.CONTACTS_ITEMS.ACTIVITIES"),
              new DocumentSourceNameDto("VEHICLE", "INVESTORS.ACTIVITIES")
          )
      ),
      "FUND", Map.of(
          "FUND.FUND_ITEMS.CASHFLOWS", List.of(
              new DocumentSourceNameDto("DEAL", "DEAL.DEAL_ITEMS.INVESTMENT_AND_CASHFLOW")
          ),
          "FUND.FUND_ITEMS.MEETINGS", List.of(
              new DocumentSourceNameDto("DEAL", "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("COMPANY", "COMPANY.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("INVESTOR", "INVESTORS.ACTIVITIES"),
              new DocumentSourceNameDto("CONTACT", "CONTACTS.CONTACTS_ITEMS.ACTIVITIES"),
              new DocumentSourceNameDto("VEHICLE", "INVESTORS.ACTIVITIES")
          )
      ),
      "COMPANY", Map.of(
          "COMPANY.ACTIVITIES_AND_MEETINGS", List.of(
              new DocumentSourceNameDto("DEAL", "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("FUND", "FUND.FUND_ITEMS.MEETINGS"),
              new DocumentSourceNameDto("INVESTOR", "INVESTORS.ACTIVITIES"),
              new DocumentSourceNameDto("CONTACT", "CONTACTS.CONTACTS_ITEMS.ACTIVITIES"),
              new DocumentSourceNameDto("VEHICLE", "INVESTORS.ACTIVITIES")
          )
      ),
      "INVESTOR", Map.of(
          "INVESTORS.ACTIVITIES", List.of(
              new DocumentSourceNameDto("DEAL", "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("FUND", "FUND.FUND_ITEMS.MEETINGS"),
              new DocumentSourceNameDto("COMPANY", "COMPANY.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("CONTACT", "CONTACTS.CONTACTS_ITEMS.ACTIVITIES"),
              new DocumentSourceNameDto("VEHICLE", "INVESTORS.ACTIVITIES")
          )
      ),
      "CONTACT", Map.of(
          "CONTACTS.CONTACTS_ITEMS.ACTIVITIES", List.of(
              new DocumentSourceNameDto("DEAL", "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("FUND", "FUND.FUND_ITEMS.MEETINGS"),
              new DocumentSourceNameDto("COMPANY", "COMPANY.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("INVESTOR", "INVESTORS.ACTIVITIES"),
              new DocumentSourceNameDto("VEHICLE", "INVESTORS.ACTIVITIES")
          )
      ),
      "VEHICLE", Map.of(
          "INVESTORS.ACTIVITIES", List.of(
              new DocumentSourceNameDto("DEAL", "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("FUND", "FUND.FUND_ITEMS.MEETINGS"),
              new DocumentSourceNameDto("COMPANY", "COMPANY.ACTIVITIES_AND_MEETINGS"),
              new DocumentSourceNameDto("CONTACT", "CONTACTS.CONTACTS_ITEMS.ACTIVITIES"),
              new DocumentSourceNameDto("INVESTOR", "INVESTORS.ACTIVITIES")
          )
      )
  );

  public static final List<String> ACTIVITIES_SECTIONS = List.of(
      "DEAL.DEAL_ITEMS.ACTIVITIES_AND_MEETINGS",
      "FUND.FUND_ITEMS.MEETINGS",
      "COMPANY.ACTIVITIES_AND_MEETINGS",
      "INVESTORS.ACTIVITIES",
      "CONTACTS.CONTACTS_ITEMS.ACTIVITIES",
      "INVESTORS.ACTIVITIES"
  );

}
