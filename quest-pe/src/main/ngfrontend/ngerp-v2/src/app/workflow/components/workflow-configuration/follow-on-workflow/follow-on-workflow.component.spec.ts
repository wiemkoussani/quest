import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FollowOnWorkflowComponent } from './follow-on-workflow.component';

describe('FollowOnWorkflowComponent', () => {
  let component: FollowOnWorkflowComponent;
  let fixture: ComponentFixture<FollowOnWorkflowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FollowOnWorkflowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FollowOnWorkflowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
