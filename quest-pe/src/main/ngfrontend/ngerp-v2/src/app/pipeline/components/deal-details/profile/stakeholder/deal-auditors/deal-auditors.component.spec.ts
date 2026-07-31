import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealAuditorsComponent } from './deal-auditors.component';

describe('DealAuditorsComponent', () => {
  let component: DealAuditorsComponent;
  let fixture: ComponentFixture<DealAuditorsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealAuditorsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealAuditorsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
