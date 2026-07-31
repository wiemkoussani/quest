export class UserProfile {
  id: number;
  name: string;
  description: string;
  roles: { id: number; label: string; type: string }[];
  constructor() {
    this.roles = [];
    this.description = '';
  }
}
