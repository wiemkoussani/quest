import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantProjectListComponent } from './grant-project-list.component';

describe('GrantProjectComponent', () => {
  let component: GrantProjectListComponent;
  let fixture: ComponentFixture<GrantProjectListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantProjectListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantProjectListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
