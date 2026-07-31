package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.notice.Notice;
import java.util.Date;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface NoticeRepository extends GenericDeleteRepository<Notice, Long>,
    JpaSpecificationExecutor<Notice>, RevisionRepository<Notice, Long, Integer> {

  @Query("select count(notice) from Notice as notice where notice.id != ?1 and notice.fund = ?2 and notice.dueDate = ?3")
  public Long countNoticeByFundIdAndDueDate(Long noticeId, Fund fund, Date dueDate);

  @Query("select count(notice) from Notice as notice where notice.fund = ?1 and notice.dueDate = ?2")
  public Long countAllNoticeByFundIdAndDueDate(Fund fund, Date dueDate);

  @Query("select notice from Notice as notice where notice.fund.id = ?1 and notice.issueDate <= ?2")
  public List<Notice> findNoticeBeforeIssueDate(Long fundId, Date date);

  @Query("SELECT notice.contributors FROM Notice as notice")
  List<Investor> findAllNoticesInvestors();

  public List<Notice> findByFund(Fund fund);

}
