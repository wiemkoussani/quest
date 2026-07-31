import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddManualTaskComponent } from './add-manual-task.component';

describe('AddManualTaskComponent', () => {
  let component: AddManualTaskComponent;
  let fixture: ComponentFixture<AddManualTaskComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddManualTaskComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddManualTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
