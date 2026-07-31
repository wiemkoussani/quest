export class Role {
  id: number;
  disabled: boolean;
  roleDto: String;
  operations: any[];
  committeeOperations: any[];
  emailBlackList: any[];
  phoneBlackList: any[];
  documentBlackList: any[];
  roleObj: any;
  roleType: any;
  team: any;
  offices: any[];
  funds: any[];
  staticRoles: any[];
  deals: any[];
  positions: any[];
  hasCategory: boolean[];
  metricOperations: any[];

  convertRole(entity): Role {
    let role: Role = new Role();
    role.id = entity.id;
    role.disabled = entity.disabled;
    role.roleDto = entity.roleDto;
    role.operations = entity.operations;
    role.roleType = entity.roleType;
    entity.emailBlackList.forEach((user) => {
      user.name = `${user.firstName} ${user.lastName}`;
      role.emailBlackList.push(user);
    });
    entity.phoneBlackList.forEach((user) => {
      user.name = `${user.firstName} ${user.lastName}`;
      role.phoneBlackList.push(user);
    });
    entity.documentBlackList.forEach((user) => {
      user.name = `${user.firstName} ${user.lastName}`;
      role.documentBlackList.push(user);
    });
    role.offices = entity.offices;
    role.funds = entity.funds;
    role.staticRoles = entity.staticRoles;
    role.deals = entity.deals;
    role.positions = entity.positions;
    role.committeeOperations = entity.committeeOperations;
    role.metricOperations = entity.metricOperations;
    return role;
  }

  constructor() {
    this.emailBlackList = [];
    this.phoneBlackList = [];
    this.documentBlackList = [];
    this.offices = [];
    this.funds = [];
    this.staticRoles = [];
    this.deals = [];
    this.roleObj = { label: 'Static', value: 'STATIC' };
    this.hasCategory = [];
    this.positions = [];
    this.committeeOperations = [];
  }
}
