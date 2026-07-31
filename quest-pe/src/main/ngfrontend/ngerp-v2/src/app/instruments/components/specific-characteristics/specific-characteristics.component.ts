import { Component, Input, OnInit } from '@angular/core';
import { InstrumentInfo } from '../../models/instrumentInfo';
import { Preference } from '../../models/preference';
import { Convertible } from '../../models/convertible';
import { Participatory } from '../../models/participatory';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';

@Component({
  selector: 'app-specific-characteristics',
  templateUrl: './specific-characteristics.component.html',
  styleUrls: ['./specific-characteristics.component.css'],
})
export class SpecificCharacteristicsComponent implements OnInit {
  preferences: string = 'no';
  convertibles: string = 'no';
  participatories: string = 'no';

  @Input()
  instrumentInfo: InstrumentInfo = new InstrumentInfo();

  constructor(public featureToggleService: FeatureToggleService) {}

  ngOnInit(): void {
    if (this.instrumentInfo.preference != null) {
      this.preferences = 'yes';
    }
    if (this.instrumentInfo.convertible != null) {
      this.convertibles = 'yes';
    }
    if (this.instrumentInfo.participatory != null) {
      this.participatories = 'yes';
    }
  }

  updateSpecificCharacteristics() {
    if (this.preferences == 'no') {
      this.instrumentInfo.preference = null;
    }
    if (this.convertibles == 'no') {
      this.instrumentInfo.convertible = null;
    }
    if (this.participatories == 'no') {
      this.instrumentInfo.participatory = null;
    }
  }

  updatePreference() {
    if (this.preferences === 'yes' && this.instrumentInfo.preference == null) {
      this.instrumentInfo.preference = new Preference();
    }
  }

  updateConvertible() {
    if (this.convertibles === 'yes' && this.instrumentInfo.convertible == null) {
      this.instrumentInfo.convertible = new Convertible();
    }
  }

  updateParticipatory() {
    if (this.participatories === 'yes' && this.instrumentInfo.participatory == null) {
      this.instrumentInfo.participatory = new Participatory();
    }
  }

  isActionType() {
    return (
      (!isNil(this.instrumentInfo.instrumentType) &&
        this.instrumentInfo.instrumentType.toString() == 'ACTION') ||
      this.instrumentInfo.instrumentType.toString() == 'INVEST_VEHICLE_ACTION'
    );
  }
}
