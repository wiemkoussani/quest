package com.africinvest.app;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Quest API",
        version = "1.0",
        description = "API documentation for Quest-pe"
    )
)
public class SwaggerConfig {

//    springdoc.pathsToMatch=/erp/accessAndRightsManagement/**, /erp/accessRights/**, /erp/apiConfiguration/**, /erp/calendar/**, /erp/chat/**, /erp/checklist/**, /erp/coInvestor/**, /erp/committee/**, /erp/commons/**, /erp/company/**, /erp/companyAndDealOpportunity/**, /erp/complianceRule/**, /erp/crm/**, /erp/customRules/**, /erp/deal/**, /erp/dealAndCompany/**, /erp/dealAndCompanyOpportunity/**, /erp/deliverables/**, /erp/document/**, /erp/DynamicLink/**, /erp/edm/**, /erp/ExportExcelCsv/**, /erp/externalCalendars/**, /erp/financial/**, /erp/financialInstrument/**, /erp/flyway/**, /erp/followUp/**, /erp/formBuilder/**, /erp/forum/**, /erp/fund/**, /erp/fundstatements/**, /erp/gitCommits/**, /erp/grantmanagement/**, /erp/imapConfigurations/**, /erp/impactData/**, /erp/ImportTaskAndMatching/**, /erp/investor/**, /erp/loans/**, /erp/mailing/**, /erp/mission/**, /erp/notices/**, /erp/notification/**, /erp/outlook/**, /erp/overviewFields/**, /erp/parameters/**, /erp/portfolio/**, /erp/position/**, /erp/positionFieldsConfig/**, /erp/powerBi/**, /erp/privacy/**, /erp/process/**, /erp/quartzMail/**, /erp/relations/**, /erp/reporting/**, /erp/roleBasedAccessManagemet/**, /erp/savedSearch/**, /erp/searchHistory/**, /erp/shared/**, /erp/shareholding/**, /erp/spv/**, /erp/timeSheet/**, /erp/userManagement/**, /erp/versioning/**, /erp/workflow/**


  @Bean
  public GroupedOpenApi erpApi() {
    return GroupedOpenApi.builder()
        .group("erp")
        .packagesToScan("com.africinvest.erp.controller")
        .pathsToMatch("/erp/**")
        .pathsToExclude("/erp/entities/revisions/**")
//        .pathsToMatch(
//            "/erp/accessAndRightsManagement/**",
//            "/erp/accessRights/**",
//            "/erp/apiConfiguration/**",
//            "/erp/calendar/**",
//            "/erp/chat/**",
//            "/erp/checklist/**",
//            "/erp/coInvestor/**",
//            "/erp/committee/**",
//            "/erp/commons/**",
//            "/erp/company/**",
//            "/erp/companyAndDealOpportunity/**",
//            "/erp/complianceRule/**",
//            "/erp/crm/**",
//            "/erp/customRules/**",
//            "/erp/deal/**",
//            "/erp/dealAndCompany/**",
//            "/erp/dealAndCompanyOpportunity/**",
//            "/erp/deliverables/**",
//            "/erp/document/**",
//            "/erp/DynamicLink/**",
//            "/erp/edm/**",
//            "/erp/ExportExcelCsv/**",
//            "/erp/externalCalendars/**",
//            "/erp/financial/**",
//            "/erp/financialInstrument/**",
//            "/erp/flyway/**",
//            "/erp/followUp/**",
//            "/erp/formBuilder/**",
//            "/erp/forum/**",
//            "/erp/fund/**",
//            "/erp/fundstatements/**",
//            "/erp/gitCommits/**",
//            "/erp/grantmanagement/**",
//            "/erp/imapConfigurations/**",
//            "/erp/impactData/**",
//            "/erp/ImportTaskAndMatching/**",
//            "/erp/investor/**",
//            "/erp/loans/**",
//            "/erp/mailing/**",
//            "/erp/mission/**",
//            "/erp/notices/**",
//            "/erp/notification/**",
//            "/erp/outlook/**",
//            "/erp/overviewFields/**",
//            "/erp/parameters/**",
//            "/erp/portfolio/**",
//            "/erp/position/**",
//            "/erp/positionFieldsConfig/**",
//            "/erp/powerBi/**",
//            "/erp/privacy/**",
//            "/erp/process/**",
//            "/erp/quartzMail/**",
//            "/erp/relations/**",
//            "/erp/reporting/**",
//            "/erp/roleBasedAccessManagemet/**",
//            "/erp/savedSearch/**",
//            "/erp/searchHistory/**",
//            "/erp/shared/**",
//            "/erp/shareholding/**",
//            "/erp/spv/**",
//            "/erp/timeSheet/**",
//            "/erp/userManagement/**",
//            "/erp/versioning/**",
//            "/erp/workflow/**"
//        )
        .build();
  }
}


