import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DeletedEntityComponent } from './deleted-entity.component';

describe('DeletedEntityComponent', () => {
  let component: DeletedEntityComponent;
  let fixture: ComponentFixture<DeletedEntityComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DeletedEntityComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DeletedEntityComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
