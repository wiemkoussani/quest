package com.africinvest.erp.controller.forum;

import com.africinvest.erp.domain.commons.SpecificationConfig;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.service.forum.IPostService;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/forum/posts")
public class PostController {

  private final IPostService postService;


  @GetMapping()
  public ResponseEntity<List<PostDto>> getPosts(Principal principal,
      @RequestParam(name = "sortField", required = false, defaultValue = "publicationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(postService.getPosts(principal, null, null, specificationConfig), HttpStatus.OK);
  }

  @GetMapping(value = "/dealRelated/{dealId}")
  public ResponseEntity<List<PostDto>> getPostsByDeal(Principal principal, @PathVariable Long dealId,
      @RequestParam(name = "sortField", required = false, defaultValue = "publicationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(postService.getPosts(principal, dealId, null, specificationConfig), HttpStatus.OK);
  }

  @GetMapping(value = "/entityRelated/{entityId}")
  public ResponseEntity<List<PostDto>> getPostsByEntity(Principal principal, @PathVariable Long entityId,
      @RequestParam(name = "sortField", required = false, defaultValue = "publicationDate") String sortField,
      @RequestParam(name = "order", required = false, defaultValue = "DESC") String order,
      @RequestParam(name = "groupByField", required = false, defaultValue = "") String groupByField,
      @RequestParam(name = "searchTerm", required = false, defaultValue = "") String searchTerm) {
    SpecificationConfig specificationConfig = new SpecificationConfig(sortField, order,
        groupByField, searchTerm);
    return new ResponseEntity<>(postService.getPosts(principal, null, entityId, specificationConfig), HttpStatus.OK);
  }

  @PostMapping
  public ResponseEntity<PostDto> addPost(@RequestBody PostDto postDto,
      @RequestParam(name = "dealId", required = false) Long dealId,
      @RequestParam(name = "entityId", required = false) Long entityId) {
    return new ResponseEntity<>(postService.savePost(postDto, dealId, entityId), HttpStatus.CREATED);
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> removePost(@PathVariable Long id) {
    postService.deletePostById(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @GetMapping(value = "/{id}")
  public PostDto getPostById(@PathVariable Long id) {
    return postService.getPostById(id);
  }

  @PutMapping(value = "/{userId}/follow/{postId}")
  public void updateFollowStatus(@PathVariable Long userId, @PathVariable Long postId) {
    postService.updateFollowStatus(userId, postId);
  }


}