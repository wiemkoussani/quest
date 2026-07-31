package com.africinvest.erp.repository.accessRights.specifications;

import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.forum.Post;
import com.africinvest.erp.domain.fund.DynamicFundTeam;
import com.africinvest.erp.domain.workflow.TeamMemberInstance;
import com.africinvest.erp.enumerations.PostVisibilityEnum;
import jakarta.persistence.criteria.*;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class AccessRightsPostSpecification implements Specification<Post> {

  private Long userId;

  @Override
  public Predicate toPredicate(Root<Post> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
    return toCustomPredicate(root, query, criteriaBuilder);
  }

  private Predicate toCustomPredicate(Root<Post> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    List<Predicate> predicateList = new ArrayList<>();
    predicateList.add(getPublicPredicate(root, query, builder));
    predicateList.add(getOwnerPredicate(root, query, builder));
    predicateList.add(getTeamPredicate(root, query, builder));
    return builder.or(predicateList.toArray(new Predicate[predicateList.size()]));
  }

  Predicate getPublicPredicate(Root<Post> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Predicate publicPredicate = builder.equal(root.get("visibility"), PostVisibilityEnum.PUBLIC);
    return publicPredicate;
  }

  Predicate getOwnerPredicate(Root<Post> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Path<Post> ownerId = root.get("author").get("id");
    Predicate ownerPredicate = builder.and(builder.equal(ownerId, userId));
    return ownerPredicate;
  }

  Predicate getTeamPredicate(Root<Post> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> dynamicFundTeamSubquery = getDynamicFundTeamSubquery(root, query, builder);

    Subquery<Long> dynamicDealTeamSubquery = getDynamicDealTeamSubquery(root, query, builder);

    Subquery<Long> teamMemberInstanceSubquery = query.subquery(Long.class);
    Root<TeamMemberInstance> teamMemberInstanceRoot = teamMemberInstanceSubquery.from(TeamMemberInstance.class);

    teamMemberInstanceSubquery.select(teamMemberInstanceRoot.get("concreteUser").get("id"))
        .where(builder.and(
            builder.or(
                teamMemberInstanceRoot.get("dynamicDealTeam").get("id").in(dynamicDealTeamSubquery),
                teamMemberInstanceRoot.get("dynamicFundTeam").get("id").in(dynamicFundTeamSubquery)
            ),
            builder.equal(teamMemberInstanceRoot.get("active"), true),
            builder.equal(teamMemberInstanceRoot.get("concreteUser").get("id"), userId)
        ));

    Predicate teamPredicate = builder.and(
        builder.exists(teamMemberInstanceSubquery),
        builder.equal(root.get("visibility"), PostVisibilityEnum.TEAM)
    );

    return builder.or(teamPredicate);
  }

  private Subquery<Long> getDynamicFundTeamSubquery(Root<Post> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> dynamicFundTeamSubquery = query.subquery(Long.class);
    Root<DynamicFundTeam> dynamicFundTeamRoot = dynamicFundTeamSubquery.from(DynamicFundTeam.class);

    return dynamicFundTeamSubquery
        .select(dynamicFundTeamRoot.get("id"))
        .where(builder.and(
            builder.isNotNull(root.get("entitySummary").get("id")),
            builder.equal(dynamicFundTeamRoot.get("fund").get("id"), root.get("entitySummary").get("id"))
        ));
  }

  private Subquery<Long> getDynamicDealTeamSubquery(Root<Post> root, AbstractQuery<?> query, CriteriaBuilder builder) {
    Subquery<Long> dynamicDealTeamSubquery = query.subquery(Long.class);
    Root<DynamicDealTeam> dynamicDealTeamRoot = dynamicDealTeamSubquery.from(DynamicDealTeam.class);

    return dynamicDealTeamSubquery
        .select(dynamicDealTeamRoot.get("id"))
        .where(builder.and(
            builder.isNotNull(root.get("deal").get("id")),
            builder.equal(dynamicDealTeamRoot.get("deal").get("id"), root.get("deal").get("id"))
        ));
  }
}
