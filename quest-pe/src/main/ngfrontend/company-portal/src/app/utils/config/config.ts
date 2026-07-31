import { WindowConfig } from 'window-lib';
import { WindowUtil } from './window-util';

export const SMALL_WIDTH_WINDOW: WindowConfig = {
  width: 550,
};
export const MEDIUM_WIDTH_WINDOW: WindowConfig = {
  width: 900,
};

export const CATALOG_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(56.5, 680, 1360),
  // width:950,
  title: 'Catalog',
};

export const WINDOW_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(50, 900, 1900),
};
export const PROPERTIES_WINDOWS: WindowConfig = {
  width: 400,
};

export const SMALL: WindowConfig = {
  width: WindowUtil.percentageToWidth(34),
};

export const LARGE: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
};
