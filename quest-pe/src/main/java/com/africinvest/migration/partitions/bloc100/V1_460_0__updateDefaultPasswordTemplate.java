package com.africinvest.migration.partitions.bloc100;

import com.africinvest.erp.domain.mailing.MailTemplate;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailTemplateRelatedEventEnum;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.enumerations.MailingTemplateRelatedToEnum;
import com.africinvest.erp.repository.mailing.MailTemplateRepository;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.migration.SpringUtility;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.transaction.annotation.Transactional;

public class V1_460_0__updateDefaultPasswordTemplate extends BaseJavaMigration {


  private final MailTemplateRepository mailTemplateRepository = SpringUtility.getBean(
      MailTemplateRepository.class);
  private final MailingMergeTagsRepository mailingMergeTagsRepository = SpringUtility.getBean(MailingMergeTagsRepository.class);

  private final String APPLICATION_BASE_URL = "applicationBaseUrl";
  private final String PASSWORD = "password";

  @Transactional
  @Override
  public void migrate(Context context) throws Exception {
    MailingMergeTags mailingMergeTags = new MailingMergeTags("clientName", "clientName", null);
    MailingMergeTags savedMailingMergeTags = mailingMergeTagsRepository.save(mailingMergeTags);
    MailTemplate mailTemplate = mailTemplateRepository.findByRelatedToAndRelatedEvent(MailingTemplateRelatedToEnum.NOTIFICATION,
        MailTemplateRelatedEventEnum.DEFAULT_USER_PASSWORD);
    MailTemplate newMailTemplate = this.createDefaultUserPwdMailTemplate(mailTemplate);
    mailTemplateRepository.save(newMailTemplate);
  }

  private List<MailingMergeTags> getMergeTagsByType(MailingTagsTypeEnum type) {
    return mailingMergeTagsRepository.findByType(type);
  }

  private List<MailingMergeTags> getExtraParamsMergeTags(List<String> tagValues) {
    return mailingMergeTagsRepository.findByTypeIsNullAndTagValueIn(tagValues);
  }

  private MailTemplate createDefaultUserPwdMailTemplate(MailTemplate mailTemplate) {
    List<String> defaultUserPwdTemplateRelatedTagsValues = Arrays.asList(PASSWORD, APPLICATION_BASE_URL, "client", "clientName");
    List<MailingMergeTags> extraParamsMergeTags = this.getExtraParamsMergeTags(defaultUserPwdTemplateRelatedTagsValues);
    List<MailingMergeTags> relatedMergeTags = this.getMergeTagsByType(MailingTagsTypeEnum.AIUser);
    relatedMergeTags.addAll(extraParamsMergeTags);

    return new MailTemplate(mailTemplate.getId(),
        "Default User Password",
        """
            {"counters":{"u_column":2,"u_row":2,"u_content_text":11},"body":{"id":"s2XUNGb2qX","rows":[{"id":"u_row_1","cells":[1],"columns":[{"id":"u_column_1","contents":[{"id":"u_content_1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"20px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_6","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<h3>Dear <b>{{fullName}}</b>,</h3>"},"hasDeprecatedFontControls":true},{"id":"u_content_2","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_7","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Welcome to the {{client}} Intranet. You need to click on the following link to have access: <a href='{{applicationBaseUrl}}/v2/auth/#/login{{clientName}}'>{{applicationBaseUrl}}/v2/auth/#/login{{clientName}}</a>"},"hasDeprecatedFontControls":true},{"id":"u_content_3","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_8","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Warning: Temporary passwords are valid for a period of 90 days."},"hasDeprecatedFontControls":true},{"id":"u_content_4","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_9","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Username: <b>{{username}}</b><br>Temporary password: <b>{{password}}</b>"},"hasDeprecatedFontControls":true},{"id":"01pAkbqMg1","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_11","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"<p style=\\"line-height: 140%;\\">As soon as you log in with your temporary password, you can create a password by following the instructions on the login page.</p>","_languages":{}}},{"id":"u_content_5","type":"text","values":{"containerPadding":"10px","anchor":"","fontSize":"14px","textAlign":"left","lineHeight":"140%","linkStyle":{"inherit":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"hideDesktop":false,"displayCondition":null,"_styleGuide":null,"_meta":{"htmlID":"u_content_text_10","htmlClassNames":"u_content_text"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true,"text":"Best regards,"},"hasDeprecatedFontControls":true}],"values":{"_meta":{"htmlID":"u_column_2","htmlClassNames":"u_column"}}}],"values":{"displayCondition":null,"columns":false,"_styleGuide":null,"backgroundColor":"","columnsBackgroundColor":"","backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"padding":"0px","anchor":"","hideDesktop":false,"_meta":{"htmlID":"u_row_2","htmlClassNames":"u_row"},"selectable":true,"draggable":true,"duplicatable":true,"deletable":true,"hideable":true}}],"headers":[],"footers":[],"values":{"_styleGuide":null,"popupPosition":"center","popupWidth":"600px","popupHeight":"auto","borderRadius":"10px","contentAlign":"center","contentVerticalAlign":"center","contentWidth":"500px","fontFamily":{"label":"Arial","value":"arial,helvetica,sans-serif"},"textColor":"#000000","popupBackgroundColor":"#FFFFFF","popupBackgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"cover","position":"center"},"popupOverlay_backgroundColor":"rgba(0, 0, 0, 0.1)","popupCloseButton_position":"top-right","popupCloseButton_backgroundColor":"#DDDDDD","popupCloseButton_iconColor":"#000000","popupCloseButton_borderRadius":"0px","popupCloseButton_margin":"0px","popupCloseButton_action":{"name":"close_popup","attrs":{"onClick":"document.querySelector('.u-popup-container').style.display = 'none';"}},"language":{},"backgroundColor":"#F7F8F9","preheaderText":"","linkStyle":{"body":true,"linkColor":"#0000ee","linkHoverColor":"#0000ee","linkUnderline":true,"linkHoverUnderline":true},"backgroundImage":{"url":"","fullWidth":true,"repeat":"no-repeat","size":"custom","position":"center"},"_meta":{"htmlID":"u_body","htmlClassNames":"u_body"}}},"schemaVersion":17}
            """,
        """                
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
                Welcome to the {{client}} Intranet. You need to click on the following link to have access: <a href='{{applicationBaseUrl}}/v2/auth/#/login{{clientName}}'>{{applicationBaseUrl}}/v2/auth/#/login{{clientName}}</a>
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
            """,
        new Date(), true, MailingTemplateRelatedToEnum.NOTIFICATION, MailTemplateRelatedEventEnum.DEFAULT_USER_PASSWORD,
        relatedMergeTags);

  }
}
