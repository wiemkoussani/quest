import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FeesHistoryComponent } from './fees-history.component';

describe('FeesHistoryComponent', () => {
  let component: FeesHistoryComponent;
  let fixture: ComponentFixture<FeesHistoryComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FeesHistoryComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FeesHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
