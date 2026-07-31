app.controller("profileFundRaisingOpportunitiesController",function($scope,$uibModal,Investor,FundRaising,NotificationMsg,RedirectionFactory){
	
	var investorFactory = new Investor();
	var fundRaisingFactory = new FundRaising();
	$scope.itemsPerPage = 20;
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.options = { 
     		edit : function(entity){
     			RedirectionFactory.redirectToFundRaisingDetails(entity.fundName.id,entity.id)
     		},
     		add : function(){
     			$scope.addFundRaising();
     		},
     		remove : function(row){
				var message="Do you really want to delete this FundRaising ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertInvestorList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller : 'alertInvestorListController',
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
					fundRaisingFactory.removeFundRaising(row.id).then(function(){
						$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage);
					});
				});
     		},
     		scrollable:true,
     		title:"fund raising",
     		content:"fund raising",
     		withFixedHeader: true

     };
	
	$scope.columnDefs = [
        {
       		field: 'fundName.name',
       		displayName:'Fund Name ',
       		headerCellLabel : 'Fund Name ',
       		type : 'string',
       		minWidth:'140'
        },
        {
       		field: 'fundRaisingStatus.value',
       		displayName: 'Fund Raising Status',
       		headerCellLabel : 'Fund Raising Status',
       		type: 'string',
       		minWidth:'180'
        },
        {
       		field: 'amount',
       		displayName: 'Amount',
       		headerCellLabel : 'Amount',
       		type: 'number',
       		cellTemplate : '<span class="cell-height info-item">'+
			   '{{row.entity[col.field] | number}}'+
			   '</span>',
       		minWidth:'180'
        },
        {
       		field: 'source',
       		headerCellLabel : 'Source',
       		isMultiple: true,
       		type: 'object',
       		cellClass:'multiple-col',
       		minWidth:'120',
       		cellTemplate :'<div class="content-participant">'+
						  '	<span class="{{col.field}} row-col">'+
						  '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						  '			{{grid.appScope.source(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
						  '		</span>'+
						  '	</span>'+
						  '</div>'+
						  '<div class="content-popover">'+
				   	      '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'sourceTpl.html\'" popover-placement="bottom-left"></i>'+
				   		  '	<script type="text/ng-template" id="sourceTpl.html">'+
				   		  '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName+" "+item.lastName+"."}}</span><br>' +
				   		  '	</script>'+
				   		  '</div>',
				columnFunctions :	{
					source : function(member){
						return member.firstName+" "+member.lastName; 
					}
				}	
        },
        {
        	field: 'temperature.value',
        	displayName:'Temperature',
       	 	headerCellLabel : 'Temperature',
       	 	type : 'string',
       	 	minWidth:'120'
        },
        {
       	 	field: 'nextAction',
       	 	headerCellLabel : 'Next Action',
       	 	type : 'string',
       	 	minWidth:'130'
        }
        ];
	
	$scope.showGrid=false;
	$scope.refreshGrid = function(page,itemsPerPage){
		$scope.loaderPage = true ;
		investorFactory.getFundRaisingOpportunitiesByInvestorId($scope.investorId,page,itemsPerPage).then(function(data){
			$scope.data = data.results ;
			
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.currentPage = newPage;
						$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) 
					},
					itemsPerPage : itemsPerPage
			}
			 
			$scope.loaderPage = false ;
			$scope.showGrid=true ;
		})
	}
	
	$scope.refreshGrid(1,$scope.itemsPerPage) ;
	
	$scope.addFundRaising = function(entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundRaising.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	  		    entity : function(){
		        	return entity ;
		        },
		        id : function(){
	        		return $scope.investorId;
	        	},
	        },
	        controller : 'addFundRaisingController',
	      });
		
		modalInstance.result.then(function(result){
			$scope.refreshGrid(1,$scope.itemsPerPage) ;
			NotificationMsg.successMsg('Success','Fund raising opportunity saved successfully');
		})
    }
	
});