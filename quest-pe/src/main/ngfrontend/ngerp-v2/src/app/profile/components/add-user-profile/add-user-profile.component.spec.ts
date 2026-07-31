import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddUserProfileComponent } from './add-user-profile.component';

describe('AddUserProfileComponent', () => {
  let component: AddUserProfileComponent;
  let fixture: ComponentFixture<AddUserProfileComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddUserProfileComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddUserProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
