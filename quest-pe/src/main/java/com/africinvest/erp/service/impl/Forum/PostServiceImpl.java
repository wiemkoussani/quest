package com.africinvest.erp.service.impl.Forum;

import com.africinvest.app.EntitySpecification;
import com.africinvest.erp.converters.mappers.CommentMapper;
import com.africinvest.erp.converters.mappers.PostMapper;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.domain.commons.Tag;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.commons.TagRepository;
import com.africinvest.erp.repository.deal.DealRepository;
import com.africinvest.erp.repository.forum.PostRepository;
import com.africinvest.erp.repository.specification.PostSpecification;
import com.africinvest.erp.repository.userManagement.AIUserRepository;
import com.africinvest.erp.service.accessRights.IAccessRightsSpecificationService;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.forum.IPostService;
import java.security.Principal;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements IPostService {

  private final PostRepository postRepository;

  private final PostMapper postMapper;

  private final TagRepository tagRepository;

  private final AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  private final AIUserRepository userRepository;

  private final CommentMapper commentMapper;

  private final DealRepository dealRepository;

  private final IAccessRightsSpecificationService accessRightsSpecificationService;

  private final IDocumentService documentService;

  @Override
  public PostDto savePost(PostDto postDto, Long dealId, Long entityId) {
    Post savedPost;
    Post post = savePostTags(postDto);
    setPostAuthor(post);

    if (post.getId() != null) {
      savedPost = initiateSavedPost(post);
    } else {
      savedPost = postRepository.save(post);
    }

    if (dealId != null && savedPost.getDeal() == null) {
      dealRepository.findById(dealId).ifPresent(savedPost::setDeal);
    }

    if (entityId != null && savedPost.getEntitySummary() == null) {
      africinvestEntitySummaryRepository.findById(entityId).ifPresent(savedPost::setEntitySummary);
    }

    documentService.removeStagingTagFromDocument(savedPost.getDocument());

    return postMapper.postToPostDto(postRepository.save(savedPost));
  }

  @Override
  public void deletePostById(Long id) {
    this.postRepository.deleteById(id);
  }


  @Override
  public PostDto getPostById(Long id) {
    return postMapper.postToPostDto(findPostById(id));
  }

  @Override
  public List<PostDto> getPosts(Principal principal, Long dealId, Long entityId, SpecificationConfig specificationConfig) {
    specificationConfig.setSearchFields(
        Arrays.asList("content", "title"));
    Specification<Post> specification = Specification.where(
        new EntitySpecification<>(new PostSpecification(dealId, entityId), specificationConfig));
    specification = specification.and(accessRightsSpecificationService.getPostSpecification());
    List<Post> posts = postRepository.findAll(specification);
    List<PostDto> convertedPosts = postMapper.postListToPostDtoList(posts);
    setPostsFollowedByCurrentUser(convertedPosts, principal);
    return convertedPosts;
  }

  @Override
  public void updateFollowStatus(Long userId, Long postId) {
    Set<AIUser> followers;
    Post post = findPostById(postId);
    AIUser currentUser = userRepository.findById(userId).orElse(null);
    if (post != null && currentUser != null) {
      followers = post.getFollowers();
      if (followers.contains(currentUser)) {
        followers.remove(currentUser);
      } else {
        followers.add(currentUser);
      }
      postRepository.save(post);
    }
  }

  @Override
  public void deletePostsRelatedToDeal(Long dealId) {
    List<Post> posts = postRepository.findByDeal_Id(dealId);
    postRepository.deleteAll(posts);
  }

  @Override
  public void deletePostsRelatedToEntity(Long dealId) {
    List<Post> posts = postRepository.findByEntitySummary_Id(dealId);
    postRepository.deleteAll(posts);
  }

  private void setPostAuthor(Post post) {
    post.setAuthor(findUserById(post.getAuthor().getId()));
  }

  private Post savePostTags(PostDto postDto) {
    List<Tag> tags = new ArrayList<>();
    for (AfricinvestEntityDto tag : postDto.getTags()) {
      if (tag.getId() == null) {
        tags.add(new Tag(tag.getName()));
      } else {
        tags.add(findTagById(tag.getId()));

      }
    }
    Iterable<Tag> savedTags = tagRepository.saveAll(tags);
    Set<AfricinvestEntitySummary> tagSummaryList = new HashSet<>();
    AfricinvestEntitySummary tagSummary;
    for (Tag tg : savedTags) {
      tagSummary = new AfricinvestEntitySummary(tg.getId(), tg.getValue(),
          AfricinvestEntityEnumType.TAG, "TAG");
      tagSummary.setAfricinvestEntity(tg);
      tagSummaryList.add(tagSummary);
    }
    Post post = postMapper.postDtoToPost(postDto);
    post.setTags(tagSummaryList);
    africinvestEntitySummaryRepository.saveAll(tagSummaryList);
    return post;
  }

  private List<Long> getPostsIds(List<Post> posts) {
    return posts.stream().map(Post::getId).toList();
  }

  private AIUser getUserFromPrincipal(Principal principal) {
    return userRepository.findByLogin(principal.getName());
  }


  private Post findPostById(Long id) {
    return postRepository.findById(id).orElse(null);
  }

  private AIUser findUserById(Long id) {
    return userRepository.findById(id).orElse(null);
  }

  private Tag findTagById(Long id) {
    return tagRepository.findById(id).orElse(null);
  }

  private Post initiateSavedPost(Post post) {
    Optional<Post> optionalRetrievedPost = postRepository.findById(post.getId());
    Post retrievedPost = new Post();
    if (optionalRetrievedPost.isPresent()) {
      retrievedPost = optionalRetrievedPost.get();
      retrievedPost.setTitle(post.getTitle());
      retrievedPost.setContent(post.getContent());
      retrievedPost.setTags(post.getTags());
      retrievedPost.setDocument(post.getDocument());
      retrievedPost.setFileType(post.getFileType());
      retrievedPost.setVisibility(post.getVisibility());
    }
    return retrievedPost;
  }

  private void setPostsFollowedByCurrentUser(List<PostDto> convertedPosts, Principal principal) {
    AIUser currentUser = getUserFromPrincipal(principal);
    List<Post> postsFollowedByCurrentUser = postRepository.findByFollowers_Id(currentUser.getId());
    List<Long> followedPostsIds = getPostsIds(postsFollowedByCurrentUser);
    convertedPosts.stream()
        .filter(post -> followedPostsIds.contains(post.getId()))
        .forEach(postDto -> postDto.setCurrentUserFollowing(true));
  }
}
