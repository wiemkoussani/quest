import { CashflowParametersConfiguration } from './Cashflow-parameters-configuration';

export class CashflowFieldsConfiguration {
  id: number;
  label: string;
  transactionNatureParameters: CashflowParametersConfiguration[] = [];
  transactionNatureByParameter: Map<string, CashflowParametersConfiguration> = new Map<
    string,
    CashflowParametersConfiguration
  >();
  dataMap: Map<string, CashflowParametersConfiguration> = new Map<string, CashflowParametersConfiguration>();

  constructor() {}
}
