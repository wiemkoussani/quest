package com.africinvest.erp.repository.mailing;

import com.africinvest.erp.domain.mailing.MassMailInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MassMailInfoRepository extends JpaRepository<MassMailInfo, Long> {


}
