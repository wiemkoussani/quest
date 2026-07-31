app.controller('portfolioController', function($scope,InvestorPortal,$uibModal,RedirectionPortalFactory){
	/***	initialize grid	Contacts ***/
	console.log('just be nice a love the people');
	$scope.filterElement = false ;
	$scope.fcy = 0;
	$scope.itemPerPage = 20;
	var investorPortalFactory = new InvestorPortal();	
	$scope.refreshGrid = function(page,date){
		$scope.loaderPage = true ;
		$scope.showGrid = false ; 
		
		investorPortalFactory.getAllPortfolios(page,date.getTime(),$scope.fcy,$scope.itemPerPage).then(function(data){
			$scope.data = [];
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
	
	/***	refresh function ***/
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
	
	/***	grid initialization 	***/
	$scope.columnDefs = [
		{
			field: 'companyName',
		    headerCellLabel : 'Company',
		    displayName: 'Company',
		    type : 'string',
		    minWidth:'120',
		    category:"none",
		    visible:true,
		},
		{
			field: 'funds',
		    headerCellLabel : 'Funds(s)',
		    displayName: '% Held',
		    type : 'object',
		    cellClass:'multiple-col',
		    minWidth:'120',
		    visible:true,
		    category:"none",
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
					       '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
					       '			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length-1)?", ":"" }}'+
					       '		</span>'+
					       '   </span>'+
					       '</div>'+
					       '<div class="content-popover">'+
					       '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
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
		    visible:true,
		    category:"none"
		},
		{
			field: 'portfolioSimulation.lastInvestmentDate',
		    headerCellLabel : 'Exit/Val. Date',
		    displayName: 'Exit/Val. Date',
		    type : 'date',
		    cellFilter: 'date:\'dd/MM/yyyy\'',
		    minWidth:'150',
			visible:true,
			category:"none"
		},
		{
			field: 'investedInEquity',
		    headerCellLabel : 'Inv.Equity',
		    displayName: 'Inv.Equity',
		    type : 'string',
		    minWidth:'130',
		    visible:true,
		    category:"none",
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
		    visible:true,
		    category:"none",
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
		    visible:true,
		    category:"none",
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.field] | number}}'+
			   			   '</span>'
		},{
			field: 'portfolioSimulation.held',
		    headerCellLabel : '% Held',
		    displayName: '% Held',
		    type : 'string',
			cellTemplate: '<span class="cell-height center-item">'+
						  '{{grid.getCellValue(row, col)+"%"}}'+
					      '</span>',
			minWidth:'100',
		    visible:true,
		    category:"none"
		},
		{
			field: 'portfolioSimulation.divested',
		    headerCellLabel : '% divest',
		    displayName: '% divest',
		    type : 'string',
		    cellTemplate: '<span class="cell-height center-item">'+
			  			  '{{grid.getCellValue(row, col)+"%"}}'+
			  			  '</span>',
	        minWidth:'100',
		    visible:true,
		    category:"none"
		},
		{
			field: 'portfolioSimulation.costOfExited',
		    headerCellLabel : 'Cost.Exited',
		    displayName:'Cost.Exited',
		    type : 'string',
		    minWidth:'130',
		    visible:true,
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    cellClass:"delimiter-lft",
		    headerCellClass: 'header-col-item delimter-header'
		},
		{
			field: 'dividendsAndInterests',
		    headerCellLabel : 'Div.Int',
		    displayName:'Div.Int',
		    type : 'string',
		    minWidth:'140',
		    visible:true,
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item',
		    cellTemplate : '<span class="cell-height center-item">'+
			   			   '{{row.entity.portfolioSimulation[col.field] | number}}'+
			   			   '</span>'
		},
		{
			field: 'portfolioSimulation.realizedProceeds',
		    headerCellLabel : 'Exit.Proceeds',
		    displayName:'Exit.Proceeds',
		    type : 'string',
		    minWidth:'130',
		    visible:true,
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.capitalGain',
		    headerCellLabel : 'Cap.Gain',
		    displayName:'Cap.Gain',
		    type : 'string',
		    minWidth:'120',
		    visible:true,
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.costMultiple',
		    headerCellLabel : 'Cost.Mult',
		    displayName:'Cost.Mult',
		    type : 'string',
		    minWidth:'120',
		    visible:true,
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.grossIrr',
		    headerCellLabel : 'IRR',
		    displayName:'IRR',
		    type : 'string',
		    cellTemplate: '<span class="cell-height center-item">'+
				  		  '{{grid.getCellValue(row, col)+"%"}}'+
				  		  '</span>',
		    minWidth:'120',
		    visible:true,
		    category:"Realized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.costOfUnrealized',
		    headerCellLabel : 'Cost.Unrealiz',
		    displayName:'Cost.Unrealiz',
		    type : 'string',
		    minWidth:'140',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    cellClass:"delimiter-lft",
		    headerCellClass: 'header-col-item delimter-header'
		},
		{
			field: 'portfolioSimulation.unrealizedDividendsAndInterests',
		    headerCellLabel : 'Div.Int',
		    displayName:  'Div.Int',
		    type : 'string',
		    minWidth:'140',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.fmv',
		    headerCellLabel : 'FMV',
		    displayName: 'FMV',
		    type : 'string',
		    minWidth:'120',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.unrealizedCapitalGain',
		    headerCellLabel : 'Cap.Gain',
		    displayName:'Cap.Gain',
		    type : 'string',
		    minWidth:'120',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.unrealizedCostMultiple',
		    headerCellLabel : 'Cost.Mult',
		    displayName: 'Cost.Mult',
		    type : 'string',
		    minWidth:'120',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.unrealizedGrossIrr',
		    headerCellLabel : 'IRR',
		    displayName:'IRR',
		    type : 'string',
		    minWidth:'130',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    cellTemplate: '<span class="cell-height center-item">'+
			  			  '{{grid.getCellValue(row, col)+"%"}}'+
			  			  '</span>',
	        headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.valuationMethod.value',
		    headerCellLabel : 'Val.Method',
		    displayName:'Val.Method',
		    type : 'string',
		    minWidth:'145',
		    visible:true,
		    category:"Unrealized Portfolio",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.overallCapitalGain',
		    headerCellLabel : 'Cap.Gain',
		    displayName:'Cap.Gain',
		    type : 'string',
		    minWidth:'145',
		    visible:true,
		    category:"Overall",
		    enableColumnResizing:false,
		    cellClass:"delimiter-lft",
		    headerCellClass: 'header-col-item delimter-header'
		},
		{
			field: 'portfolioSimulation.overallCostMultiple',
		    headerCellLabel : 'Cost.Mult',
		    displayName:'Cost.Mult',
		    type : 'string',
		    minWidth:'145',
		    visible:true,
		    category:"Overall",
		    enableColumnResizing:false,
		    headerCellClass: 'header-col-item'
		},
		{
			field: 'portfolioSimulation.overallGrossIrr',
		    headerCellLabel : 'IRR',
		    displayName:'IRR',
		    type : 'string',
		    minWidth:'120',
		    visible:true,
		    category:"Overall",
		    enableColumnResizing:false,
		    cellTemplate: '<span class="cell-height center-item">'+
			  			  '{{grid.getCellValue(row, col)+"%"}}'+
			  			  '</span>',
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
			edit : function(entity){
				RedirectionPortalFactory.redirectToAboutTheDeal(entity.id);
			},
			add: function() {
				
			},
			scrollable:true,
			headerGroupping:true,
			title:"portfolios",
			content:"portfolio"
	};
});