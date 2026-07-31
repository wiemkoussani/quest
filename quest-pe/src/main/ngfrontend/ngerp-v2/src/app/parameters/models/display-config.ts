import { DashboardLayout } from '../../reporting-dashboard/models/dashboard-layout';

export class DisplayConfig {
  id?: number;
  reportingType: string;
  dashboardLayout?: DashboardLayout;
  constructor() {}
}
