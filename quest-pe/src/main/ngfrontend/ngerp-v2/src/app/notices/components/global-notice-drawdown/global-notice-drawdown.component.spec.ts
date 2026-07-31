import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { GlobalNoticeDrawdownComponent } from './global-notice-drawdown.component';

describe('GlobalNoticeDrawdownComponent', () => {
  let component: GlobalNoticeDrawdownComponent;
  let fixture: ComponentFixture<GlobalNoticeDrawdownComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [GlobalNoticeDrawdownComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(GlobalNoticeDrawdownComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
