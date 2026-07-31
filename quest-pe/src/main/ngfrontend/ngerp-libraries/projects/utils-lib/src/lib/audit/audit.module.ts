import { ModuleWithProviders, NgModule } from '@angular/core';
import { AuditComponent } from './components/audit/audit.component';

@NgModule({
  declarations: [AuditComponent],
  exports: [AuditComponent],
})
export class AuditModule {
  public static forRoot(SharedAuditService, AuditService): ModuleWithProviders<any> {
    return {
      ngModule: AuditModule,
      providers: [
        { provide: 'SharedAuditService', useClass: SharedAuditService },
        { provide: 'AuditService', useExisting: AuditService },
      ],
    };
  }
}
