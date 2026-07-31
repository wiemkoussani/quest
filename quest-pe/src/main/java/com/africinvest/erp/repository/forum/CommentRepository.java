package com.africinvest.erp.repository.forum;

import com.africinvest.erp.domain.forum.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    Optional<Comment> findById(Long id);

    Comment findByRepliesContains(Comment comment);
}
