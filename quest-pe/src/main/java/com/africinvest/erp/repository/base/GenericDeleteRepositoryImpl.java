package com.africinvest.erp.repository.base;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

@Transactional
public class GenericDeleteRepositoryImpl<T, ID extends Serializable>
        extends SimpleJpaRepository<T, ID>
        implements GenericDeleteRepository<T, ID> {

    private final EntityManager em;
    private final Class<T> domainClass;

    public GenericDeleteRepositoryImpl(JpaEntityInformation<T, ?> info, EntityManager em) {
        super(info, em);
        this.em = em;
        this.domainClass = info.getJavaType();
    }

    // Resolves a dotted path ("committee.deal.id") into a Criteria Path.
    @SuppressWarnings("unchecked")
    private static <X> Path<X> path(Root<?> root, String dotted) {
        Path<?> p = root;
        for (String segment : dotted.split("\\.")) {
            p = p.get(segment);
        }
        return (Path<X>) p;
    }

    @Override
    public int deleteWhereEquals(String fieldPath, Object value) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaDelete<T> cd = cb.createCriteriaDelete(domainClass);
        Root<T> root = cd.from(domainClass);
        cd.where(cb.equal(path(root, fieldPath), value));
        int affected = em.createQuery(cd).executeUpdate();
        em.clear();
        return affected;
    }

    @Override
    public int deleteWhereIn(String fieldPath, Collection<?> values) {
        if (values == null || values.isEmpty()) {
            return 0;
        }
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaDelete<T> cd = cb.createCriteriaDelete(domainClass);
        Root<T> root = cd.from(domainClass);
        cd.where(path(root, fieldPath).in(values));
        int affected = em.createQuery(cd).executeUpdate();
        em.clear();
        return affected;
    }

    private <Y> void setNull(CriteriaUpdate<T> cu, CriteriaBuilder cb, Path<Y> fieldPath) {
        cu.set(fieldPath, cb.nullLiteral(fieldPath.getJavaType()));
    }

    @Override
    public int nullifyWhereFkEquals(String fieldPath, Object fkId) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaUpdate<T> cu = cb.createCriteriaUpdate(domainClass);
        Root<T> root = cu.from(domainClass);

        Path<Object> fkPath = path(root, fieldPath);

        setNull(cu, cb, fkPath);
        cu.where(cb.equal(fkPath.get("id"), fkId));

        int affected = em.createQuery(cu).executeUpdate();
        em.clear();
        return affected;
    }

    @Override
    public int nullifyWhereFkIn(String fieldPath, Collection<?> fkIds) {
        if (fkIds == null || fkIds.isEmpty()) {
            return 0;
        }

        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaUpdate<T> cu = cb.createCriteriaUpdate(domainClass);
        Root<T> root = cu.from(domainClass);

        Path<Object> fkPath = path(root, fieldPath);

        setNull(cu, cb, fkPath);
        cu.where(fkPath.get("id").in(fkIds));

        int affected = em.createQuery(cu).executeUpdate();
        em.clear();
        return affected;
    }

    @Override
    public <R> List<R> selectWhereEquals(String selectPath, Class<R> resultType,
                                         String fieldPath, Object value) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<R> cq = cb.createQuery(resultType);
        Root<T> root = cq.from(domainClass);
        cq.select(path(root, selectPath).as(resultType))
                .where(cb.equal(path(root, fieldPath), value))
                .distinct(true);
        return em.createQuery(cq).getResultList();
    }

    @Override
    public <R> List<R> selectWhereIn(String selectPath, Class<R> resultType,
                                     String fieldPath, Collection<?> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<R> cq = cb.createQuery(resultType);
        Root<T> root = cq.from(domainClass);
        cq.select(path(root, selectPath).as(resultType))
                .where(path(root, fieldPath).in(values))
                .distinct(true);
        return em.createQuery(cq).getResultList();
    }
}
