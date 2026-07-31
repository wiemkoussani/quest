import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { ParameterTreeMap } from '../../models/parameter-tree-map';
import { TranslateService } from '@ngx-translate/core';
import { isNil } from 'lodash';
import { data } from 'jquery';
import { DefaultParameterConfiguration } from '../../models/default-parameter-config';
import { ConfigurationTree } from '../../models/configuration-tree';

@Component({
  selector: 'app-default-value',
  templateUrl: './default-value.component.html',
  styleUrls: ['./default-value.component.css'],
})
export class DefaultValueComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  defaultValueParameters: any[] = [];
  defaultValue: any;
  isModifiableParam: boolean;
  defaultValueLabel: string;

  treeLabelToNodeName: Map<string, string>;
  nodeNameToDtoName: Map<string, string>;
  treeLabelToParamterType: Map<string, string>;

  parameters: ConfigurationTree = new ConfigurationTree();
  node: any;

  submitted: boolean;

  defaultParamterConfig: DefaultParameterConfiguration = new DefaultParameterConfiguration();

  constructor(private translate: TranslateService) {
    this.treeLabelToNodeName = ParameterTreeMap.TREELABELTONODENAME();
    this.nodeNameToDtoName = ParameterTreeMap.CONFIGNAME;
    this.treeLabelToParamterType = ParameterTreeMap.TREELABELTOPARAMETERTYPE();
  }

  ngOnInit() {
    console.log('data==>', this.data);
    this.node = this.data.node;
    this.parameters = this.data.parameters;
    this.parameters.defaultParameterConfigurations
      .filter((elt) => elt.parameterType == this.treeLabelToParamterType[this.node.node.label])
      .map((res) => {
        console.log('result of filter==>', res);
        this.defaultParamterConfig = res;
      });
    let nodeName = this.treeLabelToNodeName[this.node.node.label];
    if (!isNil(nodeName))
      this.defaultValueParameters = [
        ...this.parameters[this.nodeNameToDtoName[nodeName].dto][this.nodeNameToDtoName[nodeName].attribute],
      ];

    console.log('default params===>', this.defaultValueParameters);

    this.defaultValue = this.defaultValueParameters.filter(
      (elt) => elt.id == this.defaultParamterConfig.parameterId,
    )[0];
  }

  saveDefaultValueConfig(form) {
    this.submitted = true;
    //  if (!this.isModifiableParam && isNil(this.defaultValue)) { return; }
    this.defaultParamterConfig.parameterId = !isNil(this.defaultValue) ? this.defaultValue.id : null;

    this.dataChangeEvent.emit(this.defaultParamterConfig);
    this.submitted = false;
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
