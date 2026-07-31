import { WindowConfig, WindowUtil } from 'window-lib';

export const DEAL_SNAPSHOT_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(80, 900, 1600),
  // width:1600,
  title: 'Deal snapshots by status',
};

export const FUNDRAISING_SNAPSHOT_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(80, 800, 1600),
  // width:950,
  title: 'FundRaising opportunities by status',
};

export const PERCENTAGE_DISTRIBUTION_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(30, 550, 700),
};
