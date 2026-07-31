app.controller('fundPortfolioController', function($scope,Fund){
	/***	initialize grid	Contacts ***/
	$scope.filterElement = false ;
	$scope.fcy = 0;
	var fundFactory = new Fund();
	$scope.calculationDate = new Date();
	$scope.run = function(date){
		$scope.loaderPage = true ;
		$scope.showGrid = false ; 
		console.log($scope.fcy)
		fundFactory.getPortfolioByFund($scope.id,date.getTime(),$scope.fcy).then(function(data){
			$scope.data = [];
			angular.forEach(data, function(item){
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

			$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.run($scope.calculationDate);
	
	/***	refresh function ***/

	
	/***	grid initialization 	***/
	$scope.columnDefs = [
		{
			field: 'companyName',
		    headerCellLabel : 'Company',
		    displayName: 'Company Name',
		    type : 'string',
		    minWidth:'120',
		    category:"none",
		    visible:true
		},
		{
			field: 'funds',
		    headerCellLabel : 'Funds(s)',
		    displayName: 'Funds(s)',
		    type : 'object',
		    cellClass:'multiple-col',
		    minWidth:'120',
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
		    headerCellLabel : 'Invest.Date',
		    displayName: 'Invest.Date',
	 		type : 'date',
	 		cellFilter: 'date:\'dd/MM/yyyy\'',
	 		minWidth:'140',
	 		category:"none",
	 		visible:true
		},
		{
			field: 'portfolioSimulation.lastDivestmentValoDate',
		    headerCellLabel : 'Exit/Val. Date',
		    displayName: 'Exit/Val. Date',
	 		type : 'date',
	 		cellFilter: 'date:\'dd/MM/yyyy\'',
	 		minWidth:'150',
	 		category:"none",
	 		visible:true
		},
		{
			field: 'investedInEquity',
		    headerCellLabel : 'Inv.Equity',
		    displayName: 'Inv.Equity',
		    type : 'string',
		    minWidth:'130',
		    category:"none",
		    visible:true,
		    cellTemplate : '<span class="cell-height center-item">'+
						   '{{row.entity.portfolioSimulation[col.field] | number}}'+
						   '</span>'
		},
		{
			field: 'investedInDebt',
		    headerCellLabel : 'Inv.Debt',
		    displayName: 'Inv.Debt',
		    type : 'string',
		    minWidth:'140',
		    category:"none",
		    visible:true,
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.field] | number}}'+
			               '</span>'
		},
		{
			field: 'totalInvested',
		    headerCellLabel : 'Total Inv',
		    displayName: 'Total Inv',
		    type : 'string',
		    minWidth:'140',
		    category:"none",
		    visible:true,
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity.portfolioSimulation[col.field] | number}}'+
		    			   '</span>'
		},
		{
			field: 'portfolioSimulation.held',
		    headerCellLabel : '% Held',
		    displayName: '% Held',
		    type : 'string',
			cellTemplate: '<span class="cell-height center-item">'+
							  '{{grid.getCellValue(row, col)+"%"}}'+
					          '</span>',
			minWidth:'100',
		    category: "none",
		    visible:true
		},
		{
			field: 'portfolioSimulation.divested',
		    headerCellLabel : '% divested',
		    displayName: '% Divested',
		    type : 'string',
		    cellTemplate: '<span class="cell-height center-item">'+
			  '{{grid.getCellValue(row, col)+"%"}}'+
	          '</span>',
	        minWidth:'100',
		    category:"none",
		    visible:true,
		},
		{
			field: 'portfolioSimulation.costOfExited',
		    headerCellLabel : 'Cost.Exited',
		    displayName: 'Cost.Exited',
		    type : 'string',
		    minWidth:'130',
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    cellClass:"delimiter-lft",
		    headerCellClass: 'header-col-item delimter-header'
		},
		{
			field: 'portfolioSimulation.dividendsAndInterests',
		    headerCellLabel : 'Div.Int',
		    displayName: 'Div.Int',
		    type : 'string',
		    minWidth:'140',
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.realizedProceeds',
		    headerCellLabel : 'Exit.Proceeds',
		    displayName: 'Exit.Proceeds',
		    type : 'string',
		    minWidth:'130',
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.capitalGain',
		    headerCellLabel : 'Cap.Gain',
		    displayName: 'Cap.Gain',
		    type : 'string',
		    minWidth:'120',
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.costMultiple',
		    headerCellLabel : 'Cost.Mult',
		    displayName: 'Cost.Mult',
		    type : 'string',
		    minWidth:'120',
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.grossIrr',
		    headerCellLabel : 'IRR',
		    displayName: 'IRR',
		    type : 'string',
		    cellTemplate: '<span class="cell-height center-item">'+
				  '{{grid.getCellValue(row, col)+"%"}}'+
		          '</span>',
		    minWidth:'120',
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.costOfUnrealized',
		    headerCellLabel : 'Cost.Unrealiz',
		    displayName: 'Cost.Unrealiz',
		    type : 'string',
		    minWidth:'140',
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    cellClass:"delimiter-lft",
		    headerCellClass: 'header-col-item delimter-header'
		},
		{
			field: 'portfolioSimulation.unrealizedDividendsAndInterests',
		    headerCellLabel : 'Div.Int',
		    displayName: 'Div.Int',
		    type : 'string',
		    minWidth:'140',
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.fmv',
		    headerCellLabel : 'FMV',
		    displayName: 'FMV',
		    type : 'string',
		    minWidth:'120',
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.unrealizedCapitalGain',
		    headerCellLabel : 'Cap.Gain',
		    displayName: 'Cap.Gain',
		    type : 'string',
		    minWidth:'120',
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.unrealizedCostMultiple',
		    headerCellLabel : 'Cost.Mult',
		    displayName: 'Cost.Mult',
		    type : 'string',
		    minWidth:'120',
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.unrealizedGrossIrr',
		    headerCellLabel : 'IRR',
		    displayName: 'IRR',
		    type : 'string',
		    minWidth:'130',
		    cellTemplate: '<span class="cell-height center-item">'+
			  			  '{{grid.getCellValue(row, col)+"%"}}'+
			  			  '</span>',
	        category:"Unrealized Portfolio",
			enableColumnResizing:false,
			visible:true,
			headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.valuationMethod.value',
		    headerCellLabel : 'Val.Method',
		    displayName: 'Val.Method',
		    type : 'string',
		    minWidth:'145',
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.overallCapitalGain',
		    headerCellLabel : 'Cap.Gain',
		    displayName: 'Cap.Gain',
		    type : 'string',
		    minWidth:'145',
		    category:"Overall",
		    enableColumnResizing:false,
		    visible:true,
		    cellClass:"delimiter-lft",
		    headerCellClass: 'header-col-item delimter-header'
		},
		{
			field: 'portfolioSimulation.overallCostMultiple',
		    headerCellLabel : 'Cost.Mult',
		    displayName: 'Cost.Mult',
		    type : 'string',
		    minWidth:'145',
		    category:"Overall",
		    enableColumnResizing:false,
		    visible:true,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.overallGrossIrr',
		    headerCellLabel : 'IRR',
		    displayName: 'IRR',
		    type : 'string',
		    minWidth:'145',
		    cellTemplate: '<span class="cell-height center-item">'+
			  			  '{{grid.getCellValue(row, col)+"%"}}'+
			  			  '</span>',
	        category:"Overall",
			enableColumnResizing:false,
			visible:true,
			headerCellClass: 'header-col-item'
		},
		];
	
	$scope.changeToLCurrency = function(){
		$scope.fcy = 0;
		$scope.run($scope.calculationDate);
	};
	
	$scope.changeToFCurrency = function(){
		$scope.fcy = 1;
		$scope.run($scope.calculationDate);
	};
	
	$scope.options = { 
//			edit : function(entity){
//				RedirectionFactory.redirectToAboutTheDeal(entity.id);
//			},
			add: function() {
				
			},
			scrollable:true,
			headerGroupping:true,
			title:"portfolios",
	};
	
	
})