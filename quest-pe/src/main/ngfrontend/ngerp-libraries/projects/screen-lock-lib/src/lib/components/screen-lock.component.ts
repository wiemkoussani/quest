import { Component, Inject, OnDestroy, OnInit } from '@angular/core';
import { IdleService } from '../services/idle.service';
import Swal from 'sweetalert2';
import { ScreenLockServiceInterface } from '../interfaces/screen-lock.service.interface';
import { Subscription } from 'rxjs';
import { NotificationServiceInterface } from '../interfaces/notification.service.interface';

@Component({
  selector: 'lib-screen-lock',
  templateUrl: './screen-lock.component.html',
  styleUrls: ['./screen-lock.component.css'],
})
export class ScreenLockComponent implements OnInit, OnDestroy {
  lockScreenDialogVisible: boolean = false;
  password: string;
  subscription: Subscription;
  translationData: any;

  constructor(
    private idleService: IdleService,
    @Inject('ScreenLockService') private screenLockService: ScreenLockServiceInterface,
    @Inject('TranslateService') private translate: any,
    @Inject('NotificationService') private notificationService: NotificationServiceInterface,
  ) {
    this.translate.get('HOME.SCREEN_LOCK').subscribe((res) => (this.translationData = res));
  }

  ngOnInit() {
    this.idleService.onIdle().subscribe(() => {
      this.showLockScreenDialogAutomatically();
    });

    this.subscription = this.screenLockService.showScreenLockDialog.subscribe(() => {
      this.showLockScreenDialog();
    });
  }

  private showLockScreenDialogAutomatically() {
    if (this.notificationService.user.lockScreenEnabled) {
      this.showLockScreenDialog();
    }
  }

  private showLockScreenDialog() {
    if (!this.lockScreenDialogVisible) {
      this.lockScreenDialogVisible = true;
      this.screenLockService.lockScreen().subscribe(() => {
        console.log('screen locked');
      });
      Swal.fire({
        title: this.translationData.SCREEN_LOCK_IS_ON,
        text: this.translationData.PLEASE_ENTER_PASSWORD,
        input: 'password',
        icon: 'warning',
        inputAttributes: {
          autocapitalize: 'off',
          autocorrect: 'off',
        },
        showCancelButton: false,
        confirmButtonText: this.translationData.SUBMIT,
        showLoaderOnConfirm: true,
        allowOutsideClick: false,
        preConfirm: (inputValue) => {
          if (inputValue != null && inputValue != '') {
            this.password = inputValue;
            return new Promise((resolve) => {
              this.screenLockService.validatePassword(this.password).subscribe((res) => {
                if (res) {
                  this.lockScreenDialogVisible = false;
                  resolve(true);
                } else {
                  Swal.showValidationMessage(this.translationData.INVALID_PASSWORD);
                  resolve(false);
                }
              });
            });
          }
          Swal.showValidationMessage(this.translationData.INVALID_PASSWORD);
          return false;
        },
      }).then((result) => {
        if (result.isConfirmed) {
          console.log('result confirmed');
        }
      });
    }
  }

  ngOnDestroy() {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
  }
}
