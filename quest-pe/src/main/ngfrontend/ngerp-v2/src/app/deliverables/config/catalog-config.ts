import { WindowConfig, WindowUtil } from 'window-lib';

export const CATALOG_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(56.5, 680, 1360),
  // width:950,
  title: 'Catalog',
};
export const ADD_METRIC_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 500, 750),
  title: 'Add metric',
};

export const ADD_SECTION_NAME_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 200, 300),
  title: 'Add name',
};
export const EDIT_SECTION_NAME_CONFIG: WindowConfig = {
  width: WindowUtil.getWidth(40, 200, 300),
  title: 'Edit name',
};
