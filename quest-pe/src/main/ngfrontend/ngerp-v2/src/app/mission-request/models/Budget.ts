import { Parameter } from 'models-lib';
import { OtherReservation } from './OtherReservation';
import { TransportReservation } from './TransportReservation';
export class Budget {
  id: number;
  label: string;
  category: Parameter;
  description: string;
  value: number;
  currency: any;
  treservation: TransportReservation;
  oreservation: OtherReservation;
  oreservation_id: number;
  treservation_id: number;
}
export const CurrencyConversionRates = {
  EUR: 1, // Euro to Euro (1:1)
  USD: 0.92, // Example conversion rates
  TND: 0.3,
  MAD: 0.093,
  DZD: 0.0067,
  NGN: 0.0012,
  KES: 0.0064,
  DT: 0.3,
  NAIRA: 0.0012,
  XOF: 0.0015,
  MZN: 0.014,
  ZMW: 0.047,
  RWF: 0.00077,
  TZS: 0.00037,
  UGX: 0.00025,
  MGA: 0.0002,
  GHS: 0.081,
  EGP: 0.03,
  FCFA: 0.0015,
  GNF: 0.00011,
  KMF: 0.002,
  MUR: 0.02,
  XAF: 0.0015,
  MRU: 0.024,
  // ... other conversion rates
};
