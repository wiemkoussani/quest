import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddContactTeamsGroupMembersComponent } from './add-contact-teams-group-members.component';

describe('AddContactTeamsGroupMembersComponent', () => {
  let component: AddContactTeamsGroupMembersComponent;
  let fixture: ComponentFixture<AddContactTeamsGroupMembersComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddContactTeamsGroupMembersComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddContactTeamsGroupMembersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
