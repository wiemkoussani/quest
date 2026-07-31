import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ManualTaskComponent } from './manual-task.component';

describe('ManualTaskComponent', () => {
  let component: ManualTaskComponent;
  let fixture: ComponentFixture<ManualTaskComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ManualTaskComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManualTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
