app.controller("activePortfolioCompaniesController",function($scope){
	$scope.showGrid = true ; 
	
	/***	grid initialization 	***/
	$scope.columnDefs = [
		{
			field: 'companyShortName',
		    headerCellLabel : 'Company Name',
		    type : 'string'
		},
		{
			field: 'funds',
		    headerCellLabel : 'Funds(s)',
		    type : 'object',
		    cellClass:'multiple-col',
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
			field: 'currency.name',
		    headerCellLabel : 'Currency',
		    type : 'string',
		},
		{
			field: 'office.officeName', 
		    headerCellLabel : 'Office',
		    type : 'string'
		},
		{
			field: 'countries', 
		    headerCellLabel : 'Country',
		    type : 'object',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
				           '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				           '			{{grid.appScope.countries(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
				           '		</span>'+
				           '	</span>'+
				           '</div>'+
				           '<div class="content-popover">'+
				           '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'countriesTpl.html\'" popover-placement="bottom-left"></i>'+
				           '	<script type="text/ng-template" id="countriesTpl.html">'+
				           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
				           '	</script>'+
				           '</div>',
	        columnFunctions :	{
	        	countries : function(country){
	        		return country.name;
	        	}
	        }
		},
		
		];
	$scope.refreshGrid = function(page){
		
	}
	$scope.refreshGrid(1);
	
	
	$scope.data = [];
	$scope.options = { 
			edit : function(entity){
				
			},
			add: function() {
				
			},
			title:"active portfolio companies",
	};
	
})