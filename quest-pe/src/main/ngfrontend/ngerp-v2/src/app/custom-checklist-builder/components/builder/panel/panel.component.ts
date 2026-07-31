import { Component, Input, OnInit } from '@angular/core';
import { ContainerService } from '../../../services/container.service';
import { ItemService } from '../../../services/item.service';

@Component({
  selector: 'app-panel',
  templateUrl: './panel.component.html',
  styleUrls: ['./panel.component.css'],
})
export class PanelComponent implements OnInit {
  @Input() panelItems = [];
  @Input() containerOnly = false;
  @Input() isSubContainer = false;
  constructor(private containerService: ContainerService, private itemService: ItemService) {}
  ngOnInit() {
    this.containerOnly
      ? (this.panelItems = this.containerService.getContainers())
      : (this.panelItems = this.itemService.getItems());
  }
  selectItem(item) {
    if (this.isSubContainer) item.isSubContainer = true;
    else item.isSubContainer = false;
    item.key = Math.floor(Math.random() * 1000);
    this.containerOnly ? this.containerService.selectContainer(item) : this.itemService.selectItem(item);
  }
}
