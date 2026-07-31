import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletedCommitteesComponent } from './deleted-committees.component';

describe('DeletedCommitteesComponent', () => {
  let component: DeletedCommitteesComponent;
  let fixture: ComponentFixture<DeletedCommitteesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DeletedCommitteesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletedCommitteesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
