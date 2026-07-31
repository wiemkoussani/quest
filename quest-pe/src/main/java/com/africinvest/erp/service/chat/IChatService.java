package com.africinvest.erp.service.chat;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.commons.ChatEntityDto;
import com.africinvest.erp.dto.commons.ChatEntityGridDto;
import com.africinvest.erp.dto.commons.ResultListWrapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IChatService {

  @Transactional
  ChatEntityGridDto sendMessage(ChatEntityDto chatEntityDto);

  @Transactional
  ResultListWrapper<ChatEntityGridDto> getOutboxMsgPage(PageRequest pageRequest,
                                                        SpecificationConfig specificationConfig);

  @Transactional
  List<ChatEntityGridDto> getInboxMsg();
}
