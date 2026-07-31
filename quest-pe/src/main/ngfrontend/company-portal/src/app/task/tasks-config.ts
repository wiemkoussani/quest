import { WindowConfig, WindowUtil } from 'window-lib';

export const TASKS_LIST_CONFIG: WindowConfig = {
  width: 700,
  title: 'Tasks',
};

export const TEMPLATE_TASK_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'Task validation',
};

export const TASKS_HISTORY_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(30),
  title: 'Metric Tasks',
};
export const TASKS_STATUS_HISTORY_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(20),
  title: 'Status History',
};

export const TEMPLATE_METRICS_LIST_CONFIG: WindowConfig = {
  width: WindowUtil.percentageToWidth(80),
  title: 'Metrics List',
};
