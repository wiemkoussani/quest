app.controller('activeDealsController',function($scope,$uibModal,$timeout,$window,$location,Deal,Company,AfricinvestEntity,RedirectionFactory){
	
	/***	Initialization	***/
	var dealStatusMap = {
			IDENTIFIED: "Identified",
			SCREENING_COMMITTEE: "Screening Commitee",
			TERM_SHEET: "Term Sheet",
			DUE_DILIGENCE: "Due Diligence",
			SIGNING: "Signing",
			IN_PORTFOLIO: "In Portfolio",
			ON_HOLD: "On Hold",
			EXITED: "Exited",
			DEAD: "Dead"
	};
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.itemsPerPage = 20;
	var dealFactory = new Deal() ; 
	var companyFactory= new Company();
	var africinvestFactory = new AfricinvestEntity();
	$scope.filterElement = false ;
	$scope.isDataFiltered = false;
	$scope.filter = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [],"dealTemperature" : []};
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
	$scope.refresh = function(page,itemsPerPage) {
		$scope.loaderPage = true ;
		$scope.isDataFiltered = false;
    	dealFactory.getActiveDeals(page,itemsPerPage).then(function(data){
    		$scope.data = data.results;  		
    		/***	define pagination option 	***/
    		$scope.paginationOptions = {
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    					$scope.refresh(newPage,$scope.paginationOptions.itemsPerPage) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
      		$timeout(function(){
	    		  $scope.loaderPage = false ;
	    		  $scope.showGrid = true ;
	    	},500);
    	});
    }
	$scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement	
		$timeout(function(){
			if($scope.filterElement){
				dealFactory.getFilterParameters().then(function(data){
					$scope.filterParameters = data;
				})
			}		
		},1000);
	}
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
			$scope.funds =[];
			if(word){
				$scope.showFundyLoader = true;
				africinvestFactory.getFoundFunds(word).then(function(data){
					$scope.funds = data;
					$scope.showFundyLoader = false;
				})
			}
		} 
	$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
	$scope.pageFilter = 1;
	$scope.showGrid=false ;
	$scope.filterResult = function(page,itemsPerPage){
		$scope.isDataFiltered = true;
			for(var i = 0;i < $scope.filter.locations.length; i ++){
				$scope.filterDto.locations.push($scope.filter.locations[i].id);
			}
			for(var i = 0;i < $scope.filter.sector.length; i ++){
				$scope.filterDto.sector.push($scope.filter.sector[i].id);
			}
			for(var i = 0;i < $scope.filter.funds.length; i ++){
				$scope.filterDto.funds.push($scope.filter.funds[i].id);
			}
			for(var i = 0;i < $scope.filter.officeInCharge.length; i ++){
				$scope.filterDto.officeInCharge.push($scope.filter.officeInCharge[i].id);
			}
			for(var i = 0;i < $scope.filter.dealTemperature.length; i ++){
				$scope.filterDto.dealTemperature.push($scope.filter.dealTemperature[i].id);
			}
			$scope.filterDto.status = $scope.filter.status;
			
			$scope.loaderPage = true ;
			$scope.data = [];
			if(($scope.filterDto.status.length<1) && ($scope.filterDto.locations.length < 1) && ($scope.filterDto.sector.length < 1) &&
					($scope.filterDto.funds.length < 1) && ($scope.filterDto.officeInCharge.length < 1)&&($scope.filterDto.dealTemperature.length <1)){
				$scope.refresh(1,$scope.itemsPerPage) ; 
			}
			else{
				dealFactory.getFilteredDeals(page,$scope.filterDto,itemsPerPage).then(function(data){
					$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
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
		    					$scope.currentPage = newPage;
		    					$scope.filterResult(newPage,$scope.paginationOptions.itemsPerPage) ;
		    				},
		    				itemsPerPage : itemsPerPage
		    		};
					$scope.showGrid = true ; 
		    		$scope.loaderPage = false ;
				})
			}
			
	}
	$scope.statusDeal = ["IDENTIFIED","SCREENING_COMMITTEE","TERM_SHEET","DUE_DILIGENCE","SIGNING","ON_HOLD"];
	/***** display Deal Status in the multiselect ***/
	$scope.displayDealStatus = function(type){
		return dealStatusMap[type];
	}
	$scope.resetFilter = function(){
		$scope.filter = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
		$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
		$scope.pageFilter = 1;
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
	
//	$scope.data = [];
	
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
		    					$scope.refresh($scope.currentPage,$scope.itemsPerPage) ;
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