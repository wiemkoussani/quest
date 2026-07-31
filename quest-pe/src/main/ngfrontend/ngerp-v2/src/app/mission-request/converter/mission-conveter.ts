import { Mission } from '../models/Mission';
import { MissionLabel } from 'models-lib';

export class MissionConverter {
  constructor() {}
  toMissionLabel(mission: Mission): MissionLabel {
    let missionLabel = new MissionLabel();
    if (mission.id != null) missionLabel.id = mission.id;
    if (mission.label != null) {
      missionLabel.label = mission.label;
    }

    return missionLabel;
  }
}
