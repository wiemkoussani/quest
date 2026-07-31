import { Injectable } from '@angular/core';
import { HttpEvent, HttpInterceptor, HttpHandler, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable()
export class FileInterceptor implements HttpInterceptor {
  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {
    const modifiedUrl = req.url.replace('/quest-pe/v2/erp/file', '/quest-pe/company-portal/erp/file');
    const apiReq = req.clone({ url: modifiedUrl });
    return next.handle(apiReq);
  }
}
