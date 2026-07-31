import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessDiscussionBoxComponent } from './process-discussion-box.component';

describe('ProcessDiscussionBoxComponent', () => {
  let component: ProcessDiscussionBoxComponent;
  let fixture: ComponentFixture<ProcessDiscussionBoxComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessDiscussionBoxComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessDiscussionBoxComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
