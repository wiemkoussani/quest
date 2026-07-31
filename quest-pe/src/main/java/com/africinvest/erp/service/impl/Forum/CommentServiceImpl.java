package com.africinvest.erp.service.impl.Forum;

import com.africinvest.erp.beans.SessionBean;
import com.africinvest.erp.converters.mappers.AIUserMapper;
import com.africinvest.erp.converters.mappers.CommentMapper;
import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.forum.CommentReaction;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.dto.forum.CommentDto;
import com.africinvest.erp.dto.forum.CommentReactionDto;
import com.africinvest.erp.exception.CommentNotFoundException;
import com.africinvest.erp.repository.forum.CommentRepository;
import com.africinvest.erp.repository.forum.PostRepository;
import com.africinvest.erp.service.document.IDocumentService;
import com.africinvest.erp.service.forum.ICommentService;
import com.africinvest.erp.service.notification.INotificationService;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements ICommentService {

  public static final int SECOND_LAST_COMMENT_POSITION = 2;
  private final CommentRepository commentRepository;

  private final PostRepository postRepository;

  private final INotificationService notificationService;

  private final AIUserMapper aiUserMapper;

  private final CommentMapper commentMapper;

  private final SessionBean sessionBean;

  private final IDocumentService documentService;

  @Override
  public List<CommentDto> getAllComments() {
    List<Comment> comments = findAll();
    return commentMapper.commentListToCommentDtoList(comments);
  }

  private List<Comment> findAll() {
    return commentRepository.findAll();
  }

  @Override
  public CommentDto addComment(CommentDto commentDto, Long idPost) {
    Post post = findPostById(idPost);
    setCommentDate(commentDto);
    setCommentRepliesDate(commentDto);
    Comment savedComment = saveComment(commentDto);
    documentService.removeStagingTagFromMessageDocuments(savedComment.getDocuments());
    updateOrCreateComment(savedComment, commentDto.getId() == null, idPost);
    post.setLastComment(savedComment);
    Set<AIUser> notificationReceivers = new HashSet<>();
    if (post.getFollowers() != null && !post.getFollowers().isEmpty()) {
      notificationReceivers.addAll(post.getFollowers());
    }
    this.removeCurrentUserFromNotificationReceivers(notificationReceivers);
    notificationService.sendCommentNotification(notificationReceivers, savedComment, "NewCommentForum",
        "New comment received related to form post : \"" + post.getTitle() + "\"");
    Set<AIUser> convertedMentionedUsers = aiUserMapper.aiUserDtoListToAIUserList(
        commentDto.getSelectedMentionUser().stream().toList()).stream().collect(Collectors.toSet());
    notificationService.sendCommentNotification(convertedMentionedUsers, savedComment, "NewUserMentionForum",
        "New Mention Received");
    return commentMapper.commentToCommentDto(savedComment);
  }

  private Set<AIUser> removeCurrentUserFromNotificationReceivers(Set<AIUser> notificationReceivers) {
    AIUser currentUser = sessionBean.getUser();
    notificationReceivers.removeIf(user -> user.getId().equals(currentUser.getId()));
    return notificationReceivers;
  }

  private void setCommentDate(CommentDto commentDto) {
    if (commentDto.getDateTimeCreation() == null) {
      commentDto.setDateTimeCreation(new Date().getTime());
    }
  }

  private void setCommentRepliesDate(CommentDto commentDto) {
    if (commentDto.getReplies() != null) {
      commentDto.getReplies().forEach(comment -> {
        if (comment.getDateTimeCreation() == null) {
          comment.setDateTimeCreation(new Date().getTime());
        }
      });
    }
  }

  private void updateOrCreateComment(Comment savedComment, boolean isNewComment, Long idPost) {
    Post post = findPostById(idPost);
    if (isNewComment) {
      post.getComments().add(savedComment);
    } else {
      int postIndex = post.getComments().indexOf(savedComment);
      if (postIndex != -1) {
        Comment existingComment = post.getComments().get(postIndex);
        existingComment.setSelectedMentionUser(savedComment.getSelectedMentionUser());
        existingComment.setContent(savedComment.getContent());
        existingComment.setDocuments(savedComment.getDocuments());
        existingComment.setDateTimeCreation(new Date());
      }
    }
  }

  private Comment saveComment(CommentDto commentDto) {
    Comment comment = commentMapper.commentDtoToComment(commentDto);
    saveCommentReplies(comment);
    return commentRepository.save(comment);
  }

  private void saveCommentReplies(Comment comment) {
    if (comment.getReplies() != null) {
      List<Comment> replies = comment.getReplies().stream()
          .map(commentRepository::save)
          .collect(Collectors.toList());
      comment.setReplies(replies);
    }
  }

  @Override
  public void deleteCommentById(Long id) throws CommentNotFoundException {
    Comment comment = findCommentById(id);
    if (comment != null) {
      Comment repliedToComment = this.commentRepository.findByRepliesContains(comment);
      if (repliedToComment != null) {
        List<Comment> comments = repliedToComment.getReplies();
        if (comments != null) {
          comments.remove(comment);
          repliedToComment.setReplies(comments);
          this.commentRepository.save(repliedToComment);
        }
      }
      Post post = this.postRepository.findByCommentsContains(comment);
      if (post != null && post.getLastComment().getId().equals(id)) {
        post.setLastComment(findSecondLastCommentFromPost(post));
        this.postRepository.save(post);
        this.commentRepository.deleteById(id);
      }
    } else {
      throw new CommentNotFoundException("Comment " + id + " is not found");
    }
  }

  @Override
  public CommentDto saveReaction(CommentReactionDto commentReactionDto, Long commentId) {
    Comment comment = findCommentById(commentId);
    Optional<CommentReaction> existingReaction = findUserReactionOnComment(comment,
        commentReactionDto.getUser().getId());
    updateOrCreateCommentReaction(existingReaction, commentReactionDto, comment);
    return commentMapper.commentToCommentDto(comment);
  }

  @Override
  public CommentDto deleteReaction(CommentReactionDto commentReactionDto, Long commentId) throws CommentNotFoundException {
    Comment comment = findCommentById(commentId);
    if (comment != null) {
      comment.getReactions().removeIf(reaction -> reaction.getUser().getId().equals(commentReactionDto.getUser().getId()));
      comment = commentRepository.save(comment);
      return commentMapper.commentToCommentDto(comment);
    } else {
      throw new CommentNotFoundException("Comment " + commentId + " is not found");
    }
  }

  private void updateOrCreateCommentReaction(Optional<CommentReaction> existingReaction,
      CommentReactionDto commentReactionDto, Comment comment) {
    existingReaction.ifPresentOrElse(
        reaction -> {
          reaction.setReaction(commentReactionDto.getReaction());
          reaction.setReactionDate(new Date());
        },
        () -> comment.getReactions().add(
            new CommentReaction(
                aiUserMapper.aiUserDtoToSimpleAIUser(commentReactionDto.getUser()),
                commentReactionDto.getReaction(),
                new Date()
            )
        )
    );
  }

  private Optional<CommentReaction> findUserReactionOnComment(Comment comment, Long userId) {
    return comment.getReactions().stream()
        .filter(reaction -> reaction.getUser().getId().equals(userId))
        .findFirst();
  }

  @Override
  public List<CommentDto> findByPostId(Long postId) {
    Post post = findPostById(postId);
    return post.getComments().stream().map(comment -> commentMapper.commentToCommentDto(comment))
        .toList();
  }

  private Post findPostById(Long id) {
    return postRepository.findById(id).orElse(null);
  }

  private Comment findCommentById(Long id) {
    return commentRepository.findById(id).orElse(null);
  }

  private Comment findSecondLastCommentFromPost(Post post) {
    List<Comment> comments = post.getComments();
    if (comments.size() > 1) {
      sortCommentsByDateTimeCreation(comments);
      return comments.get(comments.size() - SECOND_LAST_COMMENT_POSITION);
    } else {
      return null;
    }
  }

  private void sortCommentsByDateTimeCreation(List<Comment> comments) {
    comments.sort(Comparator.comparing(Comment::getDateTimeCreation));
  }
}
