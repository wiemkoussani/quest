app.controller("investorActivitiesController",function ($scope,$uibModal,Investor,NotificationMsg,$timeout) {
	var investorFactory = new Investor();
	$scope.itemsPerPage = 20;
	$scope.showFundRaisingActivities=false;
	/******************************		Activity 	************************************/
	$scope.activitiesColumnDefs=[
	{
		field : 'introducedDate',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy\'',
	    headerCellLabel :'Creation date',
	    minWidth:'140'
	},
	{
		field: 'internalParticipants',
	    isMultiple: true,
	    type: 'object',
	    minWidth:'170',
	    cellClass:'multiple-col',
	    headerCellLabel : 'Internal Participants',
	    cellTemplate : '<div class="content-participant">'+
	    			   '<span class="{{col.field}} row-col">'+
	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	    			   '{{grid.appScope.internalParticipants(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	    			   '</span>'+
	                   '</span></div>' +
	                   '<div class="content-popover">'+
	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
		               '<script type="text/ng-template" id="internalTpl.html">'+
		               '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName + " " + item.lastName +"."}}</span>' +
		               '</script>'+
		               '</div>',
	   columnFunctions :	{
		   internalParticipants : function(participant){
			   return participant.firstName + " "+ participant.lastName;
		   }
	   }		  
	},
	{
		field: 'externalParticipants',
	    isMultiple: true,
	    type: 'object',
	    minWidth:'170',
	    cellClass:'multiple-col',
	    headerCellLabel : 'External participants',
	    cellTemplate : '<div class="content-participant">'+
	    			   '<span class="{{col.field}} row-col">'+
	                   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	                   '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	                   '</span>'+
	                   '</span></div>'+
	                   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'externalTpl.html\'" popover-placement="bottom-left"></i>'+
	                   '<script type="text/ng-template" id="externalTpl.html">'+
	                   '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{grid.appScope.externalParticipants(item)+"."}}</span>' +
	                   '</script></div>',
	   columnFunctions :	{
		   externalParticipants : function(participant){
				   return participant.firstName + " "+ participant.lastName; 

		   }
	   }	
	},
	{
		field: 'relatedTo',
	    headerCellLabel : 'Related to',
	    isMultiple: true,
	    type: 'object',
	    minWidth:'170',
	    cellClass:'multiple-col',
        cellTemplate :  '<div class="content-participant">'+
						'	<span class="{{col.field}} row-col">'+
						'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						'			{{grid.appScope.relatedTo(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
					    '		</span>'+
					    '	</span>'+
					    '</div>'+
					    '<div class="content-popover">'+
					    '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'relatedToTpl.html\'" popover-placement="bottom-left"></i>'+
				    	'	<script type="text/ng-template" id="relatedToTpl.html">'+
					    '    	<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
					    '	</script>'+
					    '</div>',
	    columnFunctions :	{
	    	relatedTo : function(relatedTo){
	    		return relatedTo.name; 
	    	}
	    }	
	},
	{
		field: 'introducer.name',
		displayName:'Created By',
	    headerCellLabel : 'Created By',
	    type : 'string',
	    minWidth:'160'
	},
	{
		field : 'type.value',
		displayName:'Type',
	    headerCellLabel :'Type',
	    minWidth:'140'
	},
	{
		field : 'subject',
	    headerCellLabel :'subject',
	    minWidth:'120'
	},
	{
		field : 'notes',
	    headerCellLabel :'Notes',
	    minWidth:'120',
        cellFilter: 'htmlToPlaintext',
	}
	];
	
	$scope.showGrid = false ;
	$scope.refreshGrid = function(page,itemsPerPage){
			$scope.loaderPage = true
			if($scope.showFundRaisingActivities){
				investorFactory.getFundRaisingActivitiesByInvestorId($scope.investorId,page,itemsPerPage).then(function(data){
					$scope.data = data.results;
					$scope.paginationOptions={
							totalItems: data.count,
							getPage:function(newPage){
								$scope.currentPage=newPage;
								$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage) 
							},
							itemsPerPage : itemsPerPage
					}
					$scope.showGrid=true ;
					$scope.loaderPage = false;
				})
			}
			else {
				investorFactory.getActivities($scope.investorId,page,itemsPerPage).then(function(data){
					$scope.data = data.results;
					$scope.paginationOptions={
							totalItems: data.count,
							getPage:function(newPage){
								$scope.currentPage = newPage;
								$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage);
							},
							itemsPerPage : itemsPerPage
					}
					$scope.showGrid=true ;
					$scope.loaderPage = false;
				})
			}
			
	}
	
	$scope.refreshGrid(1,$scope.itemsPerPage) ;
	

	$scope.activitiesOptions= {
			edit : function(entity){
				$scope.addActivity(entity);
				},
			add : function () {
				$scope.addActivity();
			},
	 		remove : function(row){
				var message="Do you really want to delete this Activity ?";
				var modalInstance = $uibModal.open({
		    		templateUrl: 'alertDeleteInvestor.html',
		    		backdrop : false,
		    		windowClass: 'modal-1',
		    		controller : 'alertDeleteInvestorController',
		    		resolve :{
		    			message:function(){
		    				return message;
		    			}
		    		}
		    	});
				modalInstance.result.then(function(){
					investorFactory.removeInvestorActivity(row.id).then(function(){
						$scope.showGrid = false ;
						$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage) ;
					});
				});
    		},
			scrollable:true,
			title : "activities",
			content: "activity",
			withFixedHeader: true
	}
	
	
	$scope.addActivity = function(activity){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addActivity.html',
	        backdrop : false,
	        resolve : {
		        activityToEdit : function(){
		        	return angular.copy(activity);
		        },
		        investorId : function(){
		        	return $scope.investorId;
		        }
	        },
	        windowClass: 'modal-1',
	        controller : 'addActivityController',
	      });
		
		modalInstance.result.then(function(resultActivity){
			$scope.refreshGrid(1,$scope.itemsPerPage);
			NotificationMsg.successMsg('Success','The activity was successfully saved');
		});	
	}
	
	$scope.getFundRaisingActivities=function(){
		$scope.showFundRaisingActivities=true;
		$scope.refreshGrid(1,20) ;
	}
	$scope.getAllActivities=function(){
		$scope.showFundRaisingActivities=false;
		$scope.refreshGrid(1,20) ;
	}
	
	
});