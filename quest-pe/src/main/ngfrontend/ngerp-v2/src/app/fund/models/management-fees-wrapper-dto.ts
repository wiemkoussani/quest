import { ManagementFeesConfiguration } from './management-fees-configuration';

export class ManagementFeesWrapperDto {
  fundId: number;
  configurationsDto: ManagementFeesConfiguration[];

  constructor() {
    this.configurationsDto = [];
  }
}
