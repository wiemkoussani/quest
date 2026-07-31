import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ComplianceAlertListComponent } from './compliance-alert-list.component';

describe('ComplianceAlertListComponent', () => {
  let component: ComplianceAlertListComponent;
  let fixture: ComponentFixture<ComplianceAlertListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ComplianceAlertListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ComplianceAlertListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
