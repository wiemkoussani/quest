package com.africinvest.erp.repository.relations;

import com.africinvest.erp.domain.relations.UserDynamicLink;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface UserDynamicLinkRepository extends JpaRepository<UserDynamicLink, Long>, JpaSpecificationExecutor<UserDynamicLink>,
    RevisionRepository<UserDynamicLink, Long, Integer>, GenericDeleteRepository<UserDynamicLink, Long> {

    Set<UserDynamicLink> findByFundId(Long fundId);

    Set<UserDynamicLink> findByDealId(Long dealId);

    void deleteByDealId(Long dealId);

    void deleteByFundId(Long fundId);

    void deleteByTeamGroupIdIn(Set<Long> teamGroupIds);

    void deleteByTeamMemberIdIn(Set<Long> teamMemberIds);

    @Query("select distinct u.subType from UserDynamicLink u")
    List<String> findAllDistinctSubTypes();

    @Query("select distinct u.entityName from UserDynamicLink u")
    List<String> findAllDistinctEntityNames();

    @Query("SELECT dl " +
        "FROM UserDynamicLink dl " +
        "LEFT JOIN dl.user u " +
        "WHERE u.id = :userId ")
    List<UserDynamicLink> findDynamicLinkByUserId(
        @Param("userId") Long userId
    );
}
