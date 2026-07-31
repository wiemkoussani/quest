import { APSItem } from './APSItem';

export class APSValuation {
  id: number;
  bioConvAndSustNatResMan: APSItem = new APSItem();
  commHealthSafeSec: APSItem = new APSItem();
  culturalHeritage: APSItem = new APSItem();
  indigenousPeoples: APSItem = new APSItem();
  labAndworkCond: APSItem = new APSItem();
  landAquiAndInvolReset: APSItem = new APSItem();
  pollPrevent: APSItem = new APSItem();
  socialAndEnvirAssess: APSItem = new APSItem();
}
