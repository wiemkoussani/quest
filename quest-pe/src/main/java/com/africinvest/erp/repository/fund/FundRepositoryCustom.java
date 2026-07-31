package com.africinvest.erp.repository.fund;

import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financial.CashflowsStatement;
import com.africinvest.erp.domain.financial.ChangesInNetAssetsStatement;
import com.africinvest.erp.domain.financial.ComprehensiveIncomeStatement;
import com.africinvest.erp.domain.financial.FinancialPositionStatement;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundContacts;
import com.africinvest.erp.domain.fund.FundMeeting;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

public interface FundRepositoryCustom {

  public ResultListWrapper<Fund> findGlobalSearchFundByName(String word, AIUser currentUser);

  Page getRemovedFunds(int page, int itemPerPage);

  List<FundContacts> findDeletedFundContacts(Long fundId, Integer revisionNumber);

  List<FinancialPositionStatement> getFundFinancialPositionStatementPageAtSpecificRevision(
      Long fundId,
      PageRequest pageRequest,
      Integer revisionId);

  List<ComprehensiveIncomeStatement> getFundComprehensiveIncomeStatementPageAtSpecificRevision(
      Long fundId, PageRequest pageRequest,

      Integer revisionId);

  List<ChangesInNetAssetsStatement> getFundChangesInNetAssetsStatementPageAtSpecificRevision(
      Long fundId, PageRequest pageRequest,

      Integer revisionId);

  List<CashflowsStatement> getFundCashflowsStatementPageAtSpecificRevision(Long fundId,
      PageRequest pageRequest,

      Integer revisionId);

  Long countComprehensiveIncomeStatemenAtSpecificRevision(Long fundId,
      Integer revisionId);

  Long countFundFinancialPositionStatementAtSpecificRevision(Long fundId,
      Integer revisionId);

  Long countChangesInNetAssetsStatementAtSpecificRevision(Long fundId,
      Integer revisionId);

  Long countCashflowsStatementAtSpecificRevision(Long fundId,
      Integer revisionId);

  List<FundMeeting> findFundMeetingsAtSpecificRevision(Long fundId,
      Integer revisionId, PageRequest pageRequest);

  Long countFundMeetingsAtSpecificRevision(Long fundId,
      Integer revisionId);

  List<Document> findFundDocumentsAtSpecificRevision(Long fundId, Integer revisionId);

  List<Notice> findFundNoticesPageAtSpecificRevision(Long fundId,
      Integer revisionId, PageRequest pageRequest);

  Long countFundNoticesAtSpecificRevision(Long fundId,
      Integer revisionId);

  Long countFundFundContactsAtSpecificRevision(
      Long fundId, Integer revisionId);

  List<FundContacts> findFundFundContactsAtSpecificRevision(Long fundId,
      Integer revisionNumber, int page, int itemPerPage);

  List<FundDocumentAccessConfig> findFundDocumentAccessConfigAtSpecificRevision(Long fundId,
      Integer revisionId);

  Fund findFundAtSpecificRevision(Long fundId, Integer revisionId);
}
