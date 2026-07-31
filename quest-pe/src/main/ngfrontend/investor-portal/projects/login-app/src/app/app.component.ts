import { Component, OnInit, AfterViewChecked } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FeatureToggleService } from '../../../../src/app/shared/services/feature-toggle.service';
import { CssService } from '../../../../src/app/shared/services/css.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css', './app.quest-config.component.css'],
})
export class AppComponent implements OnInit {
  title = 'app';
  tokenId: any;
  logoUrl: string;
  loginUrl: string;
  cssData: CssLoginConfig[] = [];

  constructor(
    private route: ActivatedRoute,
    public featureToggleService: FeatureToggleService,
    private cssService: CssService,
  ) {}

  ngOnInit(): void {
    //console.log("*******route url==>",this.route)
    this.tokenId = this.getParameterByName('tokenId');
    this.cssData = Object.values(this.cssService.getcssLoginConfig());
    this.loginUrl = this.cssData.find((element) => element.id == 'imageLoginPath').value;
    this.logoUrl = this.cssData.find((element) => element.id == 'logoLoginPath').value;
  }

  getParameterByName(name, url?): string {
    if (!url) url = window.location.href;
    name = name.replace(/[\[\]]/g, '\\$&');
    var regex = new RegExp(`[?&]${name}(=([^&#]*)|&|#|$)`),
      results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';
    return decodeURIComponent(results[2].replace(/\+/g, ' '));
  }
}

export interface CssLoginConfig {
  id: string;
  value: string;
}
