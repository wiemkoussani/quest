package com.africinvest.erp.beans;

import org.hibernate.engine.spi.PersistenceContext;
import org.hibernate.engine.spi.SessionImplementor;
import org.springframework.data.jpa.repository.JpaContext;
import org.springframework.stereotype.Component;

@Component
public final class JpaHibernateUtil {

  private static JpaContext jpaContext;

  JpaHibernateUtil(JpaContext jpaContext) {
    JpaHibernateUtil.jpaContext = jpaContext;
  }

  public static <Type> Type unproxy(Type proxied, Class<Type> type) {
    PersistenceContext persistenceContext =
        jpaContext
            .getEntityManagerByManagedType(type)
            .unwrap(SessionImplementor.class)
            .getPersistenceContext();
    Type unproxied = (Type) persistenceContext.unproxyAndReassociate(proxied);
    return unproxied;
  }

}
