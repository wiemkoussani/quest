import { WindowDisplayDirectiveConfiguration } from '../models/window-display-directive-configuration';

export class WindowDisplayConfiguration {
  constructor() {}
  public get CONTACT_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'CONTACT', complexity: 'Singular' };
  }

  public get OTHER_COMPANY_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'OTHER_COMPANY', complexity: 'Singular' };
  }

  public get INVESTOR_COMPANY_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'INVESTOR_COMPANY', complexity: 'Singular' };
  }

  public get DEAL_COMPANY_SINGULAR_CONFIG(): WindowDisplayDirectiveConfiguration {
    return { type: 'DEAL_COMPANY', complexity: 'Singular' };
  }
}
