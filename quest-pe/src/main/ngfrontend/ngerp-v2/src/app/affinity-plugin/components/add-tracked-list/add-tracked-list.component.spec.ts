import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddTrackedListComponent } from './add-tracked-list.component';

describe('AddTrackedListComponent', () => {
  let component: AddTrackedListComponent;
  let fixture: ComponentFixture<AddTrackedListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddTrackedListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddTrackedListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
