import { Component, Input, OnDestroy, OnInit } from '@angular/core';
import { ActiveSessionsService } from '../../services/active-sessions.service';
import { ImgUtilsService } from 'utils-lib';
import { SafeUrl } from '@angular/platform-browser';
import { UploadService } from '../../../utils/services/upload.service';
import { Subject, from, takeUntil } from 'rxjs';
import { concatMap, map, mergeMap, switchMap, toArray } from 'rxjs/operators';

@Component({
  selector: 'app-active-sessions',
  templateUrl: './active-sessions.component.html',
  styleUrls: ['./active-sessions.component.css'],
})
export class ActiveSessionsComponent implements OnInit, OnDestroy {
  @Input() data;
  activeSessions = [];
  cache: Map<number, SafeUrl> = new Map<number, SafeUrl>();
  private destroy$ = new Subject<void>(); // For cleanup

  constructor(
    private activeSessionsService: ActiveSessionsService,
    private imageUtilsService: ImgUtilsService,
    private uploadService: UploadService,
  ) {}

  ngOnInit(): void {
    if (this.data != null) {
      this.getUserActiveSessions();
    } else this.getAllActiveSessions();
  }

  getAllActiveSessions() {
    this.activeSessionsService.getAllActiveSessions().subscribe((res) => {
      this.activeSessions = res;
      this.loadUsersImages();
    });
  }

  logoutSession(id) {
    this.activeSessionsService.logoutSession(id).subscribe((res) => {
      this.activeSessions.splice(this.activeSessions.indexOf(res), 1);
    });
  }

  getUserActiveSessions() {
    this.activeSessionsService.getUserActiveSessions(this.data).subscribe((res) => {
      this.activeSessions = res;
      this.loadUsersImages();
    });
  }

  loadUsersImages() {
    this.activeSessions.forEach((session) => {
      if (session.user.image?.id && !session.user.imageUrl) {
        this.imageUtilsService
          .loadImageAndCache(session.user.image.id, this.cache)
          .pipe(takeUntil(this.destroy$))
          .subscribe((res) => {
            session.user.imageUrl = res;
          });
      }
    });
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
