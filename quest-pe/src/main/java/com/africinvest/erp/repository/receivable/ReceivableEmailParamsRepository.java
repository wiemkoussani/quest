package com.africinvest.erp.repository.receivable;

import com.africinvest.erp.domain.receivable.ReceivableEmailParams;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

public interface ReceivableEmailParamsRepository extends
        GenericDeleteRepository<ReceivableEmailParams, Long> {

    @Modifying
    @Query("update ReceivableEmailParams param set param.receivable = null where param.receivable.id = ?1")
    void disjointByReceivableId(Long receivableId);

    @Modifying
    @NativeQuery("update receivable_email_params set deal_id = null where deal_id = ?1")
    void dissociateByDeal(Long dealId);
}
