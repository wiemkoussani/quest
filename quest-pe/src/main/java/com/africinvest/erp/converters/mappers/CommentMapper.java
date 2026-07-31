package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.converters.mappers.services.CommonMapperService;
import com.africinvest.erp.domain.forum.Comment;
import com.africinvest.erp.domain.forum.CommentReaction;
import com.africinvest.erp.dto.forum.CommentDto;
import com.africinvest.erp.dto.forum.CommentReactionDto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, MessageDocumentMapper.class, CommonMapperService.class})

public interface CommentMapper {

  @Mapping(target = "dateTimeCreation", source = "dateTimeCreation", qualifiedByName = "convertDateToTimestamp")
  CommentDto commentToCommentDto(Comment comment);

  @Mapping(target = "dateTimeCreation", source = "dateTimeCreation", qualifiedByName = "convertTimestampToDate")
  Comment commentDtoToComment(CommentDto commentDto);


  CommentReaction commentReactionDtoToCommentReaction(CommentReactionDto dto);


  CommentReactionDto commentReactionToCommentReactionDto(CommentReaction reaction);


  List<CommentReaction> commentReactionDtoListToCommentReactionList(
      List<CommentReactionDto> reactions);


  List<CommentReactionDto> commentReactionListToCommentReactionDtoList(
      List<CommentReaction> reactions);


  List<CommentDto> commentListToCommentDtoList(List<Comment> comments);


  List<Comment> commentDtoListToCommentList(List<CommentDto> dtos);

  @Named("copyComment")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "replies", ignore = true)
  @Mapping(target = "post", ignore = true)
  @Mapping(target = "reactions", source = "reactions", qualifiedByName = "copyCommentReaction")
  @Mapping(target = "documents", source = "documents", qualifiedByName = "copyMessageDocument")
  Comment copyComment(Comment comment);

  @Named("copyCommentReaction")
  CommentReaction copyCommentReaction(CommentReaction commentReaction);

}
