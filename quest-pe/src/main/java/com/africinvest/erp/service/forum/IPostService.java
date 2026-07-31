package com.africinvest.erp.service.forum;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.forum.PostDto;
import java.security.Principal;
import java.util.List;

public interface IPostService {

  PostDto savePost(PostDto postDto, Long dealId, Long entityId);

  void deletePostById(Long id);


  PostDto getPostById(Long id);

  List<PostDto> getPosts(Principal principal, Long dealId, Long entityId, SpecificationConfig specificationConfig);

  void updateFollowStatus(Long userId, Long postId);

  void deletePostsRelatedToDeal(Long dealId);

  void deletePostsRelatedToEntity(Long dealId);
}
