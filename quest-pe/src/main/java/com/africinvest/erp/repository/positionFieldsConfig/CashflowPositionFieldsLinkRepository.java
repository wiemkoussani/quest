package com.africinvest.erp.repository.positionFieldsConfig;

import com.africinvest.erp.domain.positionFieldsConfig.CashflowPositionFieldsLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CashflowPositionFieldsLinkRepository extends JpaRepository<CashflowPositionFieldsLink, Long> {

}
