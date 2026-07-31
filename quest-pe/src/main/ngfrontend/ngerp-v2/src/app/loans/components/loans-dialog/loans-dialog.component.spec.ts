import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { LoansDialogComponent } from './loans-dialog.component';

describe('LoansDialogComponent', () => {
  let component: LoansDialogComponent;
  let fixture: ComponentFixture<LoansDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LoansDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LoansDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
