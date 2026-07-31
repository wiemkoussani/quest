import { Component, OnInit } from '@angular/core';
import { ReleaseNotesService } from '../../services/release-notes.service';
import { BuildInfo } from '../../models/buildInfo';
import { GitCommitInfo } from '../../models/gitCommitInfo';
import { DatePipe } from '@angular/common';
import { WindowService, WindowConfigService, ConfirmationDialogService, INTRO_CONFIG_ADMINISTRATION } from 'window-lib';
import { BuildDetailsComponent } from '../build-details/build-details.component';
import { SMALL } from 'utils-lib';
import { CommitDetailsComponent } from '../commit-details/commit-details.component';
import { GItCommitTypeEnum } from '../../models/GItCommitTypeEnum';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-release-notes-details',
  templateUrl: './release-notes-details.component.html',
  styleUrls: ['./release-notes-details.component.css'],
})
export class ReleaseNotesDetailsComponent implements OnInit {
  deltas: BuildInfo[] = [];
  selectedDate: any;
  allBuilds: any[];
  selectedBuild: BuildInfo = new BuildInfo();
  selectedCommit: GitCommitInfo = new GitCommitInfo();
  tags: string[] = [];
  selectedTag: string;
  fixCommits = [];
  featCommits = [];
  otherCommits = [];

  dateFilteredBuilds: any[] = [];
  translationData: any;
  static FR_RELEASE_NOTES_translateData = {
    BUILD_DETAILS: 'Details du Build',
    COMMIT_DETAILS: 'Details du Commit',
    CONFIRMATION_TO_MERGE_BUILDS:
      'Voulez-vous vraiment fusionner les commits de cette build avec celles de la build plus récente?',
    VERSION_DETAILS: 'Details de la Version',
  };
  static EN_RELEASE_NOTES_translateData = {
    BUILD_DETAILS: 'Build Details',
    COMMIT_DETAILS: 'Commit Details',
    CONFIRMATION_TO_MERGE_BUILDS:
      'Would You really want to merge the commits of this build with those of the more recent build?',
    VERSION_DETAILS: 'Version Details',
  };

  constructor(
    private releaseNotesService: ReleaseNotesService,
    private datePipe: DatePipe,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private translate: TranslateService,
  ) {}

  async ngOnInit() {
    this.getTranslationData();
    this.releaseNotesService.getTags().subscribe((data) => (this.tags = data));
    await this.getDeltas();
  }

  getDeltas() {
    this.releaseNotesService.getDeltas().subscribe((deltas) => {
      let sortedBuilds = deltas.sort((a, b) => (a.buildTime < b.buildTime ? 1 : -1));
      this.deltas = sortedBuilds;
      this.allBuilds = sortedBuilds;
    });
  }

  getTranslationData() {
    this.translationData = this.translate.instant('RELEASE_NOTES');
  }
  getCommitsByType(selectedBuild) {
    this.fixCommits = [];
    this.featCommits = [];
    this.otherCommits = [];
    selectedBuild.commits.forEach((commit) => {
      switch (commit.type) {
        case 'FIX':
          this.fixCommits.push(commit);
          break;
        case 'FEAT':
          this.featCommits.push(commit);
          break;
        case 'OTHER':
          this.otherCommits.push(commit);
          break;
      }
    });
    this.fixCommits = this.fixCommits.sort((a, b) => (a.commitTime < b.commitTime ? 1 : -1));
    this.featCommits = this.featCommits.sort((a, b) => (a.commitTime < b.commitTime ? 1 : -1));
    this.otherCommits = this.otherCommits.sort((a, b) => (a.commitTime < b.commitTime ? 1 : -1));
  }

  getSelectedBuild(delta) {
    this.selectedBuild = delta;
    this.getCommitsByType(this.selectedBuild);
  }

  getSelectedCommit(commit) {
    this.selectedCommit = commit;
  }

  search() {
    this.tags = [...this.tags];
  }

  filterByDateAndTag(date, tag) {
    this.deltas = [];
    let selectedDate = this.datePipe.transform(date, 'dd-MM-yyyy');
    for (let i = 0; i < this.allBuilds.length; i++) {
      let build = this.allBuilds[i];
      let currentBuildDate = this.datePipe.transform(build.buildTime, 'dd-MM-yyyy');
      if (selectedDate == currentBuildDate && tag == build.tags) {
        this.deltas.push(build);
      }
    }
    this.dateFilteredBuilds = this.deltas;
  }

  filterByDate(date) {
    this.deltas = [];
    let selectedDate = this.datePipe.transform(date, 'dd-MM-yyyy');
    for (let i = 0; i < this.allBuilds.length; i++) {
      let build = this.allBuilds[i];
      let currentBuildDate = this.datePipe.transform(build.buildTime, 'dd-MM-yyyy');
      if (selectedDate == currentBuildDate) {
        this.deltas.push(build);
      }
    }
    this.dateFilteredBuilds = this.deltas;
  }

  filterByTag(tag) {
    this.deltas = [];
    for (let i = 0; i < this.allBuilds.length; i++) {
      if (tag == this.allBuilds[i].tags) {
        this.deltas.push(this.allBuilds[i]);
      }
    }
  }

  filter() {
    if (this.selectedDate != null && this.selectedTag != null)
      this.filterByDateAndTag(this.selectedDate, this.selectedTag);
    else if (this.selectedDate != null) this.filterByDate(this.selectedDate);
    else if (this.selectedTag != null) this.filterByTag(this.selectedTag);
  }

  async resetFilter() {
    this.selectedDate = null;
    this.selectedTag = null;
    await this.getDeltas();
  }

  editBuildDetails(delta: any) {
    let windowConf = { ...SMALL };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.buildDetails;
    let data = {
      build: delta,
    };
    this.windowService
      .openWindow(
        BuildDetailsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.translationData.BUILD_DETAILS),
      )
      .then();
  }
  editCommitDetails(commit: any) {
    let data = {
      commit,
    };
    this.windowService
      .openWindow(
        CommitDetailsComponent,
        data,
        this.windowConfigService.createConfig(SMALL, this.translationData.COMMIT_DETAILS),
      )
      .then();
  }

  makeBuildVisibleForClient(build: BuildInfo) {
    build.visibleForClient = true;
    this.releaseNotesService.saveBuild(build).subscribe();
  }

  makeBuildNotVisibleForClient(build: BuildInfo) {
    build.visibleForClient = false;
    this.releaseNotesService.saveBuild(build).subscribe();
  }

  makeCommitVisibleForClient(commit: GitCommitInfo) {
    commit.visibleForClient = true;
    this.releaseNotesService.saveCommit(commit).subscribe();
  }

  makeCommitNotVisibleForClient(commit: GitCommitInfo) {
    commit.visibleForClient = false;
    this.releaseNotesService.saveCommit(commit).subscribe();
  }

  mergeBuildWithRecentOne(delta) {
    this.confirmationDialogService
      .displayConfirmModal(this.translationData.CONFIRMATION_TO_MERGE_BUILDS)
      .subscribe(() => {
        this.releaseNotesService.mergeBuildWithRecentOne(delta.id).subscribe((res) => {
          this.getDeltas();
        });
      });
  }
}
