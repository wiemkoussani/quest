import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BidirectionalRelationsListComponent } from './bidirectional-relations-list.component';

describe('BidirectionalRelationsListComponent', () => {
  let component: BidirectionalRelationsListComponent;
  let fixture: ComponentFixture<BidirectionalRelationsListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [BidirectionalRelationsListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(BidirectionalRelationsListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
