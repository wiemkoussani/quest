import { WindowConfig, WindowUtil } from 'window-lib';

export const OPERATION_DETAILS_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(60, 700, 1000),
  title: 'Operation Details',
};

export const ROLE_DIALOG_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(30, 200, 500),
  title: 'Add Roles',
};
