import { AccessRightsModuleEnum } from './module.enum';
import { Privilege } from './privilege';

export class ARModule {
  id: number;
  name: AccessRightsModuleEnum;
  ownerPrivilege: Privilege;
  fundTeamPrivilege: Privilege;
  dealTeamPrivilege: Privilege;
  publicPrivilege: Privilege;
  subModuleSet: any[];
}
