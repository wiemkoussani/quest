import { ComponentType } from '@angular/cdk/portal';
import { InjectionToken } from '@angular/core';

export const CREATE_DEAL_COMPANY_DASHBOARD_TOKEN: InjectionToken<ComponentType<any>> = new InjectionToken<
  ComponentType<any>
>('CREATE_DEAL_COMPANY_DASHBOARD_TOKEN');
