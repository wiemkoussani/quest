import { Injectable } from '@angular/core';
import { HttpRequest, HttpHandler, HttpEvent, HttpInterceptor, HttpResponse } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map, tap } from 'rxjs/operators';
import Swal from 'sweetalert2';

@Injectable()
export class ExpiredSessionInterceptor implements HttpInterceptor {
  constructor() {}

  intercept(request: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    return next.handle(request).pipe(
      catchError((requestError: any) => {
        console.log(requestError);
        if (requestError.status == 403) {
          Swal({
            title: 'Your session is  expired',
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
