package com.africinvest.erp.service.notice;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.notice.NoticeDto;
import com.africinvest.erp.dto.notice.NoticeFilterDto;
import com.africinvest.erp.dto.notice.NoticeShortcutDto;
import com.africinvest.erp.dto.notice.NoticeValidationDto;
import org.springframework.data.domain.PageRequest;

public interface INoticeService {

  public void saveNotice(NoticeDto noticeDto);

  public ResultListWrapper<NoticeShortcutDto> getNoticesPage(NoticeFilterDto filter,
                                                             PageRequest pageRequest,
                                                             SpecificationConfig specificationConfig, Integer revisionId);

  public void deleteNotice(Long noticeId);

  public Boolean fundAndDueDateValidation(NoticeValidationDto validationDto);

  public ResultListWrapper<NoticeDto> getAllNotices(NoticeFilterDto filter);


  public BankAccountDto getBankAccountByFund(Long fundId);

  public void removeDuplicateRecords();

  public NoticeDto getNoticeRevisionById(Long entityId, Integer revisionNumber);
}
