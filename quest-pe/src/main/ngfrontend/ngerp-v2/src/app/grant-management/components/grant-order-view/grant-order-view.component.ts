import { Component, Input, OnInit } from '@angular/core';
import { GrantOrderServiceService } from '../../services/grant-order-service.service';

@Component({
  selector: 'app-grant-order-view',
  templateUrl: './grant-order-view.component.html',
  styleUrls: ['./grant-order-view.component.css'],
})
export class GrantOrderViewComponent implements OnInit {
  @Input() data;

  documentsInput: any[] = [];
  constructor(private grantOrderService: GrantOrderServiceService) {}

  ngOnInit(): void {
    this.getGrantDocuments();
  }

  getGrantDocuments() {
    this.grantOrderService.getGrantOrderDocuments(this.data.requestId).subscribe((data) => {
      this.documentsInput = data;
    });
  }
}
