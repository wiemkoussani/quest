package com.africinvest.migration.partitions.bloc77;

import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class V1_371_0__CreateNotificationMailTemplates extends BaseJavaMigration {

  private final MailTemplateRepository mailTemplateRepository = SpringUtility.getBean(MailTemplateRepository.class);
  private final MailingMergeTagsRepository mailingMergeTagsRepository = SpringUtility.getBean(MailingMergeTagsRepository.class);
  private final String RESET_PASSWORD_TEMPLATE_JSON = """
      {"counters":{"u_column":2,"u_row":2,"u_content_text":6},"body":{"id":"password-reset-template","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_4","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Hi,</h3>"}},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_5","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">We got a request to reset the password for username <strong>{{username}}</strong>.<br />This link will allow you do that : <a href=\\"{{resetPasswordUrl}}\\" style=\\"color: #0000ee;\\">{{resetPasswordUrl}}</a></p>"}},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">If you ignore this message, your password won't be changed.<br />Regards,</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"#FFFFFF","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
      """;
  private final String RESET_PASSWORD_TEMPLATE_HTML = """
      <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
      <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
      <head>
      <!--[if gte mso 9]>
      <xml>
        <o:OfficeDocumentSettings>
          <o:AllowPNG/>
          <o:PixelsPerInch>96</o:PixelsPerInch>
        </o:OfficeDocumentSettings>
      </xml>
      <![endif]-->
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <meta name="x-apple-disable-message-reformatting">
        <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
        <title></title>
       \s
          <style type="text/css">
           \s
            @media only screen and (min-width: 520px) {
              .u-row {
                width: 500px !important;
              }
      
              .u-row .u-col {
                vertical-align: top;
              }
      
             \s
                  .u-row .u-col-100 {
                    width: 500px !important;
                  }
               \s
            }
      
            @media only screen and (max-width: 520px) {
              .u-row-container {
                max-width: 100% !important;
                padding-left: 0px !important;
                padding-right: 0px !important;
              }
      
              .u-row {
                width: 100% !important;
              }
      
              .u-row .u-col {
                display: block !important;
                width: 100% !important;
                min-width: 320px !important;
                max-width: 100% !important;
              }
      
              .u-row .u-col > div {
                margin: 0 auto;
              }
      
      
      }
         \s
      body {
        margin: 0;
        padding: 0;
      }
      
      table,
      tr,
      td {
        vertical-align: top;
        border-collapse: collapse;
      }
      
      p {
        margin: 0;
      }
      
      .ie-container table,
      .mso-container table {
        table-layout: fixed;
      }
      
      * {
        line-height: inherit;
      }
      
      a[x-apple-data-detectors='true'] {
        color: inherit !important;
        text-decoration: none !important;
      }
      
      
      
      table, td { color: #000000; } #u_body a { color: #0000ee; text-decoration: underline; }
          </style>
       \s
       \s
      
      </head>
      
      <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
        <!--[if IE]><div class="ie-container"><![endif]-->
        <!--[if mso]><div class="mso-container"><![endif]-->
        <table id="u_body" style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
        <tbody>
        <tr style="vertical-align: top">
          <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
          <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
         \s
       \s
       \s
      <div class="u-row-container" style="padding: 0px;background-color: #FFFFFF">
        <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
          <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: #FFFFFF;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
           \s
      <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
      <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
        <div style="height: 100%;width: 100% !important;">
        <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
       \s
      <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
        <tbody>
          <tr>
            <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
             \s
        <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
          <h3>Hi,</h3>
        </div>
      
            </td>
          </tr>
        </tbody>
      </table>
      
      <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
        <tbody>
          <tr>
            <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
             \s
        <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
          <p style="line-height: 140%;">We got a request to reset the password for username <strong>{{username}}</strong>.<br />This link will allow you do that : <a href="{{resetPasswordUrl}}" style="color: #0000ee;">{{resetPasswordUrl}}</a></p>
        </div>
      
            </td>
          </tr>
        </tbody>
      </table>
      
      <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
        <tbody>
          <tr>
            <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
             \s
        <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
          <p style="line-height: 140%;">If you ignore this message, your password won't be changed.<br />Regards,</p>
        </div>
      
            </td>
          </tr>
        </tbody>
      </table>
      
        <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
        </div>
      </div>
      <!--[if (mso)|(IE)]></td><![endif]-->
            <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
          </div>
        </div>
        </div>
       \s
      
      
          <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
          </td>
        </tr>
        </tbody>
        </table>
        <!--[if mso]></div><![endif]-->
        <!--[if IE]></div><![endif]-->
      </body>
      
      </html>
      """;

  private final String RESET_PASSWORD_URL = "resetPasswordUrl";
  private final String APPLICATION_BASE_URL = "applicationBaseUrl";
  private final String PASSWORD = "password";
  private final String SLICE_NAME = "sliceName";

  @Override
  public void migrate(Context context) throws Exception {
    List<MailTemplate> createdMailTemplates = this.createNotificationsMailTemplates();
    List<MailTemplate> existingMailTemplates = this.getExistingMailTemplates();
    mailTemplateRepository.saveAll(this.getMailTemplatesToSave(existingMailTemplates, createdMailTemplates));
  }

  private List<MailTemplate> getExistingMailTemplates() {
    return mailTemplateRepository.findAll();
  }

  private List<MailTemplate> getMailTemplatesToSave(List<MailTemplate> existingMailTemplates, List<MailTemplate> createdMailTemplates) {
    return existingMailTemplates.isEmpty()
        ? createdMailTemplates
        : createdMailTemplates.stream()
        .filter(createdMailTemplate -> existingMailTemplates.stream()
            .noneMatch(existingMailTemplate ->
                existingMailTemplate.getRelatedTo().equals(createdMailTemplate.getRelatedTo()) &&
                    (existingMailTemplate.getRelatedEvent() == null
                        ? createdMailTemplate.getRelatedEvent() == null
                        : existingMailTemplate.getRelatedEvent().equals(createdMailTemplate.getRelatedEvent()))
            )
        )
        .toList();
  }


  private List<MailTemplate> createNotificationsMailTemplates() {
    List<MailTemplate> notificationMailTemplates = new ArrayList<>();
    notificationMailTemplates.add(this.createActivityMeetingMailTemplate());
    notificationMailTemplates.add(this.createCompanyMeetingMailTemplate());
    notificationMailTemplates.add(this.createAlertReminderMailTemplate());
    notificationMailTemplates.add(this.createContactEmailTemplate());
    notificationMailTemplates.add(this.createMessageTemplate());
    notificationMailTemplates.add(this.createDealCreationMailTemplate());
    notificationMailTemplates.add(this.createDealStatusChangedMailTemplate());
    notificationMailTemplates.add(this.createDefaultUserPwdMailTemplate());
    notificationMailTemplates.add(this.createFollowUpAlertMailTemplate());
    notificationMailTemplates.add(this.createFundRaisingEventMailTemplate());
    notificationMailTemplates.add(this.createGrantNotificationEmail());
    notificationMailTemplates.add(this.createGrantRejectedTaskNotificationMailTemplate());
    notificationMailTemplates.add(this.createGrantTaskNotification());
    notificationMailTemplates.add(this.createInvestorAccessTokenMailTemplate());
    notificationMailTemplates.add(this.createInvestorDefaultPwdMailTemplate());
    notificationMailTemplates.add(this.createMoreInfoAnswerMailTemplate());
    notificationMailTemplates.add(this.createMoreInfoRequestMailTemplate());
    notificationMailTemplates.add(this.createNewPasswordMailTemplate());
    notificationMailTemplates.add(this.createQuestAccessTokenMailTemplate());
    notificationMailTemplates.add(this.createReceivableReminderMailTemplate());
    notificationMailTemplates.add(this.createRequestRejectionMailTemplate());
    notificationMailTemplates.add(this.createRequestValidationMailTemplate());
    notificationMailTemplates.add(this.createERPResetPasswordURlMailTemplate());
    notificationMailTemplates.add(this.createCPResetPasswordURlMailTemplate());
    notificationMailTemplates.add(this.createIPResetPasswordURlMailTemplate());
    notificationMailTemplates.add(this.createStatusModificationRequestMailTemplate());
    notificationMailTemplates.add(this.createCompanyPortalDefaultPwd());
    notificationMailTemplates.add(this.createComplianceAlertMailTemplate());
    return notificationMailTemplates;

  }


  // Notification Mail Templates
  private MailTemplate createActivityMeetingMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.ActivityDto);
    return new MailTemplate("Activity Meeting Template", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":10},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_1","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Hi,</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_2","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>You have been invited to the following event:</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_3","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>{{event}}</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_4","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"When: {{startDate}}"},"hasDeprecatedFontControls":true},{"id":"u_content_6","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"- Subject: {{subject}}","condition":{"type":"if","expression":"$subject != '-'"}},"hasDeprecatedFontControls":true},{"id":"u_content_7","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"- Fund(s): {{fund}}","condition":{"type":"if","expression":"$funds != '-'"}},"hasDeprecatedFontControls":true},{"id":"u_content_8","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"- Related To: {{relatedTo}}","condition":{"type":"if","expression":"$relatedTo != '-'"}},"hasDeprecatedFontControls":true},{"id":"u_content_9","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Participants: {{participants}}"},"hasDeprecatedFontControls":true},{"id":"u_content_10","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Best regards;</p>"},"hasDeprecatedFontControls":true}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Hi,</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>You have been invited to the following event:</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>{{event}}</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            When: {{startDate}}
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            - Subject: {{subject}}
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            - Fund(s): {{fund}}
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            - Related To: {{relatedTo}}
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            Participants: {{participants}}
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Best regards;</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.ACTIVITY_MEETING, relatedMergeTags);
  }

  private MailTemplate createCompanyMeetingMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.MeetingDto);
    return new MailTemplate("Company Meeting Template", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":10},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_1","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Hi,</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_2","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>You have been invited to the following event:</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_3","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>{{event}}</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_4","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">When: {{startDate}}</p>"},"hasDeprecatedFontControls":true},{"id":"u_content_6","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Subject: {{subject}}</p>","condition":{"type":"if","expression":"$subject != '-'"}},"hasDeprecatedFontControls":true},{"id":"u_content_9","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Participants: {{participants}}</p>"},"hasDeprecatedFontControls":true},{"id":"u_content_10","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Best regards;</p>"},"hasDeprecatedFontControls":true}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Hi,</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>You have been invited to the following event:</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>{{event}}</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">When: {{startDate}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Subject: {{subject}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Participants: {{participants}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Best regards;</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.COMPANY_MEETING, relatedMergeTags);
  }


  private MailTemplate createERPResetPasswordURlMailTemplate() {
    List<String> erpResetPasswordURlTemplateRelatedTagsValues = List.of(RESET_PASSWORD_URL);
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(erpResetPasswordURlTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.AIUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("ERP Reset Password Url", RESET_PASSWORD_TEMPLATE_JSON, RESET_PASSWORD_TEMPLATE_HTML, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.ERP_RESET_PASSWORD_URL, relatedMergeTags);
  }

  private MailTemplate createCPResetPasswordURlMailTemplate() {
    List<String> cpResetPasswordURlTemplateRelatedTagsValues = List.of(RESET_PASSWORD_URL);
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(cpResetPasswordURlTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.CompanyPortalUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Company Portal Reset Password Url", RESET_PASSWORD_TEMPLATE_JSON, RESET_PASSWORD_TEMPLATE_HTML, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.COMPANY_PORTAL_RESET_PASSWORD_URL, relatedMergeTags);
  }

  private MailTemplate createIPResetPasswordURlMailTemplate() {
    List<String> ipResetPasswordURlTemplateRelatedTagsValues = List.of(RESET_PASSWORD_URL);
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(ipResetPasswordURlTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.InvestorPortalUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Investor Portal Reset Password Url", RESET_PASSWORD_TEMPLATE_JSON, RESET_PASSWORD_TEMPLATE_HTML, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.INVESTOR_PORTAL_RESET_PASSWORD_URL, relatedMergeTags);
  }


  private MailTemplate createCompanyPortalDefaultPwd() {
    List<String> companyPortalDefaultPwdTemplateRelatedTagsValues = Arrays.asList(PASSWORD, APPLICATION_BASE_URL);
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(companyPortalDefaultPwdTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.CompanyPortalUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Company Portal Default Password", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 1
          },
          "body": {
            "id": "s5XYZyQ3eJ",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [
                  1
                ],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "20px",
                          "fontSize": "15px",
                          "textAlign": "left",
                          "text": "<div style='width: 607px; text-align: left; border: 1px solid #f9f9f9; padding: 20px; background: #fdfdfd; color: #212121; margin: 0 auto;'><img src='{{applicationBaseUrl}}assets/img/africinvest_logo_black.png' alt='Company Logo'><br/><br/><br/><p>Dear <b>{{fullName}}</b>,</p><p>Welcome to Company Portal. You need to click on the following link to have access: <a href='{{applicationBaseUrl}}company-portal/auth-company/#/login'>{{applicationBaseUrl}}company-portal/auth-company/#/login</a></p><p>Warning: Temporary passwords are valid for a period of 90 days.<br></p><p>Username: <b>{{username}}</b><br>Temporary password: <b>{{password}}</b><br>As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.</p><p>Best regards,</p></div>"
                        },
                        "hasDeprecatedFontControls": true
                      }
                    ],
                    "values": {
                      "_meta": {
                        "htmlID": "u_column_1",
                        "htmlClassNames": "u_column"
                      }
                    }
                  }
                ],
                "values": {
                  "displayCondition": null,
                  "_meta": {
                    "htmlID": "u_row_1",
                    "htmlClassNames": "u_row"
                  }
                }
              }
            ],
            "values": {
              "_meta": {
                "htmlID": "u_body",
                "htmlClassNames": "u_body"
              }
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <meta http-equiv="X-UA-Compatible" content="IE=edge">
          <title>Welcome to Company Portal</title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #212121;
              font-size: 15px;
            }
            .container {
              width: 607px;
              text-align: left;
              border: 1px solid #f9f9f9;
              padding: 20px;
              background: #fdfdfd;
              margin: 0 auto;
            }
            a {
              color: #007bff;
              text-decoration: none;
            }
          </style>
        </head>
        
        <body>
          <div class="container">
            <img src="{{applicationBaseUrl}}assets/img/africinvest_logo_black.png" alt="Company Logo">
            <br/><br/><br/>
            <p>Dear <b>{{fullName}}</b>,</p>
            <p>
              Welcome to Company Portal. You need to click on the following link to have access:
              <a href="{{applicationBaseUrl}}company-portal/auth-company/#/login">{{applicationBaseUrl}}company-portal/auth-company/#/login</a>
            </p>
            <p>
              Warning: Temporary passwords are valid for a period of 90 days.<br>
            </p>
            <p>
              Username: <b>{{username}}</b><br>
              Temporary password: <b>{{password}}</b><br>
              As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.
            </p>
            <p>Best regards,</p>
          </div>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.COMPANY_PORTAL_DEFAULT_PWD, relatedMergeTags);
  }

  private MailTemplate createInvestorDefaultPwdMailTemplate() {
    List<String> investorDefaultPwdTemplateRelatedTagsValues = Arrays.asList(PASSWORD, APPLICATION_BASE_URL, "client");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(investorDefaultPwdTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.InvestorPortalUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Investor Default Password", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":6},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Dear <strong>{{fullName}}</strong>,</p>\\n<p style=\\"line-height: 140%;\\">Welcome to the {{client}} Investor Portal. You need to click on the following link to have access:</p>\\n<p style=\\"line-height: 140%;\\"><a href=\\"{{applicationBaseUrl}}portals/auth-investor/#/login\\">{{applicationBaseUrl}}v2/auth-investor/#/login</a></p>\\n<p style=\\"line-height: 140%;\\"><strong>Warning:</strong> Temporary passwords are valid for a period of 90 days</p>\\n<p style=\\"line-height: 140%;\\">Username: <strong>{{username}}</strong><br />Temporary password: <strong>{{password}}</strong></p>\\n<p style=\\"line-height: 140%;\\">As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.</p>\\n<p style=\\"line-height: 140%;\\">Best regards;</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } #u_body a { color: #0000ee; text-decoration: underline; }
            </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table id="u_body" style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Dear <strong>{{fullName}}</strong>,</p>
        <p style="line-height: 140%;">Welcome to the {{client}} Investor Portal. You need to click on the following link to have access:</p>
        <p style="line-height: 140%;"><a href="{{applicationBaseUrl}}portals/auth-investor/#/login">{{applicationBaseUrl}}v2/auth-investor/#/login</a></p>
        <p style="line-height: 140%;"><strong>Warning:</strong> Temporary passwords are valid for a period of 90 days</p>
        <p style="line-height: 140%;">Username: <strong>{{username}}</strong><br />Temporary password: <strong>{{password}}</strong></p>
        <p style="line-height: 140%;">As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.</p>
        <p style="line-height: 140%;">Best regards;</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.INVESTOR_DEFAULT_PWD, relatedMergeTags);
  }

  private MailTemplate createDefaultUserPwdMailTemplate() {
    List<String> defaultUserPwdTemplateRelatedTagsValues = Arrays.asList(PASSWORD, APPLICATION_BASE_URL, "client");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(defaultUserPwdTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.AIUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Default User Password", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":11},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Dear <b>{{fullName}}</b>,</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Welcome to the {{client}} Intranet. You need to click on the following link to have access: <a href='{{applicationBaseUrl}}/v2/auth/#/login'>{{applicationBaseUrl}}/v2/auth/#/login</a>"},"hasDeprecatedFontControls":true},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Warning: Temporary passwords are valid for a period of 90 days."},"hasDeprecatedFontControls":true},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Username: <b>{{username}}</b><br>Temporary password: <b>{{password}}</b>"},"hasDeprecatedFontControls":true},{"id":"01pAkbqMg1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_11","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.</p>","_languages":{}}},{"id":"u_content_5","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Best regards,"},"hasDeprecatedFontControls":true}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } #u_body a { color: #0000ee; text-decoration: underline; }
            </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table id="u_body" style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Dear <b>{{fullName}}</b>,</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            Welcome to the {{client}} Intranet. You need to click on the following link to have access: <a href='{{applicationBaseUrl}}/v2/auth/#/login'>{{applicationBaseUrl}}/v2/auth/#/login</a>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            Warning: Temporary passwords are valid for a period of 90 days.
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            Username: <b>{{username}}</b><br>Temporary password: <b>{{password}}</b>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            Best regards,
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.DEFAULT_USER_PASSWORD, relatedMergeTags);
  }


  private MailTemplate createNewPasswordMailTemplate() {
    List<String> newPasswordTemplateRelatedTagsValues = List.of(PASSWORD);
    List<MailingMergeTags> relatedMergeTags = this.getExtraParamsMergeTags(newPasswordTemplateRelatedTagsValues);

    return new MailTemplate("new Password", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 5
          },
          "body": {
            "id": "s2XUNGb2qX",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "15px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Hi,</p><p>Your password has been <b>reset successfully</b>.</p><p>Your new password is <b>{{password}}</b>.</p><p>Regards,</p>"
                        }
                      }
                    ]
                  }
                ]
              }
            ],
            "values": {
              "backgroundColor": "#F7F8F9",
              "fontFamily": {
                "label": "Arial",
                "value": "arial,helvetica,sans-serif"
              }
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml">
        <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <title></title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #000000;
            }
            table, tr, td {
              vertical-align: top;
              border-collapse: collapse;
            }
            p {
              margin: 0;
            }
          </style>
        </head>
        <body class="clean-body u_body">
          <table style="border-collapse: collapse; width: 100%; background-color: #F7F8F9;" cellpadding="0" cellspacing="0">
            <tbody>
              <tr>
                <td align="center">
                  <div class="u-row-container" style="padding: 20px;">
                    <div class="u-row" style="max-width: 600px; margin: 0 auto; background-color: #FFFFFF; padding: 20px; border: 1px solid #f9f9f9;">
                      <table role="presentation" width="100%">
                        <tr>
                          <td style="padding: 10px; font-size: 15px; color: #212121;">
                            <p>Hi,</p>
                            <p>Your password has been <b>reset successfully</b>.</p>
                            <p>Your new password is <b>{{password}}</b>.</p>
                            <p>Regards,</p>
                          </td>
                        </tr>
                      </table>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.NEW_PASSWORD, relatedMergeTags);
  }


  private MailTemplate createAlertReminderMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.Alert);
    return new MailTemplate("Alert Reminder", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":8},"body":{"id":"alert-notification-template","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_5","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">This is an alert in relation with: <strong>\\"{{relatedTo}}\\"</strong>, starting on <strong>\\"{{startDate}}\\"</strong> and ending on <strong>\\"{{endDate}}\\"</strong>, with the following text: <strong>\\"{{description}}\\"</strong></p>"}},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Please open the ICS file, close it, and click \\"Save\\" without sending. This will allow the reminder to be added to your Outlook calendar.</p>"}},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">PS: Please do not reply to this email.</p>"}},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Regards,</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"#FFFFFF","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"20px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"600px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#212121","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 620px) {
                .u-row {
                  width: 600px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 600px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 620px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #212121; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #212121">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 20px;background-color: #FFFFFF">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 600px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 20px;background-color: #FFFFFF;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:600px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="600" style="width: 600px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 600px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">This is an alert in relation with: <strong>"{{relatedTo}}"</strong>, starting on <strong>"{{startDate}}"</strong> and ending on <strong>"{{endDate}}"</strong>, with the following text: <strong>"{{description}}"</strong></p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Please open the ICS file, close it, and click "Save" without sending. This will allow the reminder to be added to your Outlook calendar.</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">PS: Please do not reply to this email.</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Regards,</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.ALERT_REMINDER, relatedMergeTags);
  }

  private MailTemplate createFollowUpAlertMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.ActionFollowUp);
    return new MailTemplate("Follow Up Alert", """
        {"counters":{"u_column":2,"u_row":1,"u_content_text":6},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_4","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Hi,</h3>"}},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_5","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>This is a follow up email about {{topic}}</h3>"}},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Best regards;</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_1","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Hi,</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>This is a follow up email about {{topic}}</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Best regards;</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.FOLLOW_UP_ALERT, relatedMergeTags);
  }

  private MailTemplate createComplianceAlertMailTemplate() {
    List<String> complianceAlertTemplateRelatedTagsValues = List.of("message");
    List<MailingMergeTags> relatedMergeTags = this.getExtraParamsMergeTags(complianceAlertTemplateRelatedTagsValues);
    return new MailTemplate("Compliance Alert", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 3
          },
          "body": {
            "id": "simple-message-template",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "20px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<h3>Hi,</h3>"
                        }
                      },
                      {
                        "id": "u_content_2",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>{{message}}</p>"
                        }
                      },
                      {
                        "id": "u_content_3",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Best regards;</p>"
                        }
                      }
                    ],
                    "values": {}
                  }
                ],
                "values": {
                  "backgroundColor": "#FFFFFF",
                  "padding": "0px"
                }
              }
            ],
            "values": {
              "backgroundColor": "#F7F8F9",
              "contentWidth": "500px",
              "fontFamily": {
                "label": "Arial",
                "value": "arial,helvetica,sans-serif"
              },
              "textColor": "#000000"
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <!--[if gte mso 9]>
          <xml>
            <o:OfficeDocumentSettings>
              <o:AllowPNG/>
              <o:PixelsPerInch>96</o:PixelsPerInch>
            </o:OfficeDocumentSettings>
          </xml>
          <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title>Message</title>
          <style type="text/css">
            /* General styles */
            body { margin: 0; padding: 0; -webkit-text-size-adjust: 100%; background-color: #F7F8F9; color: #000000; }
            table, tr, td { vertical-align: top; border-collapse: collapse; }
            p { margin: 0; }
            .ie-container table, .mso-container table { table-layout: fixed; }
            * { line-height: inherit; }
            a[x-apple-data-detectors='true'] { color: inherit !important; text-decoration: none !important; }
            table, td { color: #000000; }
            /* Responsive styles */
            @media only screen and (max-width: 520px) {
              .u-row-container { max-width: 100% !important; padding-left: 0px !important; padding-right: 0px !important; }
              .u-row { width: 100% !important; }
              .u-row .u-col { display: block !important; width: 100% !important; }
            }
          </style>
        </head>
        <body class="clean-body u_body">
          <table style="border-collapse: collapse; table-layout: fixed; border-spacing: 0; background-color: #F7F8F9; width: 100%;">
            <tbody>
              <tr>
                <td style="word-break: break-word; vertical-align: top;">
                  <div class="u-row-container" style="padding: 0; background-color: transparent;">
                    <div class="u-row" style="margin: 0 auto; max-width: 500px;">
                      <div style="border-collapse: collapse; display: table; width: 100%; background-color: #FFFFFF;">
                        <!-- Greeting -->
                        <div class="u-col u-col-100" style="min-width: 500px; display: table-cell; vertical-align: top;">
                          <div style="padding: 10px;">
                            <h3 style="font-size: 20px; line-height: 140%; text-align: left;">Hi,</h3>
                            <p style="font-size: 14px; line-height: 140%; text-align: left;">{{message}}</p>
                            <p style="font-size: 14px; line-height: 140%; text-align: left;">Best regards;</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.COMPLIANCE_ALERT, relatedMergeTags);
  }


  private MailTemplate createContactEmailTemplate() {
    return new MailTemplate("Contact Email", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 1
          },
          "body": {
            "id": "simple-content-template",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "15px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>{{body}}</p>"
                        }
                      }
                    ],
                    "values": {}
                  }
                ],
                "values": {
                  "backgroundColor": "#FFFFFF",
                  "padding": "20px"
                }
              }
            ],
            "values": {
              "backgroundColor": "#F7F8F9",
              "contentWidth": "600px",
              "fontFamily": {
                "label": "Arial",
                "value": "arial,helvetica,sans-serif"
              },
              "textColor": "#212121"
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <!--[if gte mso 9]>
          <xml>
            <o:OfficeDocumentSettings>
              <o:AllowPNG/>
              <o:PixelsPerInch>96</o:PixelsPerInch>
            </o:OfficeDocumentSettings>
          </xml>
          <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title>Simple Content</title>
          <style type="text/css">
            /* General styles */
            body { margin: 0; padding: 0; -webkit-text-size-adjust: 100%; background-color: #F7F8F9; color: #212121; }
            table, tr, td { vertical-align: top; border-collapse: collapse; }
            p { margin: 0; }
            .ie-container table, .mso-container table { table-layout: fixed; }
            * { line-height: inherit; }
            a[x-apple-data-detectors='true'] { color: inherit !important; text-decoration: none !important; }
            table, td { color: #212121; }
            /* Responsive styles */
            @media only screen and (max-width: 520px) {
              .u-row-container { max-width: 100% !important; padding-left: 0px !important; padding-right: 0px !important; }
              .u-row { width: 100% !important; }
              .u-row .u-col { display: block !important; width: 100% !important; }
            }
          </style>
        </head>
        <body class="clean-body u_body">
          <table style="border-collapse: collapse; table-layout: fixed; border-spacing: 0; background-color: #F7F8F9; width: 100%;">
            <tbody>
              <tr>
                <td style="word-break: break-word; vertical-align: top;">
                  <div class="u-row-container" style="padding: 0; background-color: transparent;">
                    <div class="u-row" style="margin: 0 auto; max-width: 600px;">
                      <div style="border-collapse: collapse; display: table; width: 100%; background-color: #FFFFFF; padding: 20px;">
                        <div class="u-col u-col-100" style="min-width: 600px; display: table-cell; vertical-align: top;">
                          <div style="padding: 10px;">
                            <p style="font-size: 15px; line-height: 140%; text-align: left;">{{body}}</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.CONTACT_EMAIL, this.getMergeTagsByType(MailingTagsTypeEnum.ContactEmail));
  }

  private MailTemplate createMessageTemplate() {
    return new MailTemplate("Message", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 1
          },
          "body": {
            "id": "simple-content-template",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "15px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>{{body}}</p>"
                        }
                      }
                    ],
                    "values": {}
                  }
                ],
                "values": {
                  "backgroundColor": "#FFFFFF",
                  "padding": "20px"
                }
              }
            ],
            "values": {
              "backgroundColor": "#F7F8F9",
              "contentWidth": "600px",
              "fontFamily": {
                "label": "Arial",
                "value": "arial,helvetica,sans-serif"
              },
              "textColor": "#212121"
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <!--[if gte mso 9]>
          <xml>
            <o:OfficeDocumentSettings>
              <o:AllowPNG/>
              <o:PixelsPerInch>96</o:PixelsPerInch>
            </o:OfficeDocumentSettings>
          </xml>
          <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title>Simple Content</title>
          <style type="text/css">
            /* General styles */
            body { margin: 0; padding: 0; -webkit-text-size-adjust: 100%; background-color: #F7F8F9; color: #212121; }
            table, tr, td { vertical-align: top; border-collapse: collapse; }
            p { margin: 0; }
            .ie-container table, .mso-container table { table-layout: fixed; }
            * { line-height: inherit; }
            a[x-apple-data-detectors='true'] { color: inherit !important; text-decoration: none !important; }
            table, td { color: #212121; }
            /* Responsive styles */
            @media only screen and (max-width: 520px) {
              .u-row-container { max-width: 100% !important; padding-left: 0px !important; padding-right: 0px !important; }
              .u-row { width: 100% !important; }
              .u-row .u-col { display: block !important; width: 100% !important; }
            }
          </style>
        </head>
        <body class="clean-body u_body">
          <table style="border-collapse: collapse; table-layout: fixed; border-spacing: 0; background-color: #F7F8F9; width: 100%;">
            <tbody>
              <tr>
                <td style="word-break: break-word; vertical-align: top;">
                  <div class="u-row-container" style="padding: 0; background-color: transparent;">
                    <div class="u-row" style="margin: 0 auto; max-width: 600px;">
                      <div style="border-collapse: collapse; display: table; width: 100%; background-color: #FFFFFF; padding: 20px;">
                        <div class="u-col u-col-100" style="min-width: 600px; display: table-cell; vertical-align: top;">
                          <div style="padding: 10px;">
                            <p style="font-size: 15px; line-height: 140%; text-align: left;">{{body}}</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.MESSAGE, this.getMergeTagsByType(MailingTagsTypeEnum.ChatEntity));
  }


  private MailTemplate createDealCreationMailTemplate() {
    List<String> dealCreationTemplateRelatedTagsValues = List.of("fundName");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(dealCreationTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.CompanyDto);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Deal Creation", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 3
          },
          "body": {
            "id": "deal-notification-template",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "18px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<h3>Dear {{fundName}} Team,</h3>"
                        }
                      },
                      {
                        "id": "u_content_2",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "15px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>A new deal has been entered on Quest that may be of interest to you. The company name is <b>{{companyName}}</b>, sector: <b>{{sector}}</b>, country: <b>{{country}}</b>.</p>"
                        }
                      },
                      {
                        "id": "u_content_3",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "15px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Best regards;</p>"
                        }
                      }
                    ],
                    "values": {}
                  }
                ],
                "values": {
                  "backgroundColor": "#FFFFFF",
                  "padding": "20px"
                }
              }
            ],
            "values": {
              "backgroundColor": "#F7F8F9",
              "contentWidth": "600px",
              "fontFamily": {
                "label": "Arial",
                "value": "arial,helvetica,sans-serif"
              },
              "textColor": "#212121"
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <!--[if gte mso 9]>
          <xml>
            <o:OfficeDocumentSettings>
              <o:AllowPNG/>
              <o:PixelsPerInch>96</o:PixelsPerInch>
            </o:OfficeDocumentSettings>
          </xml>
          <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title>New Deal Notification</title>
          <style type="text/css">
            /* General styles */
            body { margin: 0; padding: 0; -webkit-text-size-adjust: 100%; background-color: #F7F8F9; color: #212121; }
            table, tr, td { vertical-align: top; border-collapse: collapse; }
            p { margin: 0; }
            .ie-container table, .mso-container table { table-layout: fixed; }
            * { line-height: inherit; }
            a[x-apple-data-detectors='true'] { color: inherit !important; text-decoration: none !important; }
            table, td { color: #212121; }
            /* Responsive styles */
            @media only screen and (max-width: 520px) {
              .u-row-container { max-width: 100% !important; padding-left: 0px !important; padding-right: 0px !important; }
              .u-row { width: 100% !important; }
              .u-row .u-col { display: block !important; width: 100% !important; }
            }
          </style>
        </head>
        <body class="clean-body u_body">
          <table style="border-collapse: collapse; table-layout: fixed; border-spacing: 0; background-color: #F7F8F9; width: 100%;">
            <tbody>
              <tr>
                <td style="word-break: break-word; vertical-align: top;">
                  <div class="u-row-container" style="padding: 0; background-color: transparent;">
                    <div class="u-row" style="margin: 0 auto; max-width: 600px;">
                      <div style="border-collapse: collapse; display: table; width: 100%; background-color: #FFFFFF; padding: 20px;">
                        <div class="u-col u-col-100" style="min-width: 600px; display: table-cell; vertical-align: top;">
                          <div style="padding: 10px;">
                            <h3 style="font-size: 18px; line-height: 140%; text-align: left;">Dear {{fundName}} Team,</h3>
                            <p style="font-size: 15px; line-height: 140%; text-align: left;">
                              A new deal has been entered on Quest that may be of interest to you. The company name is <b>{{companyName}}</b>, sector: <b>{{sector}}</b>, country: <b>{{country}}</b>.
                            </p>
                            <p style="font-size: 15px; line-height: 140%; text-align: left;">Best regards;</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.DEAL_CREATION, relatedMergeTags);
  }

  private MailTemplate createDealStatusChangedMailTemplate() {
    List<String> dealStatusChangedTemplateRelatedTagsValues = List.of("dealStatus");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(dealStatusChangedTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.Deal);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Deal Status Changed", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 2
          },
          "body": {
            "id": "s2XUNGb2qX",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "20px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<h3>Dear {{dealName}} Team,</h3>"
                        }
                      },
                      {
                        "id": "u_content_2",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Please be informed that the request to advance the deal {{dealName}} to Status {{dealStatus}} has been validated by all the validators.</p>"
                        }
                      }
                    ]
                  }
                ]
              }
            ]
          }
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #000000;
            }
            table, tr, td {
              vertical-align: top;
              border-collapse: collapse;
            }
            p {
              margin: 0;
            }
          </style>
        </head>
        
        <body class="clean-body">
          <table style="width: 100%; background-color: #F7F8F9;" cellpadding="0" cellspacing="0">
            <tbody>
              <tr>
                <td>
                  <div style="max-width: 500px; margin: 0 auto; background-color: transparent;">
                    <table style="font-family: Arial, Helvetica, sans-serif;" role="presentation" width="100%" cellpadding="0" cellspacing="0">
                      <tbody>
                        <tr>
                          <td style="padding: 10px;" align="left">
                            <div style="font-size: 20px; line-height: 140%; text-align: left;">
                              <h3>Dear {{dealName}} Team,</h3>
                            </div>
                          </td>
                        </tr>
                        <tr>
                          <td style="padding: 10px;" align="left">
                            <div style="font-size: 14px; line-height: 140%; text-align: left;">
                              <p>Please be informed that the request to advance the deal {{dealName}} to Status {{dealStatus}} has been validated by all the validators.</p>
                            </div>
                          </td>
                        </tr>
                      </tbody>
                    </table>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.DEAL_STATUS_CHANGED, relatedMergeTags);
  }


  private MailTemplate createFundRaisingEventMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.Event);
    return new MailTemplate("Fund Raising Event", """
        {"counters":{"u_column":2,"u_row":1,"u_content_text":16},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h2>Hello,</h2>"}},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">A new {{eventType}}, {{eventName}}, has been entered on Quest that may be of interest to you. Here are the details:</p>"}},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Event: {{eventName}}</p>"}},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_11","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Location: {{location}}</p>"}},{"id":"u_content_5","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_12","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Start Date: {{startDate}}</p>"}},{"id":"u_content_6","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_13","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- End Date: {{endDate}}</p>"}},{"id":"u_content_7","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_14","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Fund(s): {{funds}}</p>"}},{"id":"u_content_8","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_15","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">- Related To: {{relatedTo}}</p>"}},{"id":"u_content_9","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_16","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Best regards;</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_1","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h2>Hello,</h2>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">A new {{eventType}}, {{eventName}}, has been entered on Quest that may be of interest to you. Here are the details:</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Event: {{eventName}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Location: {{location}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Start Date: {{startDate}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- End Date: {{endDate}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Fund(s): {{funds}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">- Related To: {{relatedTo}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Best regards;</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.FUNDRAISING_EVENT, relatedMergeTags);

  }


  private MailTemplate createGrantNotificationEmail() {
    List<String> grantNotificationTemplateRelatedTagsValues = Arrays.asList(SLICE_NAME, "deblockedAmount");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(grantNotificationTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.FtiGrant);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Grant Notification", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 6
          },
          "body": {
            "id": "s2XUNGb2qY",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "16px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<b>Objet : Notification de Déblocage de Prime - {{companyName}} - DOA : {{doa}}</b>"
                        }
                      },
                      {
                        "id": "u_content_2",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Cher(e) Monsieur,Madame,</p><p>Nous avons le plaisir de vous informer que la société <b>{{companyName}}</b> a récemment bénéficié d'un déblocage de prime.</p><p>Voici les détails de cette opération :</p><ul><li><b>Numéro de Décision (DOA) :</b> {{doa}}</li><li><b>Avantage :</b> {{primeCategory}}</li><li><b>Montant débloqué :</b> {{deblockedAmount}} DT</li><li><b>Tranche :</b> {{sliceName}}</li></ul><p>N'hésitez pas à nous contacter si vous avez des questions ou besoin de plus de renseignements.</p><br><p>Fonds Tunisien d’investissement</p>"
                        }
                      }
                    ]
                  }
                ]
              }
            ],
            "values": {
              "backgroundColor": "#F7F8F9",
              "textColor": "#000000",
              "_meta": {
                "htmlID": "u_body",
                "htmlClassNames": "u_body"
              }
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <meta http-equiv="X-UA-Compatible" content="IE=edge">
          <title>Notification de Déblocage de Prime</title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #000000;
            }
            table, tr, td {
              vertical-align: top;
              border-collapse: collapse;
            }
            p {
              margin: 0;
            }
          </style>
        </head>
        
        <body class="clean-body u_body">
          <table style="border-collapse: collapse; table-layout: fixed; width: 100%; background-color: #F7F8F9;">
            <tbody>
              <tr>
                <td style="vertical-align: top;">
                  <div class="u-row-container" style="padding: 20px; background-color: transparent;">
                    <div class="u-row" style="margin: 0 auto; max-width: 500px; background-color: transparent;">
                      <div style="border-collapse: collapse; display: table; width: 100%; height: 100%; background-color: transparent;">
                        <div class="u-col u-col-100" style="max-width: 500px; display: table-cell; vertical-align: top;">
                          <div style="height: 100%; width: 100%;">
                            <table style="font-family: Arial, Helvetica, sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
                              <tbody>
                                <tr>
                                  <td style="padding: 10px; text-align: left;">
                                    <div style="font-size: 16px; line-height: 140%;">
                                      <b>Objet : Notification de Déblocage de Prime - {{companyName}} - DOA : {{doa}}</b>
                                    </div>
                                  </td>
                                </tr>
                              </tbody>
                            </table>
        
                            <table style="font-family: Arial, Helvetica, sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
                              <tbody>
                                <tr>
                                  <td style="padding: 10px; text-align: left;">
                                    <div style="font-size: 14px; line-height: 140%;">
                                      <p>Cher(e) Monsieur,Madame,</p>
                                      <p>Nous avons le plaisir de vous informer que la société <b>{{companyName}}</b> a récemment bénéficié d'un déblocage de prime.</p>
                                      <p>Voici les détails de cette opération :</p>
                                      <ul>
                                        <li><b>Numéro de Décision (DOA) :</b> {{doa}}</li>
                                        <li><b>Avantage :</b> {{primeCategory}}</li>
                                        <li><b>Montant débloqué :</b> {{deblockedAmount}} DT</li>
                                        <li><b>Tranche :</b> {{sliceName}}</li>
                                      </ul>
                                      <p>N'hésitez pas à nous contacter si vous avez des questions ou besoin de plus de renseignements.</p>
                                      <br>
                                      <p>Fonds Tunisien d’investissement</p>
                                    </div>
                                  </td>
                                </tr>
                              </tbody>
                            </table>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.GRANT_NOTIFICATION, relatedMergeTags);
  }

  private MailTemplate createGrantRejectedTaskNotificationMailTemplate() {
    List<String> grantRejectedTaskNotificationTemplateRelatedTagsValues = Arrays.asList("subject", SLICE_NAME, "rejectionReason");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(grantRejectedTaskNotificationTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.FtiGrant);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Grant Rejected Task Notification", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 8
          },
          "body": {
            "id": "email_template",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [1],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_text_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "16px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p><b>{{subject}}</b></p>"
                        }
                      },
                      {
                        "id": "u_content_text_2",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Cher(e) Monsieur, Madame,</p>"
                        }
                      },
                      {
                        "id": "u_content_text_3",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Nous vous informons que la {{sliceName}} de la prime de la société <b>{{companyName}}</b> n'a pas pu être débloquée.</p>"
                        }
                      },
                      {
                        "id": "u_content_text_4",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Veuillez prendre connaissance des détails suivants relatifs à la prime ainsi que la raison du rejet :</p>"
                        }
                      },
                      {
                        "id": "u_content_text_5",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Les détails ci-dessous sont liés au processus de déblocage de prime :</p>"
                        }
                      },
                      {
                        "id": "u_content_text_6",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<ul><li><b>Numéro de Décision (DOA) :</b> {{doa}}</li><li><b>Avantage :</b> {{primeCategory}}</li><li><b>Tranche :</b> {{sliceName}}</li><li><b>Raison de rejet :</b> {{rejectionReason}}</li></ul>"
                        }
                      },
                      {
                        "id": "u_content_text_7",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Nous vous prions de bien vouloir déposer à nouveau le dossier. N'hésitez pas à nous contacter si vous avez des questions ou besoin de plus de renseignements.</p>"
                        }
                      },
                      {
                        "id": "u_content_text_8",
                        "type": "text",
                        "values": {
                          "containerPadding": "10px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>Cordialement,<br>Fonds Tunisien d'Investissement</p>"
                        }
                      }
                    ]
                  }
                ]
              }
            ],
            "values": {
              "fontFamily": { "label": "Arial", "value": "arial,helvetica,sans-serif" },
              "textColor": "#000000",
              "backgroundColor": "#F7F8F9"
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <!--[if gte mso 9]>
          <xml>
            <o:OfficeDocumentSettings>
              <o:AllowPNG/>
              <o:PixelsPerInch>96</o:PixelsPerInch>
            </o:OfficeDocumentSettings>
          </xml>
          <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
          <style type="text/css">
            @media only screen and (min-width: 520px) {
              .u-row { width: 500px !important; }
              .u-row .u-col { vertical-align: top; }
              .u-row .u-col-100 { width: 500px !important; }
            }
            @media only screen and (max-width: 520px) {
              .u-row-container { max-width: 100% !important; padding-left: 0px !important; padding-right: 0px !important; }
              .u-row { width: 100% !important; }
              .u-row .u-col { display: block !important; width: 100% !important; min-width: 320px !important; max-width: 100% !important; }
              .u-row .u-col > div { margin: 0 auto; }
            }
            body { margin: 0; padding: 0; }
            table, tr, td { vertical-align: top; border-collapse: collapse; }
            p { margin: 0; }
            .ie-container table, .mso-container table { table-layout: fixed; }
            * { line-height: inherit; }
            a[x-apple-data-detectors='true'] { color: inherit !important; text-decoration: none !important; }
            table, td { color: #000000; }
          </style>
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
            <tbody>
              <tr style="vertical-align: top">
                <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
                  <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
                 \s
                  <div class="u-row-container" style="padding: 0px;background-color: transparent">
                    <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
                      <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
                        <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
                       \s
                        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;" valign="top"><![endif]-->
                        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
                          <div style="height: 100%;width: 100% !important;">
                            <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;"><!--<![endif]-->
                           \s
                            <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
                              <tbody>
                                <tr>
                                  <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
                                    <div style="font-size: 16px; line-height: 140%; text-align: left; word-wrap: break-word;">
                                      <b>{{subject}}</b>
                                    </div>
                                  </td>
                                </tr>
                              </tbody>
                            </table>
        
                            <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
                              <tbody>
                                <tr>
                                  <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
                                    <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
                                      <p>Cher(e) Monsieur/Madame,</p>
                                      <p>Nous vous informons que la <b>{{sliceName}}</b> de la prime de la société <b>{{companyName}}</b> n'a pas pu être débloquée. Veuillez prendre connaissance des détails suivants relatifs à la prime ainsi que la raison du rejet :</p>
                                      <p>Les détails ci-dessous sont liés au processus de déblocage de prime :</p>
                                      <ul>
                                        <li><b>Numéro de Décision (DOA):</b> {{doa}}</li>
                                        <li><b>Avantage:</b> {{primeCategory}}</li>
                                        <li><b>Tranche:</b> {{sliceName}}</li>
                                        <li><b>Raison de rejet:</b> {{rejectionReason}}</li>
                                      </ul>
                                      <p>Nous vous prions de bien vouloir déposer à nouveau le dossier. N'hésitez pas à nous contacter si vous avez des questions ou besoin de plus de renseignements.</p>
                                      <p>Cordialement,<br>Fonds Tunisien d'Investissement</p>
                                    </div>
                                  </td>
                                </tr>
                              </tbody>
                            </table>
        
                            <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
                          </div>
                        </div>
                        <!--[if (mso)|(IE)]></td><![endif]-->
                       \s
                        <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
                      </div>
                    </div>
                  </div>
        
                  <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
                </td>
              </tr>
            </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.GRANT_REJECTED_TASK_NOTIFICATION, relatedMergeTags);
  }

  private MailTemplate createGrantTaskNotification() {
    List<String> grantTaskNotificationTemplateRelatedTagsValues = Arrays.asList("taskName", "subject", SLICE_NAME, "username");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(grantTaskNotificationTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.FtiGrant);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Grant Task Notification", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":8},"body":{"id":"s2XUNGb2qY","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"16px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<b>{{subject}}</b>"}},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Cher(e) {{username}},</p>\\n<p style=\\"line-height: 140%;\\">Nous souhaitons vous informer qu'une tÃ¢che intitulÃ©e \\"<strong>{{taskName}}</strong>\\" est en attente de traitement.</p>\\n<p style=\\"line-height: 140%;\\">Les dÃ©tails ci-dessous sont liÃ©s au processus de dÃ©blocage de prime :</p>\\n<ul>\\n<li style=\\"line-height: 19.6px;\\"><strong>NumÃ©ro de DÃ©cision (DOA):</strong> {{doa}}</li>\\n<li style=\\"line-height: 19.6px;\\"><strong>Avantage:</strong> {{primeCategory}}</li>\\n<li style=\\"line-height: 19.6px;\\"><strong>Tranche:</strong> {{sliceName}}</li>\\n</ul>\\n<p style=\\"line-height: 140%;\\">Cordialement,<br />Quest ERP System</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 16px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <b>{{subject}}</b>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Cher(e) {{username}},</p>
        <p style="line-height: 140%;">Nous souhaitons vous informer qu'une tÃ¢che intitulÃ©e "<strong>{{taskName}}</strong>" est en attente de traitement.</p>
        <p style="line-height: 140%;">Les dÃ©tails ci-dessous sont liÃ©s au processus de dÃ©blocage de prime :</p>
        <ul>
        <li style="line-height: 19.6px;"><strong>NumÃ©ro de DÃ©cision (DOA):</strong> {{doa}}</li>
        <li style="line-height: 19.6px;"><strong>Avantage:</strong> {{primeCategory}}</li>
        <li style="line-height: 19.6px;"><strong>Tranche:</strong> {{sliceName}}</li>
        </ul>
        <p style="line-height: 140%;">Cordialement,<br />Quest ERP System</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.GRANT_TASK_NOTIFICATION, relatedMergeTags);
  }


  private MailTemplate createInvestorAccessTokenMailTemplate() {
    List<String> investorAccessTokenTemplateRelatedTagsValues = Arrays.asList("accessToken", "client");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(investorAccessTokenTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.InvestorPortalUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Investor Access Token", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":10},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Dear <strong>{{fullName}}</strong>,</p>"}},{"id":"u_content_2","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Welcome to the {{client}} Investor Portal. You need to enter the access token below:</p>"}},{"id":"u_content_3","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\"><strong>{{accessToken}}</strong></p>"}},{"id":"u_content_4","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Warning: Access Token is valid for a period of 15 minutes</p>"}},{"id":"u_content_5","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p>Best regards,</p>"}}],"values":{"backgroundColor":"#fdfdfd","padding":"0px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#212121","_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"#F7F8F9","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: #F7F8F9">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: #F7F8F9;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="background-color: #fdfdfd;width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="background-color: #fdfdfd;height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Dear <strong>{{fullName}}</strong>,</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Welcome to the {{client}} Investor Portal. You need to enter the access token below:</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;"><strong>{{accessToken}}</strong></p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Warning: Access Token is valid for a period of 15 minutes</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p>Best regards,</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.INVESTOR_ACCESS_TOKEN, relatedMergeTags);
  }

  private MailTemplate createQuestAccessTokenMailTemplate() {
    List<String> erpAccessTokenTemplateRelatedTagsValues = Arrays.asList("accessToken", "client", APPLICATION_BASE_URL);
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(erpAccessTokenTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.AIUser);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Quest Access Token", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":11},"body":{"id":"s1XYnGp0","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<img src='{{applicationBaseUrl}}assets/img/africinvest_logo_black.png' alt='Logo' style='width: 100%; max-width: 200px; margin-bottom: 20px;'>"},"hasDeprecatedFontControls":true},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"16px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Dear <strong>{{fullName}}</strong>,</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Welcome to the <strong>{{client}}</strong> Quest application. You need to enter the access token below:</p>"},"hasDeprecatedFontControls":true},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\"><strong>{{accessToken}}</strong></p>"},"hasDeprecatedFontControls":true},{"id":"u_content_5","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<strong>Warning:</strong> Access Token is valid for a period of 15 minutes"},"hasDeprecatedFontControls":true},{"id":"u_content_6","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_11","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">Best regards;</p>"},"hasDeprecatedFontControls":true}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
                .u-row .u-col img {
                  max-width: 100% !important;
                }
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 20px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <img src='{{applicationBaseUrl}}assets/img/africinvest_logo_black.png' alt='Logo' style='width: 100%; max-width: 200px; margin-bottom: 20px;'>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 16px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Dear <strong>{{fullName}}</strong>,</h3>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Welcome to the <strong>{{client}}</strong> Quest application. You need to enter the access token below:</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;"><strong>{{accessToken}}</strong></p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <strong>Warning:</strong> Access Token is valid for a period of 15 minutes
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <p style="line-height: 140%;">Best regards;</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.QUEST_ACCESS_TOKEN, relatedMergeTags);
  }


  private MailTemplate createMoreInfoAnswerMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.DynamicMoreInformationRequest);
    return new MailTemplate("More Info Answer", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":6},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Dear {{validator}}</h3>\\n<h4>From - {{applicant}} / {{applicantEmail}}</h4>\\n<p style=\\"line-height: 140%;\\">{{applicant}} has answered your information request:</p>\\n<p style=\\"line-height: 140%;\\">Request: {{requestText}}</p>\\n<p style=\\"line-height: 140%;\\">Answer: {{answerText}}</p>\\n<p style=\\"line-height: 140%;\\">The request to advance the deal {{dealName}} to Status {{requestedStatus}} is pending for your approval.</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Dear {{validator}}</h3>
        <h4>From - {{applicant}} / {{applicantEmail}}</h4>
        <p style="line-height: 140%;">{{applicant}} has answered your information request:</p>
        <p style="line-height: 140%;">Request: {{requestText}}</p>
        <p style="line-height: 140%;">Answer: {{answerText}}</p>
        <p style="line-height: 140%;">The request to advance the deal {{dealName}} to Status {{requestedStatus}} is pending for your approval.</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.MORE_INFO_ANSWER, relatedMergeTags);
  }

  private MailTemplate createMoreInfoRequestMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.DynamicMoreInformationRequest);
    return new MailTemplate("More Info Request", """
        {"counters":{"u_column":2,"u_row":2,"u_content_text":5},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"15px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_5","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Dear {{validator}}</h3>\\n<h4>From - {{applicant}} / {{applicantEmail}}</h4>\\n<p style=\\"line-height: 140%;\\">{{applicant}} is requesting more information.</p>\\n<p style=\\"line-height: 140%;\\">Request: {{RequestText}}</p>"}}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:10px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 15px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Dear {{validator}}</h3>
        <h4>From - {{applicant}} / {{applicantEmail}}</h4>
        <p style="line-height: 140%;">{{applicant}} is requesting more information.</p>
        <p style="line-height: 140%;">Request: {{RequestText}}</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.MORE_INFO_REQUEST, relatedMergeTags);

  }

  private MailTemplate createRequestRejectionMailTemplate() {
    List<String> requestRejectionTemplateRelatedTagsValues = Arrays.asList("dealName", "requestedStatus");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(requestRejectionTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.DynamicValidationRequest);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Request Rejection", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 1
          },
          "body": {
            "id": "s4WXYZk8rQ",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [
                  1
                ],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "20px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<h3>Dear <strong>{{applicant}}</strong></h3><h4>From - <strong>{{validator}}</strong> / {{validatorEmail}}</h4><p>Your request to advance the deal <strong>{{dealName}}</strong> to Status <strong>{{requestedStatus}}</strong> has been Rejected by <strong>{{validator}}</strong>.</p>"
                        },
                        "hasDeprecatedFontControls": true
                      }
                    ],
                    "values": {
                      "_meta": {
                        "htmlID": "u_column_1",
                        "htmlClassNames": "u_column"
                      }
                    }
                  }
                ],
                "values": {
                  "displayCondition": null,
                  "_meta": {
                    "htmlID": "u_row_1",
                    "htmlClassNames": "u_row"
                  }
                }
              }
            ],
            "values": {
              "_meta": {
                "htmlID": "u_body",
                "htmlClassNames": "u_body"
              }
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <meta http-equiv="X-UA-Compatible" content="IE=edge">
          <title>Request Rejection Notification</title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #000000;
            }
            table, td {
              vertical-align: top;
              border-collapse: collapse;
            }
            p {
              margin: 0;
            }
          </style>
        </head>
        
        <body>
          <table style="width:100%; background-color: #F7F8F9;" cellpadding="0" cellspacing="0">
            <tr>
              <td style="padding: 20px;">
                <div style="font-size: 14px; line-height: 140%; text-align: left;">
                  <h3>Dear <strong>{{applicant}}</strong></h3>
                  <h4>From - <strong>{{validator}}</strong> / {{validatorEmail}}</h4>
                  <p>Your request to advance the deal <strong>{{dealName}}</strong> to Status <strong>{{requestedStatus}}</strong> has been Rejected by <strong>{{validator}}</strong>.</p>
                </div>
              </td>
            </tr>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.REQUEST_REJECTION, relatedMergeTags);
  }

  private MailTemplate createRequestValidationMailTemplate() {
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.DynamicValidationRequest);
    return new MailTemplate("Request Validation", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 1
          },
          "body": {
            "id": "s4WXYZk8rQ",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [
                  1
                ],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "20px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<h3>Dear <strong>{{applicant}}</strong></h3><h4>From - <strong>{{validator}}</strong> / {{validatorEmail}}</h4><p>Your request to advance the deal <strong>{{dealName}}</strong> to Status <strong>{{requestedStatus}}</strong> has been validated by <strong>{{validator}}</strong>.</p>"
                        },
                        "hasDeprecatedFontControls": true
                      }
                    ],
                    "values": {
                      "_meta": {
                        "htmlID": "u_column_1",
                        "htmlClassNames": "u_column"
                      }
                    }
                  }
                ],
                "values": {
                  "displayCondition": null,
                  "_meta": {
                    "htmlID": "u_row_1",
                    "htmlClassNames": "u_row"
                  }
                }
              }
            ],
            "values": {
              "_meta": {
                "htmlID": "u_body",
                "htmlClassNames": "u_body"
              }
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <meta http-equiv="X-UA-Compatible" content="IE=edge">
          <title>Request Validation Notification</title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #000000;
            }
            table, td {
              vertical-align: top;
              border-collapse: collapse;
            }
            p {
              margin: 0;
            }
          </style>
        </head>
        
        <body>
          <table style="width:100%; background-color: #F7F8F9;" cellpadding="0" cellspacing="0">
            <tr>
              <td style="padding: 20px;">
                <div style="font-size: 14px; line-height: 140%; text-align: left;">
                  <h3>Dear <strong>{{applicant}}</strong></h3>
                  <h4>From - <strong>{{validator}}</strong> / {{validatorEmail}}</h4>
                  <p>Your request to advance the deal <strong>{{dealName}}</strong> to Status <strong>{{requestedStatus}}</strong> has been validated by <strong>{{validator}}</strong>.</p>
                </div>
              </td>
            </tr>
          </table>
        </body>
        </html>
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.REQUEST_VALIDATION, relatedMergeTags);
  }

  private MailTemplate createStatusModificationRequestMailTemplate() {
    List<String> statusModificationRequestTemplateRelatedTagsValues = Arrays.asList("validator", APPLICATION_BASE_URL);
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(statusModificationRequestTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.DynamicStatusModificationRequest);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Status Modification Request", """
        {"counters":{"u_column":1,"u_row":1,"u_content_text":2},"body":{"id":"s5XYZyQ3eJ","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"20px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_2","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Dear <strong>{{validator}}</strong></h3>\\n<h4>From - <strong>{{applicant}}</strong> / {{applicantEmail}}</h4>\\n<p style=\\"line-height: 140%;\\">A request from <strong>{{applicant}}</strong> to advance the deal \\"<strong>{{dealName}}</strong>\\" from Status <strong>{{currentStatus}}</strong> to Status <strong>{{requestedStatus}}</strong> needs your approval.<br /><br />Please log in into the system, make the necessary checks, and give your feedback.<br /><br />Deal link: <a href=\\"{{applicationBaseUrl}}v2/erp-v2/index.html\\">{{applicationBaseUrl}}v2/erp-v2/index.html</a>.</p>"},"hasDeprecatedFontControls":true}],"values":{"_meta":{"htmlID":"u_column_1","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_1","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
        <!--[if gte mso 9]>
        <xml>
          <o:OfficeDocumentSettings>
            <o:AllowPNG/>
            <o:PixelsPerInch>96</o:PixelsPerInch>
          </o:OfficeDocumentSettings>
        </xml>
        <![endif]-->
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <!--[if !mso]><!--><meta http-equiv="X-UA-Compatible" content="IE=edge"><!--<![endif]-->
          <title></title>
         \s
            <style type="text/css">
             \s
              @media only screen and (min-width: 520px) {
                .u-row {
                  width: 500px !important;
                }
        
                .u-row .u-col {
                  vertical-align: top;
                }
        
               \s
                    .u-row .u-col-100 {
                      width: 500px !important;
                    }
                 \s
              }
        
              @media only screen and (max-width: 520px) {
                .u-row-container {
                  max-width: 100% !important;
                  padding-left: 0px !important;
                  padding-right: 0px !important;
                }
        
                .u-row {
                  width: 100% !important;
                }
        
                .u-row .u-col {
                  display: block !important;
                  width: 100% !important;
                  min-width: 320px !important;
                  max-width: 100% !important;
                }
        
                .u-row .u-col > div {
                  margin: 0 auto;
                }
        
        
        }
           \s
        body {
          margin: 0;
          padding: 0;
        }
        
        table,
        tr,
        td {
          vertical-align: top;
          border-collapse: collapse;
        }
        
        p {
          margin: 0;
        }
        
        .ie-container table,
        .mso-container table {
          table-layout: fixed;
        }
        
        * {
          line-height: inherit;
        }
        
        a[x-apple-data-detectors='true'] {
          color: inherit !important;
          text-decoration: none !important;
        }
        
        
        
        table, td { color: #000000; } #u_body a { color: #0000ee; text-decoration: underline; }
            </style>
         \s
         \s
        
        </head>
        
        <body class="clean-body u_body" style="margin: 0;padding: 0;-webkit-text-size-adjust: 100%;background-color: #F7F8F9;color: #000000">
          <!--[if IE]><div class="ie-container"><![endif]-->
          <!--[if mso]><div class="mso-container"><![endif]-->
          <table id="u_body" style="border-collapse: collapse;table-layout: fixed;border-spacing: 0;mso-table-lspace: 0pt;mso-table-rspace: 0pt;vertical-align: top;min-width: 320px;Margin: 0 auto;background-color: #F7F8F9;width:100%" cellpadding="0" cellspacing="0">
          <tbody>
          <tr style="vertical-align: top">
            <td style="word-break: break-word;border-collapse: collapse !important;vertical-align: top">
            <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="background-color: #F7F8F9;"><![endif]-->
           \s
         \s
         \s
        <div class="u-row-container" style="padding: 0px;background-color: transparent">
          <div class="u-row" style="margin: 0 auto;min-width: 320px;max-width: 500px;overflow-wrap: break-word;word-wrap: break-word;word-break: break-word;background-color: transparent;">
            <div style="border-collapse: collapse;display: table;width: 100%;height: 100%;background-color: transparent;">
              <!--[if (mso)|(IE)]><table width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding: 0px;background-color: transparent;" align="center"><table cellpadding="0" cellspacing="0" border="0" style="width:500px;"><tr style="background-color: transparent;"><![endif]-->
             \s
        <!--[if (mso)|(IE)]><td align="center" width="500" style="width: 500px;padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;" valign="top"><![endif]-->
        <div class="u-col u-col-100" style="max-width: 320px;min-width: 500px;display: table-cell;vertical-align: top;">
          <div style="height: 100%;width: 100% !important;">
          <!--[if (!mso)&(!IE)]><!--><div style="box-sizing: border-box; height: 100%; padding: 0px;border-top: 0px solid transparent;border-left: 0px solid transparent;border-right: 0px solid transparent;border-bottom: 0px solid transparent;"><!--<![endif]-->
         \s
        <table style="font-family:arial,helvetica,sans-serif;" role="presentation" cellpadding="0" cellspacing="0" width="100%" border="0">
          <tbody>
            <tr>
              <td style="overflow-wrap:break-word;word-break:break-word;padding:20px;font-family:arial,helvetica,sans-serif;" align="left">
               \s
          <div style="font-size: 14px; line-height: 140%; text-align: left; word-wrap: break-word;">
            <h3>Dear <strong>{{validator}}</strong></h3>
        <h4>From - <strong>{{applicant}}</strong> / {{applicantEmail}}</h4>
        <p style="line-height: 140%;">A request from <strong>{{applicant}}</strong> to advance the deal "<strong>{{dealName}}</strong>" from Status <strong>{{currentStatus}}</strong> to Status <strong>{{requestedStatus}}</strong> needs your approval.<br /><br />Please log in into the system, make the necessary checks, and give your feedback.<br /><br />Deal link: <a href="{{applicationBaseUrl}}v2/erp-v2/index.html">{{applicationBaseUrl}}v2/erp-v2/index.html</a>.</p>
          </div>
        
              </td>
            </tr>
          </tbody>
        </table>
        
          <!--[if (!mso)&(!IE)]><!--></div><!--<![endif]-->
          </div>
        </div>
        <!--[if (mso)|(IE)]></td><![endif]-->
              <!--[if (mso)|(IE)]></tr></table></td></tr></table><![endif]-->
            </div>
          </div>
          </div>
         \s
        
        
            <!--[if (mso)|(IE)]></td></tr></table><![endif]-->
            </td>
          </tr>
          </tbody>
          </table>
          <!--[if mso]></div><![endif]-->
          <!--[if IE]></div><![endif]-->
        </body>
        
        </html>
        
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.STATUS_MODIFICATION_REQUEST, relatedMergeTags);
  }


  private MailTemplate createReceivableReminderMailTemplate() {
    List<String> receivableTemplateRelatedTagsValues = List.of("name");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(receivableTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.Receivable);
    relatedMergeTags.addAll(extraParamsMergeTags);
    return new MailTemplate("Receivable Reminder", """
        {
          "counters": {
            "u_column": 1,
            "u_row": 1,
            "u_content_text": 1
          },
          "body": {
            "id": "s3WXYNf4qZ",
            "rows": [
              {
                "id": "u_row_1",
                "cells": [
                  1
                ],
                "columns": [
                  {
                    "id": "u_column_1",
                    "contents": [
                      {
                        "id": "u_content_1",
                        "type": "text",
                        "values": {
                          "containerPadding": "20px",
                          "fontSize": "14px",
                          "textAlign": "left",
                          "lineHeight": "140%",
                          "text": "<p>This is a reminder for the \\"<strong>{{receivableType}}</strong>\\" from \\"<strong>{{name}}</strong>\\" having the following attributes:</p><ul><li>Amount: {{amount}}</li><li>Currency: {{currency}}</li><li>Date Payment: {{paymentDate}}</li><li>Date Invoice: {{invoiceDate}}</li><li>Receiver: {{receiver}}</li><li>Payer: {{payer}}</li></ul><p>Regards,</p>"
                        },
                        "hasDeprecatedFontControls": true
                      }
                    ],
                    "values": {
                      "_meta": {
                        "htmlID": "u_column_1",
                        "htmlClassNames": "u_column"
                      }
                    }
                  }
                ],
                "values": {
                  "displayCondition": null,
                  "_meta": {
                    "htmlID": "u_row_1",
                    "htmlClassNames": "u_row"
                  }
                }
              }
            ],
            "values": {
              "_meta": {
                "htmlID": "u_body",
                "htmlClassNames": "u_body"
              }
            }
          },
          "schemaVersion": 17
        }
        """, """
        <!DOCTYPE HTML PUBLIC "-//W3C//DTD XHTML 1.0 Transitional //EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:v="urn:schemas-microsoft-com:vml" xmlns:o="urn:schemas-microsoft-com:office:office">
        <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <meta name="x-apple-disable-message-reformatting">
          <meta http-equiv="X-UA-Compatible" content="IE=edge">
          <title>Reminder</title>
          <style type="text/css">
            body {
              margin: 0;
              padding: 0;
              background-color: #F7F8F9;
              color: #000000;
            }
            table, td {
              vertical-align: top;
              border-collapse: collapse;
            }
            p {
              margin: 0;
            }
          </style>
        </head>
        
        <body>
          <table style="width:100%; background-color: #F7F8F9;" cellpadding="0" cellspacing="0">
            <tr>
              <td style="padding: 20px;">
                <div style="font-size: 14px; line-height: 140%; text-align: left;">
                  <p>This is a reminder for the "<strong>{{receivableType}}</strong>" from "<strong>{{name}}</strong>" having the following attributes:</p>
                  <ul>
                    <li>Amount: {{amount}}</li>
                    <li>Currency: {{currency}}</li>
                    <li>Date Payment: {{paymentDate}}</li>
                    <li>Date Invoice: {{invoiceDate}}</li>
                    <li>Receiver: {{receiver}}</li>
                    <li>Payer: {{payer}}</li>
                  </ul>
                  <p>Regards,</p>
                </div>
              </td>
            </tr>
          </table>
        </body>
        </html>
        
        """, new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.RECEIVABLE_REMINDER, relatedMergeTags);
  }


  private List<MailingMergeTags> getMergeTagsByType(MailingTagsTypeEnum type) {
    return mailingMergeTagsRepository.findByType(type);
  }

  private List<MailingMergeTags> getExtraParamsMergeTags(List<String> tagValues) {
    return mailingMergeTagsRepository.findByTypeIsNullAndTagValueIn(tagValues);
  }
}
