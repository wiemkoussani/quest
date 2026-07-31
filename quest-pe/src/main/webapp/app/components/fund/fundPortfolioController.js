app.controller('fundPortfolioController', function($scope,uiGridConstants,Fund,$uibModal,RedirectionFactory){
	/***	initialize grid	Contacts ***/
	$scope.filterElement = false ;
	$scope.fcy =1;
	$scope.itemPerPage = 20;
	var fundFactory = new Fund();
	$scope.refreshGrid = function(page,date){
		$scope.loaderPage = true ;
		fundFactory.getPortfolioByFund($scope.id,date.getTime(),$scope.fcy,page,$scope.itemPerPage).then(function(data){
			$scope.data = [];
			$scope.totals = data.totals;
			angular.forEach(data.results, function(item){
				var modifiedDeal = item;
				modifiedDeal.totalDealSize = 0;
				modifiedDeal.funds = [] ;
				if(item.investmentEntities){
	    			if(item.investmentEntities.firstInvestment){
	    				modifiedDeal.totalDealSize += item.investmentEntities.firstInvestment.investmentSize;
	    				modifiedDeal.funds.push(item.investmentEntities.firstInvestment.investmentEntity) ;
	    			}
	    			if(item.investmentEntities.secondInvestment){
	    				modifiedDeal.totalDealSize += item.investmentEntities.secondInvestment.investmentSize;
	    				modifiedDeal.funds.push(item.investmentEntities.secondInvestment.investmentEntity);
	    			}
				}
				$scope.data.push(modifiedDeal);
			});

			/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.refreshGrid(newPage,$scope.calculationDate) ;
    				},
    				itemsPerPage : $scope.itemPerPage
    		};
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    		
    	});
	}
	$scope.run = function(date){
		$scope.refreshGrid(1,date);
	}
	
//	$scope.run($scope.calculationDate);
	
	/***	grid initialization 	***/
	$scope.columnDefs = [
		{
			field: 'companyName',
		    headerCellLabel : 'Company',
		    displayName: 'Company',
		    type : 'string',
		    minWidth:"95",
		    category:"none",
		    pinnedLeft:true,
			category:"none",
		    visible:true,
		    defaultSort: {
		        direction: uiGridConstants.ASC,
		        priority: 0
		       }
		},
		{
			field: 'funds',
		    headerCellLabel : 'Funds(s)',
		    displayName: 'Funds(s)',
		    type : 'object',
		    cellClass:'multiple-col',
		    minWidth:"90",
		    category:"none",
		    visible:true,
		    pinnedLeft:true,
			category:"none",
		    visible:true,
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
					       '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
					       '			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length-1)?", ":"" }}'+
					       '		</span>'+
					       '   </span>'+
					       '</div>'+
					       '<div class="content-popover">'+
					       '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-placement="bottom-left"></i>'+
				           '	<script type="text/ng-template" id="fundsTpl.html">'+
				           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
				           '	</script>'+
				           '</div>', 
	        columnFunctions :	{
	        	funds : function(entity){
	        		return entity.name;
	        	}
	        }
		},
		{
			field: 'portfolioSimulation.firstInvestmentDate',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Invest Date">I.Date</span>',
		    displayName: 'Invest.Date',
	 		type : 'date',
	 		cellFilter: 'date:\'dd/MM/yyyy\'',
	 		minWidth:"75",
	 		category:"none",
	 		visible:true
		},
		{
			field: 'portfolioSimulation.lastDivestmentValoDate',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Exit/Val. Date">E/V.Date</span>',
		    displayName: 'Exit/Val. Date',
	 		type : 'date',
	 		cellFilter: 'date:\'dd/MM/yyyy\'',
	 		minWidth:"90",
	 		category:"none",
	 		visible:true
		},
		{
			field: 'portfolioSimulation.investedInEquity',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Invested In Equity">I.Eq</span>',
		    displayName: 'Inv.Equity',
		    type : 'number',
		    name : 'investedInEquity',
		    minWidth:"65",
		    category:"none",
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   			   '</span>',
		    visible:true,
		    footerCellTemplate: '<span class="cell-height center-item">'+
  			'{{col.getAggregationValue() | number }}'+
  			'</span>',
  			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.investedInDebt',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Invested In Debt">I.Debt</span>',
		    displayName: 'Inv.Debt',
		    type : 'number',
		    minWidth:"75",
		    category:"none",
		    name : 'investedInDebt',
		    cellTemplate : '<span class="cell-height center-item">'+
			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   '</span>',
			visible:true,
			footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number }}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.totalInvested',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Total Inv">Tot.Inv</span>',
		    displayName: 'Total Inv',
		    type : 'number',
		    minWidth:"80",
		    category:"none",
		    name : 'totalInvested',
		    cellTemplate : '<span class="cell-height center-item">'+
			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   '</span>',
			visible:true,
			footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number }}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.held',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="%Held">%Held</span>',
		    displayName: '% Held',
		    type : 'number',
		    minWidth:"80",
		    category: "none",
		    name : 'held',
		    cellTemplate : '<span class="cell-height center-item" ng-show="row.entity.id">'+
			   '{{grid.getCellValue(row, col)+"%"}}'+
			   '</span>',
			visible:true,
		},
		{
			field: 'portfolioSimulation.divested',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="% divested">%div</span>',
		    displayName: '% divested',
		    type : 'number',
		    cellTemplate: '<span class="cell-height center-item" ng-show="row.entity.id">'+
			  			  '{{grid.getCellValue(row, col)+"%"}}'+
			  			  '</span>',
			minWidth:"75",
		    category:"none",
		    visible:true,
		},
		{
			field: 'portfolioSimulation.costOfExited',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Cost Of Exited">C.Ex</span>',
		    displayName: 'Cost.Exited',
		    type : 'number',
		    minWidth:"65",
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'costOfExited',
		    cellClass:"delimiter-lft",
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
		    			   '</span>',
		    headerCellClass: 'header-col-item delimter-header',
			footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.dividendsAndInterests',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Dividends And Interests">Div.Int</span>',
		    displayName: 'Div.Int',
		    type : 'number',
		    minWidth:"80",
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'dividendsAndInterests',
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   			   '</span>',
		    headerCellClass: 'header-col-item',
			footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.realizedProceeds',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Exit Proceeds">Ex.Proc</span>',
		    displayName: 'Exit.Proceeds',
		    type : 'number',
		    minWidth:"85",
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'realizedProceeds',
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
		    			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.capitalGain',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Capital Gain">C.Gain</span>',
		    displayName: 'Cap.Gain',
		    type : 'number',
		    minWidth:"80",
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'capitalGain',
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
		    			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.costMultiple',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Cost Multiple">C.Mult</span>',
		    displayName: 'Cost.Mult',
		    type : 'number',
		    minWidth:"80",
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'costMultiple',
		    cellTemplate : '<span class="cell-height center-item">'+
			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.grossIrr',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="IRR">IRR</span>',
		    displayName: 'IRR',
		    type : 'number',
		    cellTemplate: '<span class="cell-height center-item" ng-show="row.entity.id">'+
				  '{{grid.getCellValue(row, col)==null?"-":grid.getCellValue(row, col)+"%"}}'+
		          '</span>',
		    minWidth:"65",
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item" >'+
			'{{grid.appScope.getTotal("grossIrr")+"%"}}'+
			'</span>',
		},
		{
			field: 'portfolioSimulation.costOfUnrealized',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Cost Of Unrealized">C.Unr</span>',
		    displayName: 'Cost.Unrealiz',
		    type : 'number',
		    minWidth:"75",
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'costOfUnrealized',
		    cellClass:"delimiter-lft",
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
		    			   '</span>',
		    headerCellClass: 'header-col-item delimter-header',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.unrealizedDividendsAndInterests',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Unrealized Dividends And Interests">Div.Int</span>',
		    displayName: 'Div.Int',
		    type : 'number',
		    minWidth:"80",
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'unrealizedDividendsAndInterests',
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.fmv',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="FMV">FMV</span>',
		    displayName: 'FMV',
		    type : 'number',
		    minWidth:"70",
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'fmv',
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.unrealizedCapitalGain',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="unrealized Capital Gain">C.Gain</span>',
		    displayName: 'Cap.Gain',
		    type : 'number',
		    minWidth:"80",
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'unrealizedCapitalGain',
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.unrealizedCostMultiple',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Unrealized Cost Multiple">C.Mult</span>',
		    displayName: 'Cost.Mult',
		    type : 'number',
		    minWidth:"80",
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'unrealizedCostMultiple',
		    cellTemplate : '<span class="cell-height center-item">'+
			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.unrealizedGrossIrr',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="IRR">IRR</span>',
		    displayName: 'IRR',
		    type : 'number',
		    minWidth:"65",
		    cellTemplate: '<span class="cell-height center-item" ng-show="row.entity.id">'+
			  '{{grid.getCellValue(row, col)==null?"-":grid.getCellValue(row, col)+"%"}}'+
	          '</span>',
	        category:"Unrealized Portfolio",
			enableColumnResizing:false,
			visible:true,
			headerCellClass: 'header-col-item',
			footerCellTemplate: '<span class="cell-height center-item">'+
			'{{grid.appScope.getTotal("unrealizedGrossIrr")+"%"}}'+
			'</span>',
			
		},
		{
			field: 'portfolioSimulation.valuationMethod.value',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Val.Method">V.Meth</span>',
		    displayName: 'Val.Method',
		    type : 'number',
		    minWidth:"80",
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.overallCapitalGain',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Overall Capital Gain">C.Gain</span>',
		    displayName: 'Cap.Gain',
		    type : 'number',
		    minWidth:"80",
		    category:"Overall",
		    enableColumnResizing:false,
		    visible:true,
		    cellClass:"delimiter-lft",
		    name : 'overallCapitalGain',
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
		    			   '</span>',
		    headerCellClass: 'header-col-item delimter-header',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.overallCostMultiple',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="Overall Cost Multiple">C.Mult</span>',
		    displayName: 'Cost.Mult',
		    type : 'number',
		    minWidth:"80",
		    category:"Overall",
		    enableColumnResizing:false,
		    visible:true,
		    name : 'overallCostMultiple',
		    cellTemplate : '<span class="cell-height center-item">'+
			   '{{row.entity.portfolioSimulation[col.name] | number}}'+
			   '</span>',
		    headerCellClass: 'header-col-item',
		    footerCellTemplate: '<span class="cell-height center-item">'+
			'{{col.getAggregationValue() | number}}'+
			'</span>',
			aggregationType: uiGridConstants.aggregationTypes.sum
		},
		{
			field: 'portfolioSimulation.overallGrossIrr',
			headerCellLabel: '<span class="ui-grid-header-cell-label " title="IRR">IRR</span>',
		    displayName: 'IRR',
		    type : 'number',
		    minWidth:"65",
		    cellTemplate: '<span class="cell-height center-item" ng-show="row.entity.id">'+
			  '{{grid.getCellValue(row, col)==null?"-":grid.getCellValue(row, col)+"%"}}'+
			  '</span>',
	        category:"Overall",
			enableColumnResizing:false,
			visible:true,
			headerCellClass: 'header-col-item',
			footerCellTemplate: '<span class="cell-height center-item">'+
			'{{grid.appScope.getTotal("overallGrossIrr")+"%"}}'+
			'</span>',
		}
		];

	$scope.lcyUsed = false;
	$scope.changeToLCurrency = function(){
		$scope.lcyUsed = true;
		$scope.fcyUsed = false;
		$scope.fcy = 0;
		$scope.run($scope.calculationDate);
	};
	$scope.fcyUsed = true;
	$scope.changeToFCurrency = function(){
		$scope.fcyUsed = true;
		$scope.lcyUsed = false;
		$scope.fcy = 1;
		$scope.run($scope.calculationDate);
	};
	
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectToAboutTheDeal(entity.id);
			},
			add: function() {
				
			},
			scrollable:true,
			headerGroupping:true,
			title:"portfolios",
			withFixedHeader : true
	};
	
	$scope.getTrimesterDate = function(){
		var date = new Date();
		var month = date.getMonth();
		var year = date.getFullYear();
		if(month <= 2)
			$scope.calculationDate = new Date(year - 1,11,31);
		else if(month <= 5 && month >= 3)
			$scope.calculationDate = new Date(year,2,31);
		else if(month <= 8 && month >= 6)
			$scope.calculationDate = new Date(year,5,30);
		else if(month <= 11 && month >= 9)
			$scope.calculationDate = new Date(year,8,30);
		$scope.run($scope.calculationDate);
	};
	
	$scope.getTrimesterDate();
});