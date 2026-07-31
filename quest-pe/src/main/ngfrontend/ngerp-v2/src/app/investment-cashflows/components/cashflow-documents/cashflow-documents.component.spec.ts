import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CashflowDocumentsComponent } from './cashflow-documents.component';

describe('CashflowDocumentsComponent', () => {
  let component: CashflowDocumentsComponent;
  let fixture: ComponentFixture<CashflowDocumentsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CashflowDocumentsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CashflowDocumentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
