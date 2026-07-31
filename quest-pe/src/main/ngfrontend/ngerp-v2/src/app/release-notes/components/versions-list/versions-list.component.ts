import { Component, OnInit } from '@angular/core';
import { ReleaseNotesService } from '../../services/release-notes.service';
import { BuildInfo } from '../../models/buildInfo';
import { WindowService, WindowConfigService, INTRO_CONFIG_ADMINISTRATION } from 'window-lib';
import { LARGE, SMALL } from 'utils-lib';

import { VersionDetailsComponent } from '../version-details/version-details.component';
import { ReleaseNotesDetailsComponent } from '../release-notes-details/release-notes-details.component';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-versions-list',
  templateUrl: './versions-list.component.html',
  styleUrls: ['./versions-list.component.css'],
})
export class VersionsListComponent implements OnInit {
  builds: BuildInfo[] = [];

  translationData: any;

  constructor(
    private releaseNotesService: ReleaseNotesService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translate: TranslateService,
  ) {}

  ngOnInit(): void {
    this.getTranslationData();
    this.getDeltas();
  }

  getDeltas() {
    this.releaseNotesService.getDeltas().subscribe((data) => {
      data.forEach((build) => {
        if (build.visibleForClient) this.builds.push(build);
      });
      this.builds.sort((a, b) => (a.buildTime < b.buildTime ? 1 : -1));
    });
  }

  getTranslationData() {
    this.translationData = this.translate.instant('RELEASE_NOTES');
  }

  openVersion(build) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.releaseNoteDetail;
    let data = {
      build,
    };
    this.windowService.openWindow(
      VersionDetailsComponent,
      data,
      this.windowConfigService.createConfig(windowConf, this.translationData.VERSION_DETAILS),
    );
  }

  openReleaseNotesInternalWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.releaseNoteInternal;
    this.windowService.openWindowDeprecated(
      ReleaseNotesDetailsComponent,
      null,
      this.windowConfigService.createConfig(windowConf, 'Release Notes'),
    );
  }
}
