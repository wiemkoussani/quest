package com.africinvest.migration.partitions.bloc105;

import com.africinvest.erp.domain.document.DocumentSource;
import com.africinvest.erp.repository.document.DocumentSourceRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.List;
import jakarta.transaction.Transactional;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V1_484_0__removeNonDocumentsRelatedDocsSources extends BaseJavaMigration {

  private final DocumentSourceRepository documentSourceRepository = SpringUtility.getBean(DocumentSourceRepository.class);
  List<String> sectionsToRemove = Arrays.asList(
      "INVESTORS.RELATIONS", "INVESTORS.VEHICLES", "INVESTORS.FUNDS", "INVESTORS.ALERTS_AND_REMINDERS",
      "INVESTORS.ACCESS_RIGHTS", "INVESTORS.VEHICLES", "INVESTORS.RELATIONS", "INVESTORS.FUNDS", "INVESTORS.CHAT", "FUND.FUND.RELATIONS",
      "FUND.FUND_ITEMS.VALUATION", "FUND.FUND_ITEMS.TEAM", "FUND.FUND_ITEMS.INVESTORS", "FUND.FUND_ITEMS.FINANCIAL_STATEMENTS",
      "FUND.FUND_ITEMS.ACCESS_RIGHTS", "CONTACTS.ALERTS", "LOANS.LOANS", "DEAL.DEAL_ITEMS.VALUE_CREATION_PLAN", "DEAL.DEAL_ITEMS.TEAM",
      "DEAL.DEAL_ITEMS.PROCESS", "DEAL.DEAL_ITEMS.POSITION", "DEAL.DEAL_ITEMS.LOANS", "DEAL.DEAL_ITEMS.EXIT",
      "DEAL.DEAL_ITEMS.ALERTS_AND_RECEIVABLES",
      "DEAL.DEAL_ITEMS.ACCESS_RIGHTS", "GRANT.GRANT_INFO", "CONTACTS.CONTACTS_ITEMS.RELATIONS",
      "CONTACTS.CONTACTS_ITEMS.ALERTS_AND_REMINDERS", "COMPANY.COMPANY_ITEMS.RELATIONS",
      "COMPANY.COMPANY_ITEMS.FINANCIALS", "COMPANY.COMPANY_ITEMS.ESG", "COMPANY.COMPANY_ITEMS.ESG", "DEAL.DEAL_ITEMS.COMMITTEE",
      "FUND.COMMITTEE", "COMPANY.COMPANY_ITEMS.ALERTS_AND_RECEIVABLES", "COMPANY.COMPANY_ITEMS.ACCESS_RIGHTS",
      "FUND.FUND_ITEMS.PORTFOLIO_MANAGEMENT", "DEAL.DEAL_ITEMS.KEY_CONTACT", "DEAL.DEAL_ITEMS.KEY_CONTACT",
      "FUND.FUND_ITEMS.FUND_RAISING_AND_ACTIVITIES");

  @Override
  @Transactional
  public void migrate(Context context) throws Exception {
    List<DocumentSource> documentSources = documentSourceRepository.findAll();
    documentSources.forEach(documentSource -> {
      if (sectionsToRemove.contains(documentSource.getSectionName())) {
        documentSourceRepository.delete(documentSource);
      }
    });
  }

}
