import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CommiteeMemberListComponent } from './commitee-member-list.component';

describe('CommiteeMemberListComponent', () => {
  let component: CommiteeMemberListComponent;
  let fixture: ComponentFixture<CommiteeMemberListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CommiteeMemberListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CommiteeMemberListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
