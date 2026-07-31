export class AppConstants {
  public static get BASE_URL(): string {
    return '/quest-pe/v2/erp';
  }
  public static get AUTH_BASE_URL(): string {
    return '/quest-pe/v2/auth';
  }
  public static get INTEGRATION_BASE_URL(): string {
    return '/quest-pe/v2/integration';
  }

  public static get DOCUMENT_BASE_URL_DEV(): string {
    return 'https://questconfig.test.aderivatives.com/api/document/dev/upgrade/v1/';
  }

  public static get DOCUMENT_BASE_URL_PROD(): string {
    return 'https://questconfig.aderivatives.com/api/document/prod/upgrade/v1/';
  }

  public static get COMPONENT_CONFIG_DOCUMENT_ID(): string {
    return 'configComponent';
  }

  public static get ALL_CONFIGURATION_DOCUMENT_ID(): string {
    return 'config';
  }

  public static get TRANSLATION_VISIBILITY_DOC_ID(): string {
    return 'mcp';
  }
}
