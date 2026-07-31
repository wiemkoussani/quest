import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddConditionFollowupComponent } from './add-condition-followup.component';

describe('AddConditionFollowupComponent', () => {
  let component: AddConditionFollowupComponent;
  let fixture: ComponentFixture<AddConditionFollowupComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddConditionFollowupComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddConditionFollowupComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
