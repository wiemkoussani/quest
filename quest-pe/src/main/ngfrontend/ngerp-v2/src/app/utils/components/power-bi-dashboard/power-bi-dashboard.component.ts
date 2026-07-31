import { Component, OnInit, OnDestroy } from '@angular/core';
import * as pbi from 'powerbi-client';
import { PowerBiService } from './services/power-bi.service';
import { FullScreenUtilsService } from '../../services/full-screen-utils.service';
import { TranslateService } from '@ngx-translate/core';
import { PowerBiConfigComponent } from './power-bi-config/power-bi-config.component';
import { ADD_ACTIVITY_CONFIG } from 'src/app/crm-activity/crm-activity.config';
import { WindowConfigService, WindowService } from 'window-lib';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { PermissionService } from '../../services/permission.service';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

declare var powerbi: any;

export type EmbedMode = 'sdk' | 'iframe';

@Component({
  selector: 'app-power-bi-dashboard',
  templateUrl: './power-bi-dashboard.component.html',
  styleUrls: ['./power-bi-dashboard.component.css'],
})
export class PowerBiDashboardComponent implements OnInit, OnDestroy {
  config: any;
  isFullScreen: boolean = false;
  dashboardMessage: any;
  submitted: boolean = false;
  isDashboardLoadRelatedError = false;

  embedMode: EmbedMode = 'sdk';
  safeIframeUrl: SafeResourceUrl | null = null;
  private embedInstance: pbi.Embed | null = null;

  constructor(
    private powerBiService: PowerBiService,
    private fullScreenUtilsService: FullScreenUtilsService,
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private sanitizer: DomSanitizer,
    private permissionService: PermissionService,
  ) {}

  ngOnInit(): void {
    this.translateService.get('DASHBOARD').subscribe((res) => {
      this.dashboardMessage = res;
    });
    this.loadDashboard();
  }

  loadDashboard(): void {
    document.addEventListener('fullscreenchange', this.onFullScreenChange.bind(this));

    const iframeUrl$ = this.powerBiService.getIframeUrl().pipe(
      map((res) => (res?.iframeUrl && this.isPowerBiUrl(res.iframeUrl) ? res.iframeUrl : null)),
      catchError(() => of(null)),
    );
    const config$ = this.powerBiService.getConfig().pipe(
      map((config) => ({ config, error: null })),
      catchError((error) => of({ config: null, error })),
    );

    forkJoin([iframeUrl$, config$]).subscribe(([iframeUrl, configResult]) => {
      this.safeIframeUrl = iframeUrl ? this.sanitizer.bypassSecurityTrustResourceUrl(iframeUrl) : null;
      this.config = configResult.config;

      if (configResult.error) {
        console.warn('[PowerBI] Service Principal config fetch (getembedinfo) FAILED — will only matter if Master User also fails:', configResult.error);
      }

      this.isDashboardLoadRelatedError = false;
      this.renderCurrentMode();
    });
  }

  switchMode(mode: EmbedMode): void {
    if (this.embedMode === mode) return;
    this.embedMode = mode;

    if (mode === 'sdk') {
      const container = document.getElementById('reportContainer');
      if (container) {
        powerbi.reset(container);
      }
      this.embedInstance = null;
      this.embedReport();
    }
  }

  private renderCurrentMode(): void {
    if (this.embedMode === 'sdk') {
      this.embedReport();
    }
  }

  embedReport(): void {
    const embedContainer = document.getElementById('reportContainer');
    if (!embedContainer) return;

    console.info('[PowerBI] Approach 1/3 — RLS embed token (Service Principal, Master User fallback server-side): requesting...');
    this.powerBiService.getEmbedToken().subscribe({
      next: (response) => {
        const config: pbi.IEmbedConfiguration = {
          type: 'report',
          id: response.reportId,
          embedUrl: response.embedUrl,
          accessToken: response.token,
          tokenType: pbi.models.TokenType.Embed,
          permissions: pbi.models.Permissions.All,
        };
        this.embedInstance = powerbi.embed(embedContainer, config);
        this.isDashboardLoadRelatedError = false;
        console.info('[PowerBI] Approach 1/3 — RLS embed token: SUCCEEDED');
      },
      error: (err) => {
        console.error('[PowerBI] Approach 1/3 — RLS embed token: FAILED (both Service Principal and Master User failed server-side)', err);
        this.tryServicePrincipalFallback(embedContainer);
      },
    });
  }

  private tryServicePrincipalFallback(embedContainer: HTMLElement): void {
    if (!this.config) {
      console.error('[PowerBI] Approach 2/3 — Service Principal (non-RLS): SKIPPED (no config — getembedinfo did not return data)');
      this.fallbackToIframeOrError();
      return;
    }
    try {
      const config: pbi.IEmbedConfiguration = {
        type: 'report',
        id: this.config.embedReports[0].reportId,
        embedUrl: this.config.embedReports[0].embedUrl,
        accessToken: this.config.embedToken,
        tokenType: pbi.models.TokenType.Embed,
        permissions: pbi.models.Permissions.All,
      };
      this.embedInstance = powerbi.embed(embedContainer, config);
      this.isDashboardLoadRelatedError = false;
      console.info('[PowerBI] Approach 2/3 — Service Principal (non-RLS): SUCCEEDED');
    } catch (fallbackErr) {
      console.error('[PowerBI] Approach 2/3 — Service Principal (non-RLS): FAILED', fallbackErr);
      this.fallbackToIframeOrError();
    }
  }

  private fallbackToIframeOrError(): void {
    if (this.safeIframeUrl) {
      console.info('[PowerBI] Approach 3/3 — iFrame: SUCCEEDED (switching to iFrame mode)');
      this.embedMode = 'iframe';
      this.isDashboardLoadRelatedError = false;
    } else {
      console.error('[PowerBI] Approach 3/3 — iFrame: FAILED (no iFrame URL configured). All approaches exhausted.');
      this.isDashboardLoadRelatedError = true;
      this.embedErrorMsg();
    }
  }

  embedErrorMsg(): void {
    const reportContainer = document.getElementById('reportContainer');
    if (reportContainer) {
      reportContainer.style.backgroundColor = 'gray';
      reportContainer.style.display = 'flex';
      reportContainer.style.justifyContent = 'center';
      reportContainer.style.alignItems = 'center';
      const messageElement = document.createElement('p');
      messageElement.textContent = this.dashboardMessage?.ERROR_MESSAGE;
      messageElement.style.color = 'white';
      messageElement.style.fontSize = '20px';
      messageElement.style.textAlign = 'center';
      reportContainer.appendChild(messageElement);
    }
  }

  fullScreen(): void {
    if (!this.embedInstance) return;
    if (!this.isFullScreen) {
      this.embedInstance.fullscreen();
      this.isFullScreen = true;
    } else {
      this.embedInstance.exitFullscreen();
      this.isFullScreen = false;
    }
  }

  onFullScreenChange(): void {
    this.isFullScreen = !!document.fullscreenElement;
  }

  openPowerBiConfig(): void {
    this.windowService
      .openWindowDeprecated(
        PowerBiConfigComponent,
        null,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, 'Power Bi Configuration'),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe(() => {
          this.loadDashboard();
        });
      });
  }

  private isPowerBiUrl(url: string): boolean {
    try {
      const parsed = new URL(url);
      return parsed.protocol === 'https:' && parsed.hostname.endsWith('powerbi.com');
    } catch {
      return false;
    }
  }

  hasPermission(operation: string): boolean {
    return this.permissionService.hasPermission(operation);
  }

  ngOnDestroy(): void {
    document.removeEventListener('fullscreenchange', this.onFullScreenChange.bind(this));
    const container = document.getElementById('reportContainer');
    if (container) {
      powerbi.reset(container);
    }
    this.embedInstance = null;
  }
}
