package com.africinvest.erp.repository.parameter;

import com.africinvest.erp.domain.parameter.EntityChangeLogEvent;
import com.africinvest.erp.enumerations.EntityChangeLogStatusEnum;
import com.africinvest.erp.enumerations.EntityTypeEnum;
import java.util.List;
import org.springframework.data.repository.CrudRepository;

public interface EntityChangeLogEventRepository extends CrudRepository<EntityChangeLogEvent, Long> {

  public List<EntityChangeLogEvent> findByEntityTypeAndStatusOrderByModficationDateAsc(
      EntityTypeEnum type,
      EntityChangeLogStatusEnum status);

  public void deleteByEntityId(Long enttyId);

}
