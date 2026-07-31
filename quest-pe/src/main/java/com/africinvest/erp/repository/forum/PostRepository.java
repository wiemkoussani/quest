package com.africinvest.erp.repository.forum;

import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.forum.Post;
import java.util.List;
import java.util.Optional;

import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PostRepository extends JpaRepository<Post, Long>, GenericDeleteRepository<Post, Long>, JpaSpecificationExecutor<Post> {


  Optional<Post> findById(Long Long);

  Post findByCommentsContains(Comment comment);

  public List<Post> findByFollowers_Id(Long userId);

  List<Post> findByDeal_Id(Long userId);

  List<Post> findByEntitySummary_Id(Long userId);

}
