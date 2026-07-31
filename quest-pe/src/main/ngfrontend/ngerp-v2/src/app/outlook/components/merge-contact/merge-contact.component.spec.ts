import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MergeContactComponent } from './merge-contact.component';

describe('MergeContactComponent', () => {
  let component: MergeContactComponent;
  let fixture: ComponentFixture<MergeContactComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MergeContactComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MergeContactComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
