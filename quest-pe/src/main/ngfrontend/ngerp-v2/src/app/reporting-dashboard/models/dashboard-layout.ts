import { CustomGridsterComponent } from './custom-gridster-component';

export class DashboardLayout {
  id: number;
  name: string;
  lastModifiedDate: Date;
  adminId: number;
  gridsterComponents: CustomGridsterComponent[] = [];
  reportingType: number;
  reportingFilter: any;
  description: string;
}
