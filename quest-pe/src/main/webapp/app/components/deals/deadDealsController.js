app.controller('deadDealsController',function($scope,$uibModal,$timeout,$location,$window,Deal,Company,RedirectionFactory){
	
	/***	Initialization	***/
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
	$scope.itemsPerPage = 20;
	var companyFactory = new Company();
	var dealFactory = new Deal() ; 
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.hasAddDealPermission = false;
	$scope.hasRemoveDealPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addDeal"){
			$scope.hasAddDealPermission=true;
		}
		if($scope.roles[i]=="removeDeal"){
			$scope.hasRemoveDealPermission=true;
		}
	}
	
	/***	refresh  ***/
	$scope.showGrid = false ; 
	$scope.refresh = function(page,itemsPerPage){
		$scope.loaderPage = true ;
    	dealFactory.getDeadDeals(page,itemsPerPage).then(function(data){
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
    		
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    					$scope.refresh(newPage,$scope.paginationOptions.itemsPerPage) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		
    		$scope.loaderPage = false ;
    		$scope.showGrid = true ; 
    		
    	});
    }
	
	$scope.refresh(1,$scope.itemsPerPage) ; 
	
	/***	grid initialization 	***/
	$scope.columnDefs = [
	{
		field: 'companyShortName',
	    headerCellLabel : 'Company',
	    type : 'string',
	    width:'9%',
	},
	{
		field: 'hotDeal.value',
	    headerCellLabel : 'Deal Temp.',
	    type : 'string',
	    width:'8%',
	},
	{
		field: 'funds',
	    headerCellLabel : 'Fund(s)',
	    type : 'object',
	    width:'10%',
	    cellClass:'multiple-col',
	    cellTemplate : '<div class="content-participant">'+
					   '	<span class="{{col.field}} row-col">'+
				       '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
				       '			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length-1)?", ":"" }}'+
				       '		</span>'+
				       '   </span>'+
				       '</div>'+
				       '<div class="content-popover">'+
				       '	<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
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
		field: 'dealStatus',
	    headerCellLabel : 'Deal Status',
	    type: 'string',
	    cellTemplate : '<span class="label" ng-class="{\'label-info\': row.entity[col.field] == \'Identified\',\'label-primary\': row.entity[col.field] == \'Screening Committee\' || row.entity[col.field] == \'Term Sheet\',\'label-warning\': row.entity[col.field] == \'Due Dilgence\',\'label-danger\': row.entity[col.field] == \'Signing\',\'label-success\': row.entity[col.field] == \'In Portfolio\',\'label-default\': row.entity[col.field] == \'Exited\' || row.entity[col.field] == \'On Hold\' || row.entity[col.field] == \'Dead\', \'default-grouping\': row.entity[col.field]!= \'Identified\' && row.entity[col.field] != \'Screening Committee\' && row.entity[col.field] != \'Term Sheet\'&& row.entity[col.field] != \'Signing\'&& row.entity[col.field] != \'Due Dilgence\'&& row.entity[col.field] != \'In Portfolio\'&& row.entity[col.field] != \'Exited\'&& row.entity[col.field] != \'Dead\'&& row.entity[col.field] != \'On Hold\'}">'+
		   '{{grid.getCellValue(row,col)}}'
	    +'</span>',
		   width:'9%',
	},
	{
		field: 'subStatus.value',
		displayName:'Sub status',
	    headerCellLabel : 'Substatus',
	    type : 'string',
	    width:'8%',
	},
	{
		field: 'sectors',
		displayName: 'Sector(s)',
	    isMultiple: true,
	    type: 'object',
	    cellClass:'multiple-col',
	    width:'12%',
	    headerCellLabel : 'Sector(s)',
	    cellTemplate : '<div class="content-participant">'+
	    			   '<span class="{{col.field}} row-col">'+
	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	    			   '{{grid.appScope.sectors(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	    			   '</span>'+
	                   '</span></div>' +
	                   '<div class="content-popover">'+
	                   '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
		               '<script type="text/ng-template" id="internalTpl.html">'+
		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
		               '</script>'+
		               '</div>',
	   columnFunctions :	{
		   sectors : function(sector){
			   return sector.name;
		   }
	   }		  
	},
	{
		field: 'country.name', 
		displayName:'Region',
	    headerCellLabel : 'Region',
	    width:'10%',
	    type : 'string'
	},
	
	{
		field: 'totalDealSize',
	    headerCellLabel : 'Deal Size',
	    type : 'number',
	    width:'9%',
	    cellTemplate : '<span class="cell-height info-item">'+
	    			   '{{row.entity[col.field] | number}}'+
	    			   '</span>'
	},
	{
		field: 'currency.name',
		displayName:'Currency',
	    headerCellLabel : 'Ccy',
	    width:'7%',
	    type : 'string',
	    cellTemplate: '<span class="cell-height info-item">'+
					  '{{grid.getCellValue(row, col)}}'+
			          '</span>'
	},
	{
		field: 'office.officeName', 
		displayName:'Office in charge',
	    headerCellLabel : 'Office',
	    width:'8%',
	    type : 'string'
	}
	];
	
	$scope.data = [];
	
	$scope.options = { 
			edit : function(entity){
				if($scope.hasAddDealPermission){
					RedirectionFactory.redirectToAboutTheDeal(entity.id);
				}else{
					var message="Sorry you do not have permission to edit deals";
					var popupType = popupTypesEnum.WARNING;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertDealList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertDealListController',
	    				resolve :{
	    					message:function(){
	    						return message;
	    					},
	    					popupType: function(){
	    						return popupType;
	    					},
	    				}
	    			});
				}
			},
     		add: function () {
    		},
    		remove : function(row){
				var companyId= companyFactory.getCompanyByDealId(row.id).id;
					if($scope.hasRemoveDealPermission){
						var message="Do you really want to delete this deal ?";
						var popupType = popupTypesEnum.CONFIRMATION;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertDealList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertDealListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
		    			modalInstance.result.then(function(){
		    				dealFactory.removeDeal(row.id).then(function(data){
		    				$scope.refresh(newPage,$scope.paginationOptions.itemsPerPage) ;
		    				})
		    			})
					}else{
						var message="Sorry you do not have permission to delete deals";
						var popupType = popupTypesEnum.WARNING;
		    			var modalInstance = $uibModal.open({
		    				templateUrl: 'alertDealList.html',
		    				backdrop : false,
		    				windowClass: 'modal-1',
		    				controller : 'alertDealListController',
		    				resolve :{
		    					message:function(){
		    						return message;
		    					},
		    					popupType: function(){
		    						return popupType;
		    					},
		    				}
		    			});
					}
    		},
    		scrollable:true,
    		title:"deals",
			content:"deal",
			withFixedHeader: true

     };
});