package com.africinvest.erp.service.forum;

import com.africinvest.erp.dto.forum.CommentDto;
import com.africinvest.erp.dto.forum.CommentReactionDto;
import com.africinvest.erp.exception.CommentNotFoundException;
import java.util.List;

public interface ICommentService {

  List<CommentDto> getAllComments();

  CommentDto addComment(CommentDto commentDto, Long idPost);

  void deleteCommentById(Long id) throws CommentNotFoundException;

  CommentDto saveReaction(CommentReactionDto commentReactionDto, Long commentId);

  CommentDto deleteReaction(CommentReactionDto commentReactionDto, Long commentId) throws CommentNotFoundException;

  List<CommentDto> findByPostId(Long postId);
}
