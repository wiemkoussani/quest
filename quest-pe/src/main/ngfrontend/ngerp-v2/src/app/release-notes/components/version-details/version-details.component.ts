import { Component, Input, OnInit } from '@angular/core';
import { BuildInfo } from '../../models/buildInfo';
import { GitCommitInfo } from '../../models/gitCommitInfo';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-version-details',
  templateUrl: './version-details.component.html',
  styleUrls: ['./version-details.component.css'],
})
export class VersionDetailsComponent implements OnInit {
  @Input() data: any;
  build: BuildInfo = new BuildInfo();

  commits = new Array<GitCommitInfo>();

  commitsDates: Set<any> = new Set<any>();

  fixCommits = [];
  featCommits = [];
  otherCommits = [];

  constructor(private datePipe: DatePipe) {}

  ngOnInit(): void {
    this.build = this.data.build;
    this.build.commits.forEach((commit) => {
      if (commit.visibleForClient) {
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
      }
      this.commitsDates.add(this.datePipe.transform(commit.commitTime, 'dd-MM-yyyy'));
    });
  }
}
