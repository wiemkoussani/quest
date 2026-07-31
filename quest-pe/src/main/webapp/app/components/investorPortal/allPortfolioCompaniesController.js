app.controller("allPortfolioCompaniesController",function($scope,InvestorPortal,RedirectionPortalFactory){
	$scope.showGrid = true ; 
	var investorPortalFactory = new InvestorPortal();
	var dealStatusMap = {
			IDENTIFIED: "Identified",
			SCREENING_COMMITTEE: "Screening Commitee",
			TERM_SHEET: "Term Sheet",
			DUE_DILIGENCE: "Due Diligence",
			SIGNING: "Signing",
			IN_PORTFOLIO: "In Portfolio",
			EXITED: "Exited",
			DEAD: "Dead"
	};
	
	$scope.statusDeal = ["IDENTIFIED","SCREENING_COMMITTEE","TERM_SHEET","DUE_DILIGENCE","SIGNING","IN_PORTFOLIO","EXITED","DEAD"];
	
	/***	grid initialization 	***/
	$scope.columnDefs = [
		{
			field: 'companyName',
		    headerCellLabel : 'Company name',
		    type : 'string',
		    minWidth: '150'
		},
		{
			field: 'generatedStatus',
		    headerCellLabel : 'Deal Status',
		    type: 'string',
		    cellTemplate : '<span class="label" ng-class="{\'label-info\': row.entity[col.field] == \'Identified\',\'label-primary\': row.entity[col.field] == \'Screening Commitee\' || row.entity[col.field] == \'Term Sheet\',\'label-warning\': row.entity[col.field] == \'Due Diligence\',\'label-danger\': row.entity[col.field] == \'Signing\',\'label-success\': row.entity[col.field] == \'In Portfolio\',\'label-default\': row.entity[col.field] == \'Exited\' || row.entity[col.field] == \'Dead\', }">'+
			   '{{row.entity[col.field]}}'+
			   '</span>',
		    minWidth: '135'
		},
		{
			field: 'subStatus',
		    headerCellLabel : 'Sub status',
		    type : 'string',
		    minWidth: '120'
		},
		{
			field: 'funds',
		    headerCellLabel : 'Fund(s)',
		    type : 'object',
		    minWidth:'130',
		    cellClass:'multiple-col',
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
			field: 'totalDealSize',
		    headerCellLabel : 'Deal Size(Total)',
		    type : 'number',
		    minWidth: '150',
		    cellTemplate : '<span class="cell-height center-item">'+
		    			   '{{row.entity[col.field] | number}}'+
		    			   '</span>'
		},
		{
			field: 'currency.name',
		    headerCellLabel : 'Currency',
		    minWidth: '120',
		    type : 'string',
		    cellTemplate: '<span class="cell-height center-item">'+
						  '{{grid.getCellValue(row, col)}}'+
				          '</span>'
		},
		{
			field: 'closingProbability.value', 
		    headerCellLabel : 'Probability',
		    minWidth: '120',
		    type : 'string'
		},
		{
			field: 'office.officeName', 
		    headerCellLabel : 'Office in charge',
		    minWidth: '140',
		    type : 'string'
		},
		{
			field: 'country.name', 
		    headerCellLabel : 'Region',
		    minWidth:'100',
		    type : 'string'
		},
		{
			field: 'sourceName', 
		    headerCellLabel : 'Deal source',
		    minWidth:'130',
		    type : 'string'
		},
		{
			field: 'identifiedDate', 
		    headerCellLabel : 'Start date',
		    type : 'date',
		    minWidth: '110',
		    cellFilter: 'date:\'dd/MM/yyyy\'',
		}
	];
	$scope.refreshGrid = function(page){
		$scope.loaderPage = true ;
		investorPortalFactory.getAllPortfolios(page).then(function(data){
			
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
    			modifiedDeal['generatedStatus'] = dealStatusMap[item.dealStatus];
    			$scope.data.push(modifiedDeal);
    		});
    		$scope.loaderPage = false;
		})
	}
	$scope.refreshGrid(1);
	
	$scope.options = { 
			edit : function(entity){
				RedirectionPortalFactory.redirectToAboutTheDealPortal(entity.id);
			},
			add: function() {
				
			},
			scrollable:true,
			title:"portfolio companies",
	};
});