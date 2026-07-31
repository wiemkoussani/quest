package com.africinvest.erp.repository.mailing;

import com.africinvest.erp.domain.mailing.TrackingPixel;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TrackingPixelRepository extends CrudRepository<TrackingPixel, Long> {

}
