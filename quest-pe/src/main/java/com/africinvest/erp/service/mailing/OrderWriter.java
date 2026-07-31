package com.africinvest.erp.service.mailing;

import com.africinvest.erp.domain.mailing.MassMailInfo;
import com.africinvest.erp.repository.mailing.MassMailInfoRepository;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderWriter implements ItemWriter<MassMailInfo> {

  @Autowired
  MassMailInfoRepository massMailInfoRepository;

  @Override
  public void write(Chunk<? extends MassMailInfo> list) throws Exception {
    massMailInfoRepository.saveAllAndFlush(list);
  }
}
