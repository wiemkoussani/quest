import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserDynamicLinkComponent } from './user-dynamic-link.component';

describe('UserDynamicLinkComponent', () => {
  let component: UserDynamicLinkComponent;
  let fixture: ComponentFixture<UserDynamicLinkComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [UserDynamicLinkComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(UserDynamicLinkComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
