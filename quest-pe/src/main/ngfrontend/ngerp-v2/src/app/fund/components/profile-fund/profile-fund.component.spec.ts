import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProfileFundComponent } from './profile-fund.component';

describe('ProfileFundComponent', () => {
  let component: ProfileFundComponent;
  let fixture: ComponentFixture<ProfileFundComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProfileFundComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileFundComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
