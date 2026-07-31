import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DealOverviewIndicatorsDialogComponent } from './deal-overview-indicators-dialog.component';

describe('DealOverviewIndicatorsDialogComponent', () => {
  let component: DealOverviewIndicatorsDialogComponent;
  let fixture: ComponentFixture<DealOverviewIndicatorsDialogComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DealOverviewIndicatorsDialogComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DealOverviewIndicatorsDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
