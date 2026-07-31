import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ConflictedContactComponent } from './conflicted-contact.component';

describe('ConflictedContactComponent', () => {
  let component: ConflictedContactComponent;
  let fixture: ComponentFixture<ConflictedContactComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ConflictedContactComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ConflictedContactComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
