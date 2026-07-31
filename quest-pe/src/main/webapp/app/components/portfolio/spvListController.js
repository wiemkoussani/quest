app.controller('spvListController', function($scope,$uibModal,RedirectionFactory,SPV){
	/***	initialize grid	Contacts ***/
	$scope.filterElement = false ;
	var SPVFactory = new SPV();
	$scope.itemsPerPage = 20;
	$scope.showGrid = false ; 
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		SPVFactory.getSPVsByPage(page,itemsPerPage).then(function(data){
			$scope.data = [];
			$scope.data=data.results;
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
			field: 'shortName',
		    headerCellLabel : 'Short Name',
		    type : 'string',
		    minWidth:'120',
		},
	
		{
			field: 'dealsName',
			displayName: 'Deal',
		    headerCellLabel : 'Deal Name',
		    type : 'string',
		    minWidth:'110',
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
			   '<span class="{{col.field}} row-col">'+
			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			   '{{grid.appScope.dealsName(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			   '</span>'+
         '</span></div>' +
         '<div class="content-popover">'+
         '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
         '<script type="text/ng-template" id="internalTpl.html">'+
         '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item}}</span>' +
         '</script>'+
         '</div>',
         columnFunctions :	{
        	 dealsName : function(dealName){
         		return dealName;
         	}
         }
		},
		{
			field: 'active', 
			displayName:  'Status',
		    headerCellLabel : 'Active',
		    type : 'string',
		    minWidth:'100'
		},
		
		{
			field: 'juridiction',
			displayName: 'Juridiction',
		    headerCellLabel : 'Juridiction',
		    type : 'string',
		    minWidth:"120",
		},
		{
			field: 'directors',
			displayName: 'Directors',
		    headerCellLabel : 'Directors',
		    cellClass:'multiple-col',
		    type : 'string',
		    minWidth:"120",
		    cellTemplate : '<div class="content-participant">'+
			   '<span class="{{col.field}} row-col">'+
			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			   '{{grid.appScope.directors(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			   '</span>'+
            '</span></div>' +
            '<div class="content-popover">'+
            '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
            '<script type="text/ng-template" id="internalTpl.html">'+
            '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
            '</script>'+
            '</div>',
            columnFunctions :	{
            	directors : function(director){
            		return director.name;
            	}
            }
		},
		{
			field: 'authorizedSignatories', 
		    headerCellLabel : 'Authorized signatories',
		    type : 'string',
		    minWidth:"170",
		    cellClass:'multiple-col',
		    cellTemplate : '<div class="content-participant">'+
			   '<span class="{{col.field}} row-col">'+
			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			   '{{grid.appScope.authorizedSignatories(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			   '</span>'+
         '</span></div>' +
         '<div class="content-popover">'+
         '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
         '<script type="text/ng-template" id="internalTpl.html">'+
         '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
         '</script>'+
         '</div>',
         columnFunctions :	{
        	 authorizedSignatories : function(authorizedSignatory){
         		return authorizedSignatory.name;
         	}
         }
		}
		];
	$scope.options = { 
			edit : function(entity){
				RedirectionFactory.redirectToSpvProfile(entity.id);

			},
			add: function() {
				RedirectionFactory.redirectToSpvProfile();
			},
			remove: function(row){
				SPVFactory.verifieSpvDealExistence(row.id).then(function(data){
					console.log("data==>",data);
				
				if(!data.exist){
					var message="Do you really want to delete this SPV ?";
					var popupType = popupTypesEnum.CONFIRMATION;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertPortfolioList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller :  'alertPortfolioListController',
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
	    				SPVFactory.removeSpv(row.id).then(function(data){
	    				//$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage,$scope.sortParam.value) ;
	    				$scope.refreshGrid(1,$scope.itemsPerPage);
	    				})
	    			})
				}else{
					var message="This SPV can not be deleted!";
					var popupType = popupTypesEnum.WARNING;
					var modalInstance = $uibModal.open({
						templateUrl: 'alertPortfolioList.html',
						backdrop : false,
						windowClass: 'modal-1',
						controller : 'alertPortfolioListController',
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
				})
			},
			scrollable:true,
			title:"SPV",
			content:"SPV",
			withFixedHeader: true,
	};
});