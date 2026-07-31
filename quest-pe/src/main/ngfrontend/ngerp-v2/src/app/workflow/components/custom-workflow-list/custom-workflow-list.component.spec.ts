import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CustomWorkflowListComponent } from './custom-workflow-list.component';

describe('CustomWorkflowListComponent', () => {
  let component: CustomWorkflowListComponent;
  let fixture: ComponentFixture<CustomWorkflowListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CustomWorkflowListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CustomWorkflowListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
