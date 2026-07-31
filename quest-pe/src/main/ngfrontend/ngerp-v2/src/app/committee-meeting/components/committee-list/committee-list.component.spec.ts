import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CommitteeListComponent } from './committee-list.component';

describe('CommitteeListComponent', () => {
  let component: CommitteeListComponent;
  let fixture: ComponentFixture<CommitteeListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CommitteeListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommitteeListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
