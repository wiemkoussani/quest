import { Component, Input, OnInit } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { Window } from 'window-lib';
import { ARModule } from '../../models/module';
import { AccessRightsModuleEnum, ModuleKeyToEnumMap } from '../../models/module.enum';

@Component({
  selector: 'app-default-access-rights',
  templateUrl: './default-access-rights.component.html',
  styleUrls: ['./default-access-rights.component.css'],
})
export class DefaultAccessRightsComponent extends Window implements OnInit {
  @Input() currentModule: ARModule;
  currentModuleEnum;
  translationData: any;

  constructor(public featureToggleService: FeatureToggleService, private translateService: TranslateService) {
    super();
  }

  ngOnInit(): void {
    this.currentModule = this.currentModule ?? this.data.module;
    this.currentModuleEnum = this.currentModule.name;
    this.translateService.get('ACCESS_RIGHTS').subscribe((res) => {
      this.translationData = res;
    });
  }

  getFirstColumnLabel() {
    if (this.isActivityModule()) {
      return this.translationData.INTERNAL_PARTICIPANTS;
    } else if (this.isCommitteeModule()) {
      return this.translationData.PERMANENT_MEMBER;
    }
    return this.translationData.OWNER;
  }

  getSecondColumnLabel() {
    if (this.isCommitteeModule()) {
      return this.translationData.NON_PERMANENT_MEMBER;
    }
    return this.translationData.FUND_TEAM;
  }

  getThirdColumnLabel() {
    if (this.isCommitteeModule()) {
      return this.translationData.NON_PERMANENT_MEMBER;
    }
    return this.translationData.DEAL_TEAM;
  }

  isFundModule(): boolean {
    return ModuleKeyToEnumMap[this.currentModule.name] == AccessRightsModuleEnum.FUND;
  }

  isActivityModule(): boolean {
    return ModuleKeyToEnumMap[this.currentModule.name] == AccessRightsModuleEnum.ACTIVITY;
  }

  isCommitteeModule(): boolean {
    return ModuleKeyToEnumMap[this.currentModule.name] == AccessRightsModuleEnum.COMMITTEE;
  }

  getForthColumnLabel() {
    return this.translationData.PUBLIC;
  }
}
