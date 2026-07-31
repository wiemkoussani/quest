import { Component, OnInit } from '@angular/core';
import { isNil } from 'lodash';
import { companyProfileMetricConfig } from '../../models/companyProfileMetricconfig';
import { Window } from 'window-lib';
import { ProfilesService } from '../../services/profiles.service';
import { DeliverableTasksParameters } from 'src/app/deliverables/models/deliverable-tasks-params';
import { noop } from 'rxjs';

@Component({
  selector: 'app-add-company-profile-metric-config',
  templateUrl: './add-company-profile-metric-config.component.html',
  styleUrls: ['./add-company-profile-metric-config.component.css'],
})
export class AddCompanyProfileMetricConfigComponent extends Window implements OnInit {
  configuration: companyProfileMetricConfig;
  parameters: DeliverableTasksParameters;
  dublicatedCompanyProfile: Boolean = false;
  submitted: boolean = false;
  defaultconf: boolean = false;
  constructor(private profileService: ProfilesService) {
    super();
    this.parameters = new DeliverableTasksParameters();
    this.configuration = new companyProfileMetricConfig();
  }

  ngOnInit() {
    console.log(this.data);

    if (!isNil(this.data)) {
      this.configuration = this.data.configuration;
    }
    this.getConfigurationsParameter();
    console.log(this.configuration);
  }

  getConfigurationsParameter() {
    this.profileService.getParameterConfiguration(null).subscribe((res) => {
      this.parameters = res;
    });
  }

  validSave() {
    return (
      !isNil(this.configuration.companyProfile) &&
      this.configuration.templates.length != 0 &&
      this.dublicatedCompanyProfile == false
    );
  }

  verifyCompanyProfileExist(id: number) {
    this.profileService.verifyCompanyProfileExist(id).subscribe((res) => {
      this.dublicatedCompanyProfile = res;
      res == true ? (this.configuration.companyProfile = null) : noop();
    });
  }
  save() {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }

    this.profileService.saveConfiguration(this.configuration).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
