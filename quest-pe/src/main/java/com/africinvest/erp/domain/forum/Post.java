package com.africinvest.erp.domain.forum;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.FileTypeEnum;
import com.africinvest.erp.enumerations.PostVisibilityEnum;
import jakarta.persistence.*;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Data;

@Entity
@Data
public class Post {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column
  private String title;
  @Column(columnDefinition = "TEXT")
  private String content;
  @Column
  private Date publicationDate;
  @OneToOne
  private Comment lastComment;
  @ManyToOne
  private AIUser author;
  @OneToMany(targetEntity = Comment.class, cascade = CascadeType.REMOVE, orphanRemoval = true)
  private List<Comment> comments;
  @OneToOne
  private Document document;

  private FileTypeEnum fileType;

  @ManyToMany(targetEntity = AfricinvestEntitySummary.class)
  @JoinTable(name = "PostTags", joinColumns = @JoinColumn(name = "Post_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AFRICINVESTENTITYSUMMARY_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntitySummary> tags;

  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "PostFollowers", joinColumns = @JoinColumn(name = "Post_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private Set<AIUser> followers;

  @ManyToOne
  private Deal deal;

  @ManyToOne
  private AfricinvestEntitySummary entitySummary;

  @Column(nullable = false, columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private PostVisibilityEnum visibility;

}
