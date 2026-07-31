package com.africinvest.erp.repository.dashboard;

import com.africinvest.erp.domain.dashboard.DashboardLayout;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.dashboard.DashboardLayoutIdNameDto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface DashboardLayoutRepository extends JpaRepository<DashboardLayout, Long> {

  List<DashboardLayout> findAllByAdminId(Long adminId);

  @Query("select dl from DashboardLayout dl where dl.admin.id = ?1 and dl.id = ?2")
  DashboardLayout findByIdByIdAndAdminId(Long adminId, Long id);

  @Query("select new com.africinvest.erp.dto.dashboard.DashboardLayoutIdNameDto(dl.id, dl.name) from DashboardLayout dl where dl.admin.id = ?1")
  List<DashboardLayoutIdNameDto> findAllIdNameByAdminId(Long adminId);

  @Modifying
  @Query(value = "update DashboardLayout set admin= null where admin = ?1")
  public void updateOnDeleteUser(AIUser user);

}
