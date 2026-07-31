import { FooterToolTipConfig } from './footer-tool-tip-config';
import { FooterFieldConfig } from './footer-field-config';

/**
 * the footer may contain config for the footer and the tooltip
 */
export interface FooterConfig {
  toolTipConfig: FooterToolTipConfig;
  fieldConfig: Partial<FooterFieldConfig>;
}
