import { Region } from './region';
import { SubRegion } from './sub-region';

export class Location {
  id: number;

  name: String;

  subRegion: SubRegion;

  region: Region;

  constructor() {
    this.name = '';
  }
}
