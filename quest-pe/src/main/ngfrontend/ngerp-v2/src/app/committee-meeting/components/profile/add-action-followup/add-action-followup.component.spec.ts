import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { AddActionFollowupComponent } from './add-action-followup.component';

describe('AddActionFollowupComponent', () => {
  let component: AddActionFollowupComponent;
  let fixture: ComponentFixture<AddActionFollowupComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [AddActionFollowupComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddActionFollowupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
