app.controller('dealsController',function($scope,$uibModal,$window,Deal,Company,AfricinvestEntity,NotificationMsg,RedirectionFactory,$timeout){
	/** Initialization **/
	$scope.showLastLevelSector=false;
	$scope.showPercentage=false;
	$scope.filterElement = false ;
	$scope.isDataFiltered = false;
	var companyFactory =new Company();
	$scope.itemsPerPage = 40;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	var dealStatusMap = {
			IDENTIFIED: "Identified",
			SCREENING_COMMITTEE: "Screening Committee",
			TERM_SHEET: "Term Sheet",
			DUE_DILIGENCE: "Due Diligence",
			SIGNING: "Signing",
			ON_HOLD: "On Hold",
			IN_PORTFOLIO: "In Portfolio",
			EXITED: "Exited",
			DEAD: "Dead"
	};
	
	
	$scope.hasAddDealPermission = false;
	$scope.hasRemoveDealPermission = false;
	$scope.hasExportDealsPermission = false;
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
		if($scope.roles[i]=="exportDealsToExcel"){
			$scope.hasExportDealsPermission=true;
		}
	}
	
	$scope.statusDeal = ["IDENTIFIED","SCREENING_COMMITTEE","TERM_SHEET","DUE_DILIGENCE","SIGNING","ON_HOLD","DEAD"];
	
	/***** display Deal Status in the multiselect ***/
	$scope.displayDealStatus = function(type){
		return dealStatusMap[type];
	}
	
	$scope.filter = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [],"dealTemperature" : []};
	var dealFactory = new Deal() ;
	var africinvestFactory = new AfricinvestEntity();
//	dealFactory.getFilterParameters().then(function(data){
//		$scope.filterParameters = data;
//	})
	/*** Sort ***/
	var sortCategoriesMap = {
			"hotDeal.rank": "Default sort",
			"creationDate" : "Chronologically",
			"process.currentStatus.name": "Deal Status",
			"firstInvestment.investmentEntity.shortName": "Fund",
	};
	$scope.sortCategories = ["hotDeal.rank","creationDate","process.currentStatus.name","firstInvestment.investmentEntity.shortName"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/****/
	$scope.showGrid = false ; 
	$scope.refreshGrid = function(page,itemsPerPage,sortParam){    	
		$scope.loaderPage = true ;
		$scope.isDataFiltered = false
		dealFactory.getDealsByPage(page,itemsPerPage,sortParam).then(function(data){
    		$scope.data = data.results;    		
    		
    		/***	define pagination option 	***/
    		$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage,sortParam) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
    		$timeout(function(){
    		  $scope.loaderPage = false ;
    		  $scope.showGrid = true ;
    		},500);

    	});
	}
	$scope.refreshGrid(1,$scope.itemsPerPage,$scope.sortParam);
	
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
			dealFactory.getFilteredDeals(page,$scope.filterDto,itemsPerPage).then(function(data){
			//$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
				$scope.data = data.results;
    		/***	define pagination option 	***/
			$scope.paginationOptions={
    				totalItems: data.count,
    				getPage:function(newPage,pageSize){
    					$scope.currentPage = newPage;
    					$scope.filterResult(newPage,$scope.paginationOptions.itemsPerPage) ;
    				},
    				itemsPerPage : itemsPerPage
    		};
	  		$timeout(function(){
	    		  $scope.loaderPage = false ;
	    		  $scope.showGrid = true ;
	    	},500);
		})
	}
	
	$scope.resetFilter = function(){
		$scope.filter = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
		$scope.filterDto = {"locations" : [],"sector" : [],"funds" : [],"status" : [],"officeInCharge" : [], "dealTemperature" : []};
		$scope.pageFilter = 1;
	}
	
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
			           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item +"."}}</span>' +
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
	},
//	{
//		field: 'identifiedDate', 
//	    headerCellLabel : 'Start date',
//	    type : 'date',
//	    width:'10%',
//	    cellFilter: 'date:\'dd/MM/yyyy\'',
//	},
	];
	
	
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
			add: function() {
				$scope.addNewDealCompany();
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
		    				$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage,$scope.sortParam) ;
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
	
	/** Modal Add New Company && New Deal **/
	$scope.addNewDealCompany = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addCompanyAndDeal.html',
	        backdrop : false,
	        size: 'lg',
	        windowClass: 'modal-1 deal-modal',
	        controller : 'addCompanyAndDealController'
	   });
		
		modalInstance.result.then(function(result){
			
			if($scope.isDataFiltered){
				$scope.filterResult($scope.itemPerPage);
			}else{
			if(result){
				$scope.refreshGrid(1,$scope.itemsPerPage);
			}
			}
			NotificationMsg.successMsg('Success','The deal was successfully saved');

			
			
		})
    };
    
    $scope.exportData = function(){
    	$scope.loaderPage = true ;
    	if($scope.isDataFiltered){
    		dealFactory.exportFilteredDeals($scope.filterDto).then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}else{
    		dealFactory.exportAllDeals().then(function(data){
    			var url = "/africinvest-erp/rest/erp/files/download/" + data.id;
    			window.location.href = url;
    			$scope.loaderPage = false ;
    		})
    	}
    }
    
	$scope.sort = function(){
		$scope.showGrid=false ;
		$scope.refreshGrid(1,$scope.itemsPerPage,$scope.filter.sortParam);
	}
})
