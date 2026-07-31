package com.africinvest.erp.controller.forum;

import com.africinvest.erp.dto.forum.CommentDto;
import com.africinvest.erp.dto.forum.CommentReactionDto;
import com.africinvest.erp.exception.CommentNotFoundException;
import com.africinvest.erp.service.forum.ICommentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/erp/forum/comments")
public class CommentController {

  private final ICommentService commentService;


  @PostMapping(value = "/{idPost}")
  public ResponseEntity<CommentDto> addComment(@RequestBody CommentDto commentDto, @PathVariable long idPost) {
    ResponseEntity<CommentDto> responseEntity = new ResponseEntity<>(HttpStatus.BAD_REQUEST);
    if (commentDto != null) {
      responseEntity = new ResponseEntity<>(commentService.addComment(commentDto, idPost), HttpStatus.OK);
    }
    return responseEntity;
  }

  @GetMapping()
  public List<CommentDto> getAllComments() {
    return commentService.getAllComments();
  }

  @DeleteMapping(value = "/{id}")
  public ResponseEntity<Void> removeComment(@PathVariable Long id) throws CommentNotFoundException {
    commentService.deleteCommentById(id);
    return new ResponseEntity<>(HttpStatus.OK);
  }

  @PostMapping(value = "/reaction/{commentId}")
  public CommentDto saveReaction(@RequestBody CommentReactionDto commentReactionDto, @PathVariable Long commentId) {
    return commentService.saveReaction(commentReactionDto, commentId);
  }

  @DeleteMapping(value = "/reaction/{commentId}")
  public CommentDto deleteReaction(@RequestBody CommentReactionDto commentReactionDto, @PathVariable Long commentId)
      throws CommentNotFoundException {
    return commentService.deleteReaction(commentReactionDto, commentId);
  }

  @GetMapping(value = "/{postId}")
  public List<CommentDto> getCommentsByPostId(@PathVariable Long postId) {
    return commentService.findByPostId(postId);
  }
}