import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DeletionDetailsComponent } from './deletion-details.component';

describe('DeletionDetailsComponent', () => {
  let component: DeletionDetailsComponent;
  let fixture: ComponentFixture<DeletionDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DeletionDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletionDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
