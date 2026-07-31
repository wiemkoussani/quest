import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddFollowUpComponent } from './add-follow-up.component';

describe('AddFollowUpComponent', () => {
  let component: AddFollowUpComponent;
  let fixture: ComponentFixture<AddFollowUpComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddFollowUpComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddFollowUpComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
