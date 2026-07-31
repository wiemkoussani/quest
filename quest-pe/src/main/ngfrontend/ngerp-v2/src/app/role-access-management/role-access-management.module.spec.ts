import { RoleAccessManagementModule } from './role-access-management.module';

describe('RoleAccessManagementModule', () => {
  let roleAccessManagementModule: RoleAccessManagementModule;

  beforeEach(() => {
    roleAccessManagementModule = new RoleAccessManagementModule();
  });

  it('should create an instance', () => {
    expect(roleAccessManagementModule).to.exist;
  });
});
