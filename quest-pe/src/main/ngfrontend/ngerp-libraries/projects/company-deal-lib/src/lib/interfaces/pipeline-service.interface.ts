import { ElementRef, Renderer2 } from '@angular/core';
import { Observable } from 'rxjs';

export interface PipelineServiceInterface {
  makeReadOnly(renderer: Renderer2, elRef: ElementRef);
  getAboutDealParameters(): Observable<any>;
  printDisbursementSheet(ds, dealId): Observable<any>;
  downloadDocument(id: number): Observable<Blob>;
  sendCloseWindowNotification(destination?: string);
  getDealDetailsById(id: number): Observable<any>;
  updateDeal(dealDetails): Observable<any>;
}
