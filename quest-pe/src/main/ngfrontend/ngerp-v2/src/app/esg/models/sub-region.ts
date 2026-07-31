import { Country } from './country';

export class SubRegion {
  active: boolean;

  id: number;

  name: string;

  countries: Array<Country>;
}
