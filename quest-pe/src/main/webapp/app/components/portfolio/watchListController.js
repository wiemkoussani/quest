app.controller('watchListController', function($scope,Portfolio,$uibModal,RedirectionFactory){
	/***	initialize grid	Contacts ***/
	$scope.filterElement = false ;
	var portfolioFactory = new Portfolio();	
	$scope.itemsPerPage = 20;
	$scope.showGrid = false ; 
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		portfolioFactory.getWatchList(page,itemsPerPage).then(function(data){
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
		    headerCellLabel : 'Company Name',
		    type : 'string',
		    minWidth:'140'
		},
		{
			field: 'funds',
		    headerCellLabel : 'Funds(s)',
		    type : 'object',
		    cellClass:'multiple-col',
		    minWidth:'110',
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
			field: 'currency.name',
			displayName:'Currency',
		    headerCellLabel : 'Currency',
		    type : 'string',
		    minWidth:'110'
		},
		{
			field: 'office.officeName', 
			displayName:'Office',
		    headerCellLabel : 'Office',
		    type : 'string',
		    minWidth:'90'
		},
		{
			field: 'country.name', 
			displayName:'Country',
		    headerCellLabel : 'Country',
		    type : 'string',
		    minWidth:'100'
		},
		{
			field: 'sectors', 
		    headerCellLabel : 'Industry',
		    type : 'object',
		    cellClass:'multiple-col',
		    minWidth:'110',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
				           '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				           '			{{grid.appScope.sectors(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				           '		</span>'+
				           '	</span>'+
				           '</div>'+
				           '<div class="content-popover">'+
				           '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'countriesTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
				           '	<script type="text/ng-template" id="countriesTpl.html">'+
				           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
				           '	</script>'+
				           '</div>',
	        columnFunctions :	{
	        	sectors : function(sector){
	        		return sector.name;
	        	}
	        }
		},
		{
			field: 'sourceName', 
		    headerCellLabel : 'Deal source',
		    type : 'string',
		    minWidth:'130'
		},
		{
			field: 'identifiedDate', 
		    headerCellLabel : 'Start date',
		    type : 'date',
		    cellFilter: 'date:\'dd/MM/yyyy\'',
		    minWidth:'120'
		},
		];
	
	
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectToAboutTheDeal(entity.id);
			},
			add: function() {
				$scope.addNewDealCompany();
			},
			scrollable: true,
			title:"watch list",
			withFixedHeader: true,

	};
});