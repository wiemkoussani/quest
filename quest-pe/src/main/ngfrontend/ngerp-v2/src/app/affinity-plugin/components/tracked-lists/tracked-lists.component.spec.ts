import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { TrackedListsComponent } from './tracked-lists.component';

describe('TrackedListsComponent', () => {
  let component: TrackedListsComponent;
  let fixture: ComponentFixture<TrackedListsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [TrackedListsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TrackedListsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
