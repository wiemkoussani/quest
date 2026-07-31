package com.africinvest.erp.repository.document;

import com.africinvest.erp.domain.document.Document;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

public interface DocumentCleanUpRepository extends JpaRepository<Document, Long> {

  static final String REFERENCED_DOCUMENTS_QUERY =
      // Documents that themselves have a self-reference
      "SELECT DISTINCT d2.id AS docId FROM document d2"
          + " WHERE d2.company_id IS NOT NULL"
          + " OR d2.contact_id IS NOT NULL"
          + " OR d2.esgCompany_id IS NOT NULL"
          + " OR d2.affiliateCompany_id IS NOT NULL"
          + " OR d2.shareholdingCompany_id IS NOT NULL"
          + " OR d2.category_id IS NOT NULL"
          + " OR d2.deal_id IS NOT NULL"
          + " OR d2.kycContact_id IS NOT NULL"
          + " OR d2.africinvestEntity_id IS NOT NULL"
          + " OR d2.activity_id IS NOT NULL"
          + " OR d2.investor_id IS NOT NULL"
          + " OR d2.processArtifactInstanceVersion_id IS NOT NULL"
          + " UNION ALL "
//      -- External references from other tables
//      -- Document OneToMany"
          + "SELECT DISTINCT ds.document_id AS docId FROM document__related_to ds"
          + " UNION ALL "
          + "SELECT DISTINCT docd.versions_id AS docId FROM document__versions docd"
          + " UNION ALL "
          + "SELECT DISTINCT a.documents_id AS docId FROM activity__documents a"
          + " UNION ALL "
          + "SELECT DISTINCT b.documents_id AS docId FROM bank_account__documents b"
          + " UNION ALL "
          + "SELECT DISTINCT blog.document_id AS docId FROM BlogComment__documents blog"
          + " UNION ALL "
          + "SELECT DISTINCT cap.documents_id AS docId FROM capitalization__documents cap"
          + " UNION ALL "
          + "SELECT DISTINCT c.attachment_id AS docId FROM chat_entity__attachment c"
          + " UNION ALL "
          + "SELECT DISTINCT cd.documents_id AS docId FROM checklist_data__documents cd"
          + " UNION ALL "
          + "SELECT DISTINCT cf.attachement_id AS docId FROM committee_follow_up__attachement cf"
          + " UNION ALL "
          + "SELECT DISTINCT cm.documents_id AS docId FROM committee_meeting__documents cm"
          + " UNION ALL "
          + "SELECT DISTINCT compD.legalFiles_id AS docId FROM company__legal_files compD"
          + " UNION ALL "
          + "SELECT DISTINCT cc.documents_id AS docId FROM compliance_check_list__documents cc"
          + " UNION ALL "
          + "SELECT DISTINCT ce.attachment_id AS docId FROM contact_email__attachment ce"
          + " UNION ALL "
          + "SELECT DISTINCT dd.documents_id AS docId FROM deal__documents dd"
          + " UNION ALL "
          + "SELECT DISTINCT dcl.documents_id AS docId FROM disbursement_check_list__documents dcl"
          + " UNION ALL "
          + "SELECT DISTINCT ep.documents_id AS docId FROM esg_action_plan__documents ep"
          + " UNION ALL "
          + "SELECT DISTINCT ed.documents_id AS docId FROM event__documents ed"
          + " UNION ALL "
          + "SELECT DISTINCT ec.documents_id AS docId FROM exit_check_list__documents ec"
          + " UNION ALL "
          + "SELECT DISTINCT et.documents_id AS docId FROM exit_term__documents et"
          + " UNION ALL "
          + "SELECT DISTINCT exp.bill_id AS docId FROM expense__bill exp"
          + " UNION ALL "
          + "SELECT DISTINCT edi.documents_id AS docId FROM extra_document_info__documents edi"
          + " UNION ALL "
          + "SELECT DISTINCT fd.documents_id AS docId FROM fees__documents fd"
          + " UNION ALL "
          + "SELECT DISTINCT fh.documents_id AS docId FROM fees_history__documents fh"
          + " UNION ALL "
          + "SELECT DISTINCT fe.documents_id AS docId FROM fiche_esg__documents fe"
          + " UNION ALL "
          + "SELECT DISTINCT fsd.documents_id AS docId FROM financial__documents fsd"
          + " UNION ALL "
          + "SELECT DISTINCT fs.documents_id AS docId FROM financial_spv__documents fs"
          + " UNION ALL "
          + "SELECT DISTINCT fu.documents_id AS docId FROM follow_up__documents fu"
          + " UNION ALL "
          + "SELECT DISTINCT fti.documents_id AS docId FROM fti_grant__documents fti"
          + " UNION ALL "
          + "SELECT DISTINCT fc.documents_id AS docId FROM FundCashflow_Document fc"
          + " UNION ALL "
          + "SELECT DISTINCT fm.documents_id AS docId FROM fund_meeting__documents fm"
          + " UNION ALL "
          + "SELECT DISTINCT inst.documents_id AS docId FROM instrument_info__documents inst"
          + " UNION ALL "
          + "SELECT DISTINCT inv.documents_id AS docId FROM investor__documents inv"
          + " UNION ALL "
          + "SELECT DISTINCT kyc.documents_id AS docId FROM kyc_investor__documents kyc"
          + " UNION ALL "
          + "SELECT DISTINCT mtd.documents_id AS docId FROM manual_task__documents mtd"
          + " UNION ALL "
          + "SELECT DISTINCT md.document_id AS docId FROM message__documents md"
          + " UNION ALL "
          + "SELECT DISTINCT mis.justifications_id AS docId FROM mission__justifications mis"
          + " UNION ALL "
          + "SELECT DISTINCT misa.attachments_id AS docId FROM mission_advance__attachments misa"
          + " UNION ALL "
          + "SELECT DISTINCT misr.justifications_id AS docId FROM mission_request__justifications misr"
          + " UNION ALL "
          + "SELECT DISTINCT paiv.documentList_id AS docId FROM process_artifact_instance_version__document_list paiv"
          + " UNION ALL "
          + "SELECT DISTINCT ror.bills_id AS docId FROM real_other_reservation__bills ror"
          + " UNION ALL "
          + "SELECT DISTINCT rtr.bills_id AS docId FROM real_transport_reservation__bills rtr"
          + " UNION ALL "
          + "SELECT DISTINCT sh.documents_id AS docId FROM shareholding__documents sh"
          + " UNION ALL "
          + "SELECT DISTINCT shs.documents_id AS docId FROM shareholding_spv__documents shs"
          + " UNION ALL "
          + "SELECT DISTINCT sc.documents_id AS docId FROM siging_check_list__documents sc"
          + " UNION ALL "
          + "SELECT DISTINCT sd.documents_id AS docId FROM spv__documents sd"
          + " UNION ALL "
          + "SELECT DISTINCT tac.legalFiles_id AS docId FROM task_form_company_fields__legal_files tac"
          + " UNION ALL "
          + "SELECT DISTINCT tad.documents_id AS docId FROM task_form_deal_fields__documents tad"
          + " UNION ALL "
          + "SELECT DISTINCT fcw.workings_id AS docId FROM FundCashflow_Workings fcw"
          + " UNION ALL "
          + "SELECT DISTINCT ma.attachment_id AS docId FROM meeting_attachment ma"
          + " UNION ALL "
//          -- Document OneToOne
          + "SELECT DISTINCT conv.image_id AS docId FROM conversation conv"
          + " UNION ALL "
          + "SELECT DISTINCT it.template_id AS docId FROM import_task it"
          + " UNION ALL "
          + "SELECT DISTINCT it.file_id AS docId FROM import_task it"
          + " UNION ALL "
          + "SELECT DISTINCT comp.companyLogo_id AS docId FROM company comp"
          + " UNION ALL "
          + "SELECT DISTINCT ct.profilePicture_id AS docId FROM contact ct"
          + " UNION ALL "
          + "SELECT DISTINCT ct.businessCard_id AS docId FROM contact ct"
          + " UNION ALL "
          + "SELECT DISTINCT compop.companyLogo_id AS docId FROM company_opportunity compop"
          + " UNION ALL "
          + "SELECT DISTINCT mti.document_id AS docId FROM metric_template_instance mti"
          + " UNION ALL "
          + "SELECT DISTINCT post.document_id AS docId FROM post"
          + " UNION ALL "
          + "SELECT DISTINCT fund.fundLogo_id AS docId FROM fund"
          + " UNION ALL "
          + "SELECT DISTINCT docv.document_id AS docId FROM document_validation docv"
          + " UNION ALL "
          + "SELECT DISTINCT unr.grantOrderDocument_id AS docId FROM unlock_request_history unr"
          + " UNION ALL "
          + "SELECT DISTINCT mt.relatedDocument_id AS docId FROM manual_task mt"
          + " UNION ALL "
          + "SELECT DISTINCT ut.relatedDocument_id AS docId FROM update_task ut"
          + " UNION ALL "
          + "SELECT DISTINCT au.image_id AS docId FROM ai_users au"
          + " UNION ALL "
          + "SELECT DISTINCT ip.image_id AS docId FROM investor_portal_user ip"
          + " UNION ALL "
          + "SELECT DISTINCT tfcf.logo_id AS docId FROM task_form_company_fields tfcf"
          + " UNION ALL "
          + "SELECT DISTINCT aic.document_id AS docId FROM ai_conversation aic"
          + " UNION ALL "
          + "SELECT DISTINCT docver.document_id AS docId FROM document__versions docver";


  @NativeQuery("SELECT * FROM document d WHERE d.path IS NOT NULL AND d.data IS NULL AND d.id IN (" + REFERENCED_DOCUMENTS_QUERY
      + ")")
  List<Document> findEmptyDataPathReferencedDocuments();

  @Modifying
  @Transactional
  @NativeQuery("DELETE dai, dbai, dedm, dr FROM document d " +
      "LEFT JOIN document__authorized_users dai ON dai.document_id = d.id " +
      "LEFT JOIN Document_blackListUsers dbai ON dbai.document_id = d.id " +
      "LEFT JOIN document__categories dedm ON dedm.document_id = d.id " +
      "LEFT JOIN document__authorized_roles dr ON dr.document_id = d.id " +
      "LEFT JOIN (" + REFERENCED_DOCUMENTS_QUERY + ") sub ON d.id = sub.docId " +
      "WHERE sub.docId IS NULL")
  void deleteChildReferencesForOrphanDocuments();

  @Modifying
  @Transactional
  @NativeQuery("DELETE d FROM document d LEFT JOIN (" + REFERENCED_DOCUMENTS_QUERY + ") sub ON d.id = sub.docId "
      + "WHERE sub.docId IS NULL")
  void deleteOrphanDocuments();

  @Modifying
  @Transactional
  @NativeQuery("UPDATE document d JOIN (" + REFERENCED_DOCUMENTS_QUERY + ") sub ON d.id = sub.docId SET d.staging = false " +
      "WHERE (d.staging IS NULL OR d.staging = true)")
  void updateReferencedDocumentsStaging();

  @Modifying
  @Transactional
  @Query(value = "DELETE FROM Document d WHERE d.staging IS NULL OR d.staging = true")
  void deleteAllByStagingTrue();
}
