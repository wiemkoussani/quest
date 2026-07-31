package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.ResetPasswordRequest;
import org.springframework.data.repository.CrudRepository;

public interface ResetPasswordRequestRepository extends CrudRepository<ResetPasswordRequest, Long> {

  public ResetPasswordRequest findByUuid(String uuid);

  public void deleteByIpUser_Id(Long id);

  public void deleteByUser_Id(Long id);
}
