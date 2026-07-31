/**
 * config for header
 */
export interface HeaderConfig {
  templates: string[];
  content: string;
  plusButtonClicked?: boolean;
  icon?: string;
}
export interface SpecialHeaderConfig {
  specialTemplates: { name: string; visible: boolean }[];
  content: string;
  expanded?: boolean;
  icon?: string;
}
