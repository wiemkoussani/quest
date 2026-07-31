import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FundRaisingDialogComponent } from './fund-raising-dialog.component';

describe('FundRaisingDialogComponent', () => {
  let component: FundRaisingDialogComponent;
  let fixture: ComponentFixture<FundRaisingDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FundRaisingDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundRaisingDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
