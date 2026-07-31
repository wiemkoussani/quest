import { TreeNode } from 'primeng/api';
import { OverviewFieldsState } from '../overview-fields-state';
import { OverviewIcApprovalDto } from './overview-ic-approval';

export class IcApprovalSectionData {
  dealId: number;
  companyId: number;
  overviewIcApproval: OverviewIcApprovalDto;
  overviewFieldsState: OverviewFieldsState;
  icApprovalInstrumentTypes: any[] = [];
  configurableFieldsMap: Map<String, any> = new Map<String, any>();
  icApprovalTree: TreeNode[] = [];
  isCoIcApproval: boolean;
  exchangeRate: number;
  field: string;
  readOnly: boolean;
  isReadOnlyAccessRights: boolean;
  fund: any;

  constructor() {}
}
