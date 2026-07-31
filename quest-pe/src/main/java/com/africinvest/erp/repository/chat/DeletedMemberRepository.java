package com.africinvest.erp.repository.chat;

import com.africinvest.erp.domain.chat.DeletedMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeletedMemberRepository extends JpaRepository<DeletedMember, Long> {
}
