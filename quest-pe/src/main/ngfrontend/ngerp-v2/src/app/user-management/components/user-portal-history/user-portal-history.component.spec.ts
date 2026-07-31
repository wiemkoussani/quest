import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserPortalHistoryComponent } from './user-portal-history.component';

describe('InvestorHistoryComponent', () => {
  let component: UserPortalHistoryComponent;
  let fixture: ComponentFixture<UserPortalHistoryComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UserPortalHistoryComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UserPortalHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
