app.controller('activitiesController',function($scope,$uibModal,$window,Activity,$timeout,NotificationMsg){
	
	/***	initialization 	***/
	var activityFactory = new Activity();
	var displayActivitiesParam="all";
	$scope.allActivitiesSelected=true;
	$scope.previousActivitiesSelected=false;
	$scope.upcomingActivitiesSelected=false;
	$scope.loaderPage = true ;
	var currentPage = 1 ;
	$scope.itemsPerPage = 20;
	
	$scope.hasAddContactPermission = false;
	$scope.hasAddActivityPermission = false;
	$scope.hasAddCompanyPermission = false;
	$scope.hasRemoveActivityPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addContact"){
			$scope.hasAddContactPermission=true;
		}
		if($scope.roles[i]=="addActivity"){
			$scope.hasAddActivityPermission=true;
		}
		if($scope.roles[i]=="addCompany"){
			$scope.hasAddCompanyPermission=true;
		}
		if($scope.roles[i]=="removeActivity"){
			$scope.hasRemoveActivityPermission=true;
		}
	}
	
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.columnDefs = [
	{
		field: 'introducedDate',
	    type: 'date',
	    cellFilter: 'date:\'dd/MM/yyyy\'',
	    headerCellLabel : 'Date',
	    width:'10%'
	},    
	{
		field: 'internalParticipants',
	    isMultiple: true,
	    type: 'object',
	    cellClass:'multiple-col',
	    width:'17%',
	    headerCellLabel : 'Internal Participants',
	    cellTemplate : '<div class="content-participant">'+
	    			   '<span class="{{col.field}} row-col">'+
	    			   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	    			   '{{grid.appScope.internalParticipants(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	    			   '</span>'+
	                   '</span></div>' +
	                   '<div class="content-popover">'+
	                   '<i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-placement="bottom-left"></i>'+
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
	    width:'17%',
	    headerCellLabel : 'External participants',
	    cellTemplate : '<div class="content-participant">'+
	    			   '<span class="{{col.field}} row-col">'+
	                   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	                   '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	                   '</span>'+
	                   '</span></div>'+
	                   '<div class="content-popover"><i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'externalTpl.html\'" popover-placement="bottom-left"></i>'+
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
	    cellClass:'multiple-col',
	    width:'14%',
	    cellTemplate : '<div class="content-participant">'+
      				   '<span class="{{col.field}} row-col">'+
      				   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
      				   '{{grid.appScope.relatedTo(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
      				   '</span>' +
      				   '</span>'+
      				   '</div>' + 
      				   '<div class="content-popover"><i title="Show more" ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" popover-append-to-body="true" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'relatedToTpl.html\'" popover-placement="bottom-left"></i>'+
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
		displayName:'Type',
	    headerCellLabel : 'Type',
	    type : 'string',
	    width:'8%',
	},
	{
		field: 'subject',
	    headerCellLabel : 'Subject',
	    type : 'string',
	    width:'11%',
	},
	{
		field: 'notes',
	    headerCellLabel : 'Notes',
	    type : 'string',
	    width:'12%',
        cellFilter: 'htmlToPlaintext',
	},                   
	];
	
	$scope.options = { 
			edit : function(entity){
				if($scope.hasAddActivityPermission){
					$scope.addActivity(entity);
				}else{
					var message="Sorry you do not have permission to edit activities";
					var popupType = popupTypesEnum.WARNING;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertContactList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertContactListController',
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
			add : function(){
				$scope.addActivity();
     		},
     		remove : function(row){
     			if($scope.hasRemoveActivityPermission){
     				var message="Do you really want to delete this Activity ?";
    				var modalInstance = $uibModal.open({
    		    		templateUrl: 'alertDeleteContact.html',
    		    		backdrop : false,
    		    		windowClass: 'modal-1',
    		    		controller : 'alertDeleteContactController',
    		    		resolve :{
    		    			message:function(){
    		    				return message;
    		    			}
    		    		}
    		    	});
    				modalInstance.result.then(function(){
    					activityFactory.removeActivity(row.id).then(function(){
    						$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage) ;
    					});
    				});
     			}else{
     				var message="Sorry you do not have permission to delete activities";
					var popupType = popupTypesEnum.WARNING;
	    			var modalInstance = $uibModal.open({
	    				templateUrl: 'alertContactList.html',
	    				backdrop : false,
	    				windowClass: 'modal-1',
	    				controller : 'alertContactListController',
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
     		title :"activities",
     		content : "activity",
			withFixedHeader: true

	};
	

	$scope.showGrid = false ;
	$scope.refreshGrid = function(page,itemsPerPage,displayActivitiesParam){
		$scope.loaderPage = true ;
		activityFactory.getActivitiesByPage(page,itemsPerPage,displayActivitiesParam).then(function(data){
			
			$scope.data = data.results;
				
			$scope.paginationOptions = {
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.currentPage = newPage;
						$scope.refreshGrid(newPage,$scope.paginationOptions.itemsPerPage,displayActivitiesParam); 
					},
					itemsPerPage : itemsPerPage
			};
			$scope.showGrid=true ;
			$scope.loaderPage = false;
		});
	}
	
	$scope.refreshGrid(1,$scope.itemsPerPage) ;
		
	$scope.getAllActivities=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,"all") ;
		displayActivitiesParam="all";
		$scope.allActivitiesSelected=true;
		$scope.previousActivitiesSelected=false;
		$scope.upcomingActivitiesSelected=false;
	}
	
	$scope.getPreviousActivities=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,"previous") ;
		displayActivitiesParam="previous";
		$scope.allActivitiesSelected=false;
		$scope.previousActivitiesSelected=true;
		$scope.upcomingActivitiesSelected=false;
	}
	
	$scope.getUpComingActivities=function(){
		$scope.refreshGrid(1,$scope.itemsPerPage,"upComing") ;
		displayActivitiesParam="upComing";
		$scope.allActivitiesSelected=false;
		$scope.previousActivitiesSelected=false;
		$scope.upcomingActivitiesSelected=true;
	}

	
	/** Modal Add Company **/
	$scope.addCompany = function(){
		var modalInstance = $uibModal.open({
	        templateUrl: 'addOtherCompany.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addOtherCompanyController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				NotificationMsg.successMsg('Success','The company was successfully saved');
			}
		})
    }
	
	/** Modal Add new Activity **/
	$scope.addActivity = function(activity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addActivity.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	immediatelySaveActivity: function(){
		        	return true;
		        },
		        contact: function(){
		        	return null;
		        },
		        activity : function(){
		        	var activityCone = angular.copy(activity);
		        	return activityCone ;
		        }
	        },
	        controller : 'addActivityController',
	      });
		
		modalInstance.result.then(function(result){
			activityFactory.getActivitiesByPage(currentPage).then(function(pageData){
				$scope.data = pageData.results ;
				NotificationMsg.successMsg('Success','The activity was successfully saved');
			},function(error){
				console.log(error);
			});
		})
    };
    
})
	