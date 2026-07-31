import { Injectable } from '@angular/core';
import { HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { catchError } from 'rxjs/operators';
import Swal from 'sweetalert2';
import { TranslateService } from '@ngx-translate/core';

@Injectable()
export class ExpiredSessionInterceptor implements HttpInterceptor {
  translateData: any;
  constructor(private translateService: TranslateService) {}

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(request).pipe(
      catchError((requestError: any) => {
        console.log(requestError);
        if (requestError.status == 403) {
          this.translateService.get('COMPANY_PORTAL.LOGIN_PAGE').subscribe((res) => {
            this.translateData = res;
          });
          Swal({
            title: this.translateData.SESSION_EXPIRED,
            validationMessage: "you'll be redirected to login page ",
            type: 'warning',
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
