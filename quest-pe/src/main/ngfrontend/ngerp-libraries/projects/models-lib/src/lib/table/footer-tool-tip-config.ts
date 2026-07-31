import { PipeTransform } from '@angular/core';

/**
 * config for the footer tooltip
 */
export interface FooterToolTipConfig {
  toolTipFormatter: PipeTransform;
  toolTipTransformerParam: string;
}
