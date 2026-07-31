import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AffinityTaskComponent } from './affinity-task.component';

describe('AffinityTaskComponent', () => {
  let component: AffinityTaskComponent;
  let fixture: ComponentFixture<AffinityTaskComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AffinityTaskComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AffinityTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
