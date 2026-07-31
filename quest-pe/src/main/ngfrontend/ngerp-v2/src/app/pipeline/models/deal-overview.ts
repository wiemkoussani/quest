import { Status } from 'models-lib';

export class DealOverview {
  id: number;
  cofund: any;
  cofunds: any;
  company: any;
  dead: boolean;
  dealStatus: Status;
  followOnDeal: any;
  fund: any;
  hasFollowOn: boolean;
  investmentType: string;
  onHold: boolean;
  reasonOfRejection: Text;
  requestedStatus: any;
  dynamicLifeCycle: any;
  inPortfolio: boolean;
  coInvForkStatus: boolean;
  nextStatusList: Status[] = [];

  constructor() {}
}
