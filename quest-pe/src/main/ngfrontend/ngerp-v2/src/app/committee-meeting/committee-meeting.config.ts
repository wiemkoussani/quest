import { WindowConfig, WindowUtil } from 'window-lib';

export const COMMITTEECONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'Committee List',
};

export const COMMITTEETOPICCONFIG: WindowConfig = {
  width: WindowUtil.getWidth(70, 600, 1000),
  title: 'Follow up',
};

export const INVESTMENT_MEMBERSHIP_CONFIG: WindowConfig = {
  width: 600,
  title: 'Investment Committee Membership',
};

export const EXECUTIVE_MEMBERSHIP_CONFIG: WindowConfig = {
  width: 600,
  title: 'Executive Committee Membership',
};

export const COMMITTEE_ADD_CONFIG: WindowConfig = {
  width: 600,
  title: 'Add Committee Meeting',
};

export const COMMITTEE_PROFILE_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(70, 1200, 1900),
  title: '',
};

export const FOLLOWUP_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'Add Follow Up',
};

export const SIGNATURE_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(70, 1000, 1900),
};

export const PRESENCE_FORM_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
};

export const COMMITTEE_TYPES: any[] = [{ value: 'Investment' }, { value: 'Executive' }];

export const FOLLOW_UP_STATUS: any[] = [{ value: 'Ongoing' }, { value: 'Onhold' }, { value: 'Completed' }];
