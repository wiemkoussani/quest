import { Component, OnInit } from '@angular/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SessionService } from './services/session.service';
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
    // Routes reached from links (reset/default password) must render even when an active session exists
    if (this.isPasswordRoute()) {
      this.isHidden = false;
    } else {
      this.sessionService.hasSession().subscribe({
        next: (url) => (window.location.href = url.url),
        error: () => {
          this.isHidden = false;
        },
      });
    }
    this.cssData = Object.values(this.cssService.getcssLoginConfig());
    this.loginUrl = this.cssData.find((element) => element.id == 'imageLoginPath').value;
    this.logoUrl = this.cssData.find((element) => element.id == 'logoLoginPath').value;
  }

  private isPasswordRoute(): boolean {
    const hash = window.location.hash;
    return hash.includes('reset-password') || hash.includes('default-password');
  }
}

export interface CssLoginConfig {
  id: string;
  value: string;
}
