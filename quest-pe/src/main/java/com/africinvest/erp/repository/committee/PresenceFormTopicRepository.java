package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.PresenceFormTopic;
import java.util.Collection;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.africinvest.erp.repository.base.GenericDeleteRepository;

public interface PresenceFormTopicRepository extends GenericDeleteRepository<PresenceFormTopic, Long> {

}
