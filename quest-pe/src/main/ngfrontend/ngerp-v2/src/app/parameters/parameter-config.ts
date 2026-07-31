import { WindowUtil, WindowConfig } from 'window-lib';
import { SelectItem } from 'primeng/api';

export const ADD_PARAMETER_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(10, 480, 550),
  title: '',
};

export const PARAMETER_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'CONFIGURATION',
};

export const DELETE_CONFIGURATION_RELATED_ENTITES: string[] = ['FUND', 'DEAL', 'DEAL_DOCUMENTS'];

export const IP_RESTRICTION_STRATEGY: SelectItem[] = [
  { label: 'All', value: 'ALL' },
  { label: 'Allow', value: 'ALLOW' },
  { label: 'Deny', value: 'DENY' },
];
