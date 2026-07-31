app.controller('activitiesAndMeetingsController',function($scope,$uibModal,Company,$timeout,NotificationMsg, uiGridConstants){
	/***********************************************************	initialize grid	Meetings	****************************************************************************/
	var companyFactory = new Company();
	$scope.loaderPage = true ; 
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	$scope.dealId = $scope.getId();

	$scope.refreshMeeting=function(){
		$scope.showMeetingGrid=false ;
		companyFactory.getDealMeetings($scope.dealId).then(function(data){
			$scope.meetingsData = data ;
			$scope.showMeetingGrid=true ;
			
			if($scope.showMeetingGrid==true &&  $scope.showActionGrid==true &&  $scope.showActivityGrid== true){
				$scope.loaderPage = false ; 
			}
			
		},function(error){
			console.log(error);
		})
	}
	
	$scope.meetingGridOption = { 
     		edit : function(entity){
     			$scope.addMeeting(entity);
     		},
     		add : function () {
     			$scope.addMeeting();
     		},
    		remove : function(row){
				var message="Do you really want to delete this Meeting ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				companyFactory.removeMeeting(row.id).then(function(data){
    				$scope.refreshMeeting();
    				})
    			})
				
			},
     		scrollable:true,
     		title:"meetings",
     		content :"meetings",
     	    withFixedHeaderSmall: true

     };

	$scope.columnDefsMeeting  = [
	{
		field: 'meetingDate',
	   	headerCellLabel : 'Date',
	   	type: 'date',
	   	minWidth:'100',
	   	cellFilter: 'date:\'dd/MM/yyyy\'',
	   	defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	   	
	},
	{
		field: 'type.value',
		displayName: 'Type',
	   	headerCellLabel : 'Type',
	   	type : 'string',
	   	minWidth:'100'
	},
	{
		field: 'subject',
		headerCellLabel : 'Subjet',
	   	type : 'string',
	   	minWidth:'100',
        cellFilter: 'htmlToPlaintext',
	},
	{
		field: 'attachment',
	   	headerCellLabel : 'Attachement',
	   	type : 'button',
	   	minWidth:'110',
	   	cellTemplate : '<div class="ui-grid-cell-contents" ng-show="row.entity.id">'+
	   				   '<a class="btn btn-default btn-action" ng-class="{\'disable-upload\':!row.entity.attachment}" title="Edit" ng-href="/africinvest-erp/rest/erp/files/download/{{row.entity.attachment.id}}"><i class="fa fa-download" aria-hidden="true"></i></a>'+
	   				   '<span>{{row.entity.attachment.name}}</span>'+
	   				   '</div>'
	   	               
	}
	] ;
	$scope.refreshMeeting();
	
	
	$scope.addMeeting = function(meeting){
		var modalInstance = $uibModal.open({
			templateUrl: 'addMeeting.html',
			backdrop : false,
			windowClass: 'modal-1',
	        resolve : {
	        	meetingToEdit : function(){
		        	var meetingCone = angular.copy(meeting);
		        	return meetingCone ;
		        },
		        dealId : function(){
		        	return $scope.dealId ;
		        }
	        },
			controller : 'addMeetingController',
		})
		modalInstance.result.then(function(result){
			
			if(result){
				$scope.loaderPage = true ; 
				companyFactory.getDealMeetings($scope.dealId).then(function(data){
					$scope.meetingsData = data ;
					$scope.loaderPage = false ; 
					NotificationMsg.successMsg('Success','Meeting is successfully saved');
				})
			}
		})
	}
	$scope.meetingControl = {addFunction: $scope.addMeeting};
	
	
	/*************************************************************	initialize grid	Actions & Next Steps	************************************************************/
	
	 $scope.refreshAction=function(){
		 $scope.showActionGrid=false ;
		 
		 companyFactory.getDealActions($scope.dealId).then(function(data){
			 $scope.actionsData = data ;
			 $scope.showActionGrid=true ;
			 
			 if($scope.showMeetingGrid==true &&  $scope.showActionGrid==true &&  $scope.showActivityGrid== true){
					$scope.loaderPage = false ; 
			 }
			
		 },function(error){
			 console.log(error);
		 });
	 }
		
	 $scope.actionGridOption = { 
			 edit : function(entity){
				 $scope.addAction(entity);
			 },
			 add : function () {
				 $scope.addAction();
			 },
			remove : function(row){
				var message="Do you really want to delete this Action ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				companyFactory.removeAction(row.id).then(function(data){
    				$scope.refreshAction();
    				})
    			})
				
			},
			 scrollable:true,
			 title:"action",
			 content:"action or step",
			 withFixedHeaderSmall: true
	 };
	 
	 $scope.columnDefsActions  = [
	{
		field: 'actionDate',
		headerCellLabel : 'Date',
		type: 'date',
		minWidth:'110',
		cellFilter: 'date:\'dd/MM/yyyy\'',
		defaultSort: {
	        direction: uiGridConstants.DESC,
	        priority: 0
	       },
	},
	{
		field: 'note',
		headerCellLabel : 'Note',
		minWidth:'120',
		type : 'string',
        cellFilter: 'htmlToPlaintext',
	},
	{
		field: 'owners',
		headerCellLabel : 'Owner(s)',
		isMultiple: true,
		type: 'object',
		minWidth:'120',
		cellClass:'multiple-col',
		cellTemplate : '<div class="content-participant">'+
		   			   '	<span class="{{col.field}} row-col">'+
					   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
					   '			{{grid.appScope.owners(item)+", "}}'+
		               '		</span>' + 
		               '	</span>' +
		               '</div>' +
		               '<div class="content-popover">'+
			           '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'ownersTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			           '	<script type="text/ng-template" id="ownersTpl.html">'+
			           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+item.lastName}}</span>' +
			           '	</script>'+
			           '</div>',
		columnFunctions :	{
			owners : function(aiUser){
				return aiUser.firstName+" "+aiUser.lastName; 
			}
		}	
	},
	{
		field: 'comment',
		headerCellLabel : 'Comment',
		minWidth:'130',
		type : 'string',
        cellFilter: 'htmlToPlaintext',
	},
	{
		field: 'progress',
		headerCellLabel : 'Progress',
		type : 'number',
		minWidth:'120'
	}
	] ;
	 $scope.refreshAction();
	 
	 $scope.addAction = function(action){
		 var modalInstance = $uibModal.open({
				templateUrl: 'addAction.html',
				backdrop : false,
				windowClass: 'modal-1',
				resolve : {
					actionToEdit : function(){
				        	var actionCone = angular.copy(action);
				        	return actionCone ;
				        },
				        dealId : function(){
				        	return $scope.dealId ;
				        }
				},
				controller : 'addActionController',
			})
			modalInstance.result.then(function(result){
				if(result){
					$scope.loaderPage = true ; 
					companyFactory.getDealActions($scope.dealId).then(function(data){
						$scope.actionsData = data;
						$scope.loaderPage = false ; 
						NotificationMsg.successMsg('Success','The action is successfully saved');
					})
				}
			})
	 }
	 $scope.actionControl = {addFunction: $scope.addAction};
	
	/**************************************************************************	initialize grid	Activities	*******************************************************************/

	 $scope.refreshActivity=function(){
		 $scope.showActivityGrid=false ;
		 companyFactory.getDealActivities($scope.dealId).then(function(data){
			 $scope.activitiesData = data ;
			 $scope.showActivityGrid=true ;
			 
			 if($scope.showMeetingGrid==true &&  $scope.showActionGrid==true &&  $scope.showActivityGrid== true){
					$scope.loaderPage = false ; 
			 }
					
		 },function(error){
			 console.log(error);
		 });
	 }
	 
	 $scope.activityGridOption = { 
			 edit : function(entity){
				 $scope.addActivity(entity);
			 },
			 add: function () {
				 $scope.addActivity();
			 },
			remove : function(row){
				var message="Do you really want to delete this Activity ?";
				var popupType = popupTypesEnum.CONFIRMATION;
    			var modalInstance = $uibModal.open({
    				templateUrl: 'alertDealList.html',
    				backdrop : false,
    				windowClass: 'modal-1',
    				controller :  'alertDealListController',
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
    				companyFactory.removeActivity(row.id).then(function(data){
    				$scope.refreshActivity();
    				})
    			})
				
			},
			 scrollable:true,
			 title: "activity",
			 content:"activity",
			 withFixedHeaderSmall: true
	 };
	 $scope.columnDefsActivities  = [
		 {
				field: 'introducedDate',
			    type: 'date',
			    cellFilter: 'date:\'dd/MM/yyyy\'',
			    headerCellLabel : 'Date',
			    minWidth:'140',
			    defaultSort: {
			        direction: uiGridConstants.DESC,
			        priority: 0
			       },
			},    
			{
				field: 'internalParticipants',
			    isMultiple: true,
			    type: 'object',
			    cellClass:'multiple-col',
			    minWidth:'170',
			    headerCellLabel : 'Internal Participants',
			    cellTemplate : '<div class="content-participant">'+
			    			   '<span class="{{col.field}} row-col">'+
			    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			    			   '{{grid.appScope.internalParticipants(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			    			   '</span>'+
			                   '</span></div>' +
			                   '<div class="content-popover">'+
			                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'"  popover-append-to-body="true"  popover-placement="bottom-left"></i>'+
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
			    cellClass:'multiple-col',
			    minWidth:'170',
			    headerCellLabel : 'External participants',
			    cellTemplate : '<div class="content-participant">'+
			    			   '<span class="{{col.field}} row-col">'+
			                   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			                   '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			                   '</span>'+
			                   '</span></div>'+
			                   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true"  popover-append-to-body="true" uib-popover-template="\'externalTpl.html\'" popover-placement="bottom-left"></i>'+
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
			    cellTemplate : '<div class="content-participant">'+
		      				   '<span class="{{col.field}} row-col">'+
		      				   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
		      				   '{{grid.appScope.relatedTo(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
		      				   '</span>' +
		      				   '</span>'+
		      				   '</div>' + 
		      				   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'relatedToTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			                   '<script type="text/ng-template" id="relatedToTpl.html">'+
			                   '<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span>' +
			                   '</script></div>',
			    columnFunctions :	{
			    relatedTo : function(relatedTo){
			    	return relatedTo.name; 
			    }
			    }	
			},
			{
				field: 'type.value',
				displayName: 'Type',
			    headerCellLabel : 'Type',
			    type : 'string',
			    minWidth:'140'
			},
			{
				field: 'subject',
			    headerCellLabel : 'Subject',
			    type : 'string',
			    minWidth:'140'
			},
			{
				field: 'notes',
			    headerCellLabel : 'Notes',
			    type : 'string',
			    minWidth:'140',
		        cellFilter: 'htmlToPlaintext',
			},                        
	];	
	 $scope.refreshActivity();
	 
	$scope.addActivity = function(activity){
		 var modalInstance = $uibModal.open({
				templateUrl: 'addActivity.html',
				backdrop : false,
				windowClass: 'modal-1',
				resolve : {
					activityToEdit : function(){
				        	var activityCone = angular.copy(activity);
				        	return activityCone ;
				        },
				    dealId : function(){
				        	return $scope.dealId ;
				        }
				},
				controller : 'addActivityController',
			})
			modalInstance.result.then(function(result){
				if(result){
					$scope.loaderPage = true ; 
					companyFactory.getDealActivities($scope.dealId).then(function(data){
						$scope.activitiesData = data ;
						$scope.loaderPage = false ; 
						NotificationMsg.successMsg('Success','The activity is successfully saved');
					})
				}
			})
	 }
	 $scope.activityControl = {addFunction: $scope.addActivity };
});