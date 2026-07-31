import { Component, OnInit, AfterViewChecked } from '@angular/core';
import { SessionService } from './services/session.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { CssService } from 'src/app/utils/services/css.service';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css', './app.quest-config.component.css'],
})
export class AppComponent implements OnInit {
  title = 'app';
  isHidden: boolean = true;
  cssData: CssLoginConfig[] = [];
  loginUrl: string;
  logoUrl: string;

  constructor(
    private sessionService: SessionService,
    public featureToggleService: FeatureToggleService,
    public cssService: CssService,
  ) {}

  ngOnInit() {
    this.sessionService.hasSession().subscribe({
      next: (url) => (window.location.href = url.url),
      error: () => {
        this.isHidden = false;
      },
    });
    this.cssData = Object.values(this.cssService.getcssLoginConfig());
    this.loginUrl = this.cssData.find((element) => element.id == 'imageLoginPath').value;
    this.logoUrl = this.cssData.find((element) => element.id == 'logoLoginPath').value;
  }
}

export interface CssLoginConfig {
  id: string;
  value: string;
}
