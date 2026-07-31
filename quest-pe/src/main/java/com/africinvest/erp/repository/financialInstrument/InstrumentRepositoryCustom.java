package com.africinvest.erp.repository.financialInstrument;

import org.springframework.data.domain.Page;

public interface InstrumentRepositoryCustom {

  Page getRemovedInstruments(int page, int itemPerPage);
}
