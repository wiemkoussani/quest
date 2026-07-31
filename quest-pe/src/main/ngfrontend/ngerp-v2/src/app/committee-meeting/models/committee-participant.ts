import { UserManagement } from 'models-lib';

export class CommitteeParticipant {
  user: UserManagement;
  permanent: boolean;

  newUser: boolean = false;

  constructor() {}
}
