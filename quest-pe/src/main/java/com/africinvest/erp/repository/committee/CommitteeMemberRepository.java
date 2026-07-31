package com.africinvest.erp.repository.committee;

import com.africinvest.erp.domain.committee.CommitteeMember;
import java.util.List;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface CommitteeMemberRepository extends GenericDeleteRepository<CommitteeMember, Long>,
    RevisionRepository<CommitteeMember, Long, Integer> {


  @Query("SELECT DISTINCT m "
      + "FROM CommitteeMember m "
      + "JOIN m.committeMemberships ms "
      + "JOIN ms.name e "
      + "WHERE e.id = :memberId"
  )
  List<CommitteeMember> findByMemberId(Long memberId);

  Page<CommitteeMember> findAll(Pageable pageable);

  void deleteByCompany_Id(Long companyId);


}
