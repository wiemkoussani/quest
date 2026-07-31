import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ContactTeamsGroupsComponent } from './contact-teams-groups.component';

describe('ContactTeamsGroupsComponent', () => {
  let component: ContactTeamsGroupsComponent;
  let fixture: ComponentFixture<ContactTeamsGroupsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ContactTeamsGroupsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ContactTeamsGroupsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
