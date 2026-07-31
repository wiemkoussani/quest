import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CommiteeDetailComponent } from './commitee-detail.component';

describe('CommiteeDetailComponent', () => {
  let component: CommiteeDetailComponent;
  let fixture: ComponentFixture<CommiteeDetailComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CommiteeDetailComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommiteeDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
