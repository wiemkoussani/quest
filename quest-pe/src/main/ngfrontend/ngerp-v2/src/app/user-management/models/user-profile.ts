import { CustomWorkflow } from 'models-lib';

export class UserProfile {
  firstName: string;
  lastName: string;
  userName: string;
  email: string;
  currentPassword: string;
  newPassword: string;
  confirmedPassword: string;
  language: string;
  customWorkflow: CustomWorkflow;
  lockScreenEnabled: boolean = false;
  lockScreenInactivityDuration: number;
  constructor() {}
}
