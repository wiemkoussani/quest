app.controller('fundRaisingController',function($scope,$uibModal,FundRaising,$timeout,NotificationMsg,RedirectionFactory){
	/***	initialization	***/
	$scope.fundRaisingToSave = {};
	$scope.loaderPage = true ;
	var currentPage =1 ;
	var fundRaisingFactory = new FundRaising();
	$scope.itemsPerPage = 20;
	
	$scope.columnDefs = [
	                     {
	                    	 field: 'fundName.name',
	                    	 displayName:'Fund Name ',
	                    	 headerCellLabel : 'Fund Name ',
	                    	 type : 'string',
	                    	 minWidth:'140'
	                     },
	                     {
	                    	 field: 'investor.shortName',
	                    	 displayName: 'Investor',
	                    	 headerCellLabel : 'Investor',
	                    	 type : 'string',
	                    	 minWidth:'120'
	                     } ,{
	                    	 field: 'temperature.value',
	                    	 displayName:'Temperature', 
	                    	 headerCellLabel : 'Temperature',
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
	                    	 headerCellLabel : 'Africinvest Leads',
	                    	 isMultiple: true,
	                    	 type: 'object',
	                    	 cellClass:'multiple-col',
	                    	 cellTemplate :'<div class="content-participant">'+
	   									   '	<span class="{{col.field}} row-col">'+
	   									   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
         	 							   '			{{grid.appScope.source(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
         	 							   '		</span>'+
         	 							   '	</span>'+
         	 							   '</div>'+
         	 							   '<div class="content-popover">'+
								   			   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'sourceTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
								   			   '	<script type="text/ng-template" id="sourceTpl.html">'+
								   			   '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span><br>' +
								   			   '	</script>'+
								   			   '</div>',
         	 				columnFunctions :	{
         	 					source : function(member){
	                 				return member.name; 
	                 			}
	                    	 },
	                    	 minWidth:'120'
	                     }
	                    
	                     ];
	
	$scope.showGrid=false ;
	var refresh = function(page,pageSize){
			$scope.loaderPage = true ;
			fundRaisingFactory.getFundRaisingByFundId($scope.id,page).then(function(data){
				$scope.data = data.results;
				/***	fundraising grid initialization	***/
				$scope.paginationOptions={
						totalItems: data.count,
						getPage : function(newPage,pageSize){
							$scope.currentPage = newPage;
							refresh(newPage,$scope.itemsPerPage);
						},
						itemsPerPage : $scope.itemsPerPage
				}
				$scope.showGrid=true ;
				$scope.loaderPage = false ;
				
			},function(error){
				console.log(error);
			});
		}
	
	refresh(1,$scope.itemsPerPage);
	
	$scope.options = { 
     		edit : function(entity){
     			
     			RedirectionFactory.redirectToFundRaisingDetails($scope.id,entity.id) ;
     		},
     		add : function () {
     			RedirectionFactory.redirectToFundRaisingProfile($scope.id) ;
     		},
     		remove : function(row){
				var message="Do you really want to delete this FundRaising ?";
				var modalInstance = $uibModal.open({
		    		templateUrl: 'alertDeleteFund.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
		    		controller : 'alertDeleteFundController',
		    		resolve :{
		    			message:function(){
		    				return message;
		    			}
		    		}
		    	});
				modalInstance.result.then(function(){
					fundRaisingFactory.removeFundRaising(row.id).then(function(){
						refresh($scope.currentPage,$scope.itemsPerPage);
					});
				});
    		},
     		
     		scrollable:true,
     		title : "funds raising",
     		content : "fund raising",
     		withFixedHeader : true
     };
	
	
})