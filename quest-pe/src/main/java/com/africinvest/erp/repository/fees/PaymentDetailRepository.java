package com.africinvest.erp.repository.fees;

import com.africinvest.erp.domain.fees.PaymentDetail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentDetailRepository extends JpaRepository<PaymentDetail, Long> {
}
