import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ActionsStepsListComponent } from './actions-steps-list.component';

describe('ActionsStepsListComponent', () => {
  let component: ActionsStepsListComponent;
  let fixture: ComponentFixture<ActionsStepsListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ActionsStepsListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ActionsStepsListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
