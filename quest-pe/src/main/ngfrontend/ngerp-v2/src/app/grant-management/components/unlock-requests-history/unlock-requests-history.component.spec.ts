import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UnlockRequestsHistoryComponent } from './unlock-requests-history.component';

describe('UnlockRequestsHistoryComponent', () => {
  let component: UnlockRequestsHistoryComponent;
  let fixture: ComponentFixture<UnlockRequestsHistoryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UnlockRequestsHistoryComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UnlockRequestsHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
