import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { SiteLocation } from '../../models/site-location';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { Parameter } from '../../models/parameter';

@Component({
  selector: 'app-add-site',
  templateUrl: './add-site.component.html',
  styleUrls: ['./add-site.component.css'],
})
export class AddSiteComponent implements OnInit {
  @Input() data: {
    site: SiteLocation;
    parameters: Parameter[];
  };
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  submitted: Boolean = false;
  site: SiteLocation; //=new SiteLocation();//any={id:null, siteLocation:"" , kmFromCapital:null};

  constructor(public featureToggleService: FeatureToggleService) {}

  ngOnInit() {
    this.site = isNil(this.data.site) ? new SiteLocation() : this.data.site;
    console.log(this.site);
  }

  save(invalidForm: Boolean) {
    // this.user.roles.length != 0 ? this.user.roles = [...this.getRoleStringList(this.user.roles)]:noop();
    this.submitted = true;
    if (invalidForm) {
      return;
    }
    if (!isNil(this.site.siteLocation) && this.site.siteLocation.length > 0) {
      console.log('before data change==>', this.site);
      this.dataChangeEvent.emit(this.site);
      this.closeEvent.emit();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
