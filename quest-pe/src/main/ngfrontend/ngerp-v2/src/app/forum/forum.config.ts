import { WindowConfig, WindowUtil } from 'window-lib';
export const ADD_CATEGORY_CONFIG: WindowConfig = {
  width: 300,
  title: 'New Category',
};
export const MEDIUM: WindowConfig = {
  width: WindowUtil.percentageToWidth(46),
};
export const ADD_ANSWER_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(40),
  title: 'New Comment',
};
export const ADD_QUESTION_CONFIG: WindowConfig = {
  width: 300,
  title: 'New Post',
};
