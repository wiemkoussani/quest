import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessDiscussionComponent } from './process-discussion.component';

describe('ProcessDiscussionComponent', () => {
  let component: ProcessDiscussionComponent;
  let fixture: ComponentFixture<ProcessDiscussionComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessDiscussionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessDiscussionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
