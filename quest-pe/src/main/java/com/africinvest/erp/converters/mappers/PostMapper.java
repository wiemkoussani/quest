package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.dto.forum.PostDto;
import com.africinvest.erp.agentic.model.deal.PostModelDTO;
import com.africinvest.erp.enumerations.FileImageExtensionEnum;
import com.africinvest.erp.enumerations.FileTypeEnum;
import com.africinvest.erp.enumerations.FileVideoExtensionEnum;
import java.util.Date;
import java.util.List;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.EnumUtils;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class, uses = {AIUserMapper.class, CommentMapper.class, CategoryMapper.class,
    DocumentMapper.class, AfricinvestEntityMapper.class})
public abstract class PostMapper {

  @Autowired
  public DocumentMapper documentMapper;

  @Mapping(source = "deal.name", target = "dealName")
  @Mapping(source = "deal.id", target = "dealId")
  @Mapping(source = "entitySummary", target = "fund")
  @Mapping(target = "dateTimeCreation", source = "publicationDate")
  @Mapping(target = "currentUserFollowing", constant = "false")
  public abstract PostDto postToPostDto(Post post);

  @Mapping(target = "publicationDate", source = "dateTimeCreation")
  public abstract Post postDtoToPost(PostDto postDto);

  @AfterMapping
  public void completeToPostDtoToPost(@MappingTarget Post post, PostDto postDto) {
    if (postDto.getId() == null) {
      if (postDto.getDateTimeCreation() == null) {
        post.setPublicationDate(new Date());
      }
      if (postDto.getLastComment() == null) {
        post.setLastComment(null);
      }
    }
    if (postDto.getFileType() == null && postDto.getDocument() != null) {
      post.setFileType(this.getDocumentType(documentMapper.documentDtoToDocument(postDto.getDocument())));
    }
  }

  public FileTypeEnum getDocumentType(Document document) {
    if (EnumUtils.isValidEnum(FileImageExtensionEnum.class, FilenameUtils.getExtension(document.getName()).toUpperCase())) {
      return FileTypeEnum.IMAGE;
    } else if (EnumUtils.isValidEnum(FileVideoExtensionEnum.class, FilenameUtils.getExtension(document.getName()).toUpperCase())) {
      return FileTypeEnum.VIDEO;
    } else {
      return FileTypeEnum.OTHER;
    }
  }
  @Named("postListToPostDtoList")
  @Mapping(source = "deal.name", target = "dealName")
  @Mapping(source = "deal.id", target = "dealId")
  @Mapping(source = "entitySummary", target = "fund")
  public abstract List<PostDto> postListToPostDtoList(List<Post> postList);
  public abstract List<Post> postDtoListToPostList(List<PostDto> postDtoList);

  public abstract PostModelDTO postToPostModelDto(Post post);

  public abstract List<PostModelDTO> postListToPostModelDtoList(List<Post> postList);

  @Named("copyPost")
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "comments", ignore = true)
  @Mapping(target = "document", ignore = true)
  @Mapping(target = "lastComment", ignore = true)
  @Mapping(target = "deal", ignore = true)
  public abstract Post copyPost(Post post);

}
