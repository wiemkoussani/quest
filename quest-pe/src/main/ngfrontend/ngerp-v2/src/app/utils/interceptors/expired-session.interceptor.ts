import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest, HttpResponse } from '@angular/common/http';
import Swal from 'sweetalert2';
import { catchError, tap } from 'rxjs/operators';
import { Injectable } from '@angular/core';
import { ScreenLockService } from '../services/screen-lock.service';
import { Observable } from 'rxjs';

@Injectable()
export class ExpiredSessionInterceptor implements HttpInterceptor {
  private readonly logoPartialUrl = 'quest-pe/v2/auth/'.toLowerCase();

  constructor(private screenLockService: ScreenLockService) {}

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(request).pipe(
      tap((event: HttpEvent<any>) => {
        if (event instanceof HttpResponse) {
          const screenLockedHeader = event.headers.get('X-Screenlocked');

          if (screenLockedHeader === 'true') {
            this.screenLockService.triggerScreenLock();
          }
        }
      }),
      catchError((requestError: any) => {
        if (requestError.status === 403) {
          Swal.fire({
            title: 'Your session is  expired',
            text: "you'll be redirected to login page ",
            icon: 'warning',
            allowOutsideClick: false,
          }).then((result) => {
            if (result.value == true) {
              window.location.replace(requestError.url);
            }
          });
        }
        throw requestError;
      }),
    );
  }
}
