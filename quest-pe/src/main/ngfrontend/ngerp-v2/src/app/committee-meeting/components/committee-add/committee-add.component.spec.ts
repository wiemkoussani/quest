import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CommitteeAddComponent } from './committee-add.component';

describe('CommitteeAddComponent', () => {
  let component: CommitteeAddComponent;
  let fixture: ComponentFixture<CommitteeAddComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CommitteeAddComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommitteeAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
