import { WindowDisplayDirectiveConfiguration } from './window-display-directive-configuration';

export class WindowDisplayConfiguration {
  public get CONTACT_MULTIPLE_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'CONTACT', complexity: 'Multiple' };
  }

  public get CONTACT_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'CONTACT', complexity: 'Singular' };
  }

  public get OTHER_COMPANY_MULTIPLE_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'OTHER_COMPANY', complexity: 'Multiple' };
  }

  public get OTHER_COMPANY_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'OTHER_COMPANY', complexity: 'Singular' };
  }

  public get USER_PROFILE_MULTIPLE_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'USER_PROFILE', complexity: 'Multiple' };
  }

  public get COMPANY_PROFILE_MULTIPLE_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'COMPANY_PROFILE', complexity: 'Multiple' };
  }

  public get INVESTOR_COMPANY_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'INVESTOR_COMPANY', complexity: 'Singular' };
  }

  public get DEAL_COMPANY_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'DEAL_COMPANY', complexity: 'Singular' };
  }

  constructor() {}
}
