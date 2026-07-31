package com.africinvest.erp.repository.mailing;

import com.africinvest.erp.domain.deliverable.Template;
import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MailTemplateRepository extends JpaRepository<MailTemplate,Long> {

    List<MailTemplate> findMailTemplateByIsGalleryFalseAndAndRelatedTo(MailingTemplateRelatedToEnum relatedTo);
    List<MailTemplate> findMailTemplateByIsGalleryTrueAndAndRelatedTo(MailingTemplateRelatedToEnum relatedTo);
    MailTemplate findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum relatedTo, MailTemplateRelatedEventEnum relatedEvent);
}
