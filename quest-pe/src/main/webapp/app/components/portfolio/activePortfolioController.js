app.controller('activePortfolioController', function($scope,Portfolio,$uibModal,RedirectionFactory){
	/***	initialize grid	Contacts ***/
	$scope.filterElement = false ;
	var portfolioFactory = new Portfolio();
	$scope.itemsPerPage = 20;
	$scope.showGrid = false ; 
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
	
		
		portfolioFactory.getActivePortfolio(page,itemsPerPage).then(function(data){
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
    					$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    	});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage);
	
	/***	refresh function ***/

	
	/***	grid initialization 	***/
	$scope.columnDefs = [
		{
			field: 'companyShortName',
		    headerCellLabel : 'Company',
		    type : 'string',
		    minWidth:'120',
		},
		{
			field: 'companyStatus',
		    headerCellLabel : 'Company Status',
		    type: 'string',
		    cellTemplate : '<span class="label" ng-class="{\'label-info\': row.entity[col.field] == \'Pipeline\',\'label-primary\': row.entity[col.field] == \'Screening Committee\' || row.entity[col.field] == \'Term Sheet\',\'label-warning\': row.entity[col.field] == \'Due Dilgence\',\'label-danger\': row.entity[col.field] == \'Signing\',\'label-success\': row.entity[col.field] == \'In Portfolio\',\'label-default\': row.entity[col.field] == \'Exited\' || row.entity[col.field] == \'On Hold\' || row.entity[col.field] == \'Dead\', \'default-grouping\': row.entity[col.field]!= \'Identified\' && row.entity[col.field] != \'Screening Committee\' && row.entity[col.field] != \'Term Sheet\'&& row.entity[col.field] != \'Signing\'&& row.entity[col.field] != \'Due Dilgence\'&& row.entity[col.field] != \'In Portfolio\'&& row.entity[col.field] != \'Exited\'&& row.entity[col.field] != \'Dead\'&& row.entity[col.field] != \'On Hold\'}">'+
			   '{{grid.getCellValue(row,col)}}'
		    +'</span>',
		    minWidth:'120',
		},
		{
			field: 'funds',
		    headerCellLabel : 'Funds(s)',
		    type : 'object',
		    minWidth:'140',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
					       '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
					       '			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length-1)?", ":"" }}'+
					       '		</span>'+
					       '   </span>'+
					       '</div>'+
					       '<div class="content-popover">'+
					       '	<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-placement="bottom-left"></i>'+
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
			field: 'currency.name',
			displayName: 'Currency',
		    headerCellLabel : 'Currency',
		    type : 'string',
		    minWidth:'110',
		},
		{
			field: 'office.officeName', 
			displayName:  'Office',
		    headerCellLabel : 'Office',
		    type : 'string',
		    minWidth:'100'
		},
		{
			field: 'country.name', 
		    headerCellLabel : 'Country',
		    type : 'object',
		    minWidth:'120',
		    //cellClass:'multiple-col',
//		    cellTemplate : '<div class="content-participant">'+
//						   '	<span class="{{col.field}} row-col">'+
//				           '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
//				           '			{{grid.appScope.countries(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
//				           '		</span>'+
//				           '	</span>'+
//				           '</div>'+
//				           '<div class="content-popover">'+
//				           '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'countriesTpl.html\'" popover-placement="bottom-left"></i>'+
//				           '	<script type="text/ng-template" id="countriesTpl.html">'+
//				           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
//				           '	</script>'+
//				           '</div>',
//	        columnFunctions :	{
//	        	countries : function(country){
//	        		return country.name;
//	        	}
//	        }
		},
		{
			field: 'currency.name',
			displayName: 'Regions',
		    headerCellLabel : 'Regions',
		    type : 'string',
		    minWidth:"120",
		},
		{
			field: 'currency.name',
			displayName: 'Industry',
		    headerCellLabel : 'Industry',
		    type : 'string',
		    minWidth:"120",
		},
		{
			field: 'sourceName', 
		    headerCellLabel : 'Deal source',
		    type : 'string',
		    minWidth:"130",
		},
		{
			field: 'identifiedDate', 
		    headerCellLabel : 'Start date',
		    type : 'date',
		    cellFilter: 'date:\'dd/MM/yyyy\'',
		    minWidth:"140",
		},
		];
	
	
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectToAboutTheDeal(entity.id);
			},
			add: function() {
				$scope.addNewDealCompany();
			},
			scrollable:true,
			title:"Active Portfolio",
			content:"Active Portfolio",
			withFixedHeader: true,
	};
});