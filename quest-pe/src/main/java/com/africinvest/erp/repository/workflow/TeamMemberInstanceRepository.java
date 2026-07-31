package com.africinvest.erp.repository.workflow;

import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.workflow.TeamMember;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import java.util.List;
import java.util.Set;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.transaction.annotation.Transactional;

public interface TeamMemberInstanceRepository extends GenericDeleteRepository<TeamMemberInstance, Long>,
    RevisionRepository<TeamMemberInstance, Long, Integer> {

  @Modifying
  @Query("update TeamMemberInstance teamMemberInstance set teamMemberInstance.active=false, teamMemberInstance.dynamicDealTeam = null where teamMemberInstance.dynamicDealTeam.id= ?1")
  void deleteByDynamicDealTeamId(Long dynamicDealTeamId);

  public List<TeamMemberInstance> findAllByDynamicDealTeam_IdAndTeamMemberIsInAndActiveTrue(
      Long dynamicDealTeamId,
      List<TeamMember> validatorList);

  public Long countByDynamicDealTeamIsAndTeamMemberIsAndActiveTrue(DynamicDealTeam dynamicDealTeam,
      TeamMember teamMember);

  void deleteByDynamicDealTeamIsNullAndActiveTrue();

  @Modifying
  @NativeQuery("update team_member_instance set AI_USER_ID = null, concreteUserGhost=?2 where AI_USER_ID = ?1")
  public void updateOnUserDelete(Long userId, String ghost);

  @Modifying
  @Query("update TeamMemberInstance teamMemberInstance set teamMemberInstance.active=false, teamMemberInstance.dynamicFundTeam = null where teamMemberInstance.dynamicFundTeam= ?1")
  void deleteByDynamicFundTeam(DynamicFundTeam dynamicFundTeam);


  @Query("select distinct teamMemberInstance "
      + "from  TeamMemberInstance as teamMemberInstance "
      + "where teamMemberInstance.dynamicFundTeam is not null "
      + "and teamMemberInstance.active is true "
      + "and teamMemberInstance.concreteUser.id in ?1"
  )
  public Set<TeamMemberInstance> findAllByConcreteUsersList(List<Long> ids);


  @Transactional
  @Modifying
  @Query("delete from TeamMemberInstance t where t.teamMember.id in ?1")
  void deleteByTeamMemberIdIn(Set<Long> teamMemberListTobeDeleted);
}
