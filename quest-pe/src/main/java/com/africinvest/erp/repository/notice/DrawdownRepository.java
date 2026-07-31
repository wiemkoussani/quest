package com.africinvest.erp.repository.notice;

import com.africinvest.erp.domain.notice.Drawdown;
import com.africinvest.erp.domain.notice.Notice;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface DrawdownRepository extends GenericDeleteRepository<Drawdown, Long>,
    RevisionRepository<Drawdown, Long, Integer> {

  public List<Drawdown> findAllByNotice_Id(Long noticeId);

  public List<Drawdown> findAllByNoticeInOrderByDate(List<Notice> notices);

  public void deleteByNotice_Id(Long id);
}
