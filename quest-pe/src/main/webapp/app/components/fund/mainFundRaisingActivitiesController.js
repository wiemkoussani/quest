app.controller('mainFundRaisingActivitiesController',function($scope,$uibModal,$window,Activity,$timeout,NotificationMsg,AfricinvestEntity){
	/***	initialization	***/
	$scope.isDataFiltered = false;
	/*** Sort ***/
	var sortCategoriesMap = {
			fund: "Default sort",
			status: "Investor Status",
	};
	$scope.sortCategories = ["creationDate","status"];
	$scope.displayParam = function(param){
		return sortCategoriesMap[param];
	}
	
	/***/
	
	$scope.HasAddActivityPermission = false;
	$scope.HasRemoveActivityPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addActivity"){
			$scope.HasAddActivityPermission=true;
		}
		if($scope.roles[i]=="removeActivity"){
			$scope.HasRemoveActivityPermission=true;
		}
	}
	 
	$scope.fundRaisingActivityToSave = {};
	$scope.loaderPage = true ;
	var activityFactory = new Activity();
	var africinvestFactory= new AfricinvestEntity();
	$scope.itemsPerPage = 20;
	$scope.filter = {investors : [], funds : [], date:undefined};
	$scope.columnDefs = [
        {
       	 field: 'funds',
       	 headerCellLabel : 'Fund Name ',
       	 isMultiple: true,
       	 type: 'object',
       	 cellClass:'multiple-col',
       	 minWidth:'120',
       	 cellTemplate : '<div class="content-participant">'+
			   				'	<span class="{{col.field}} row-col">'+
			   				'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
			   				'			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
			   				'		</span>'+
			   				'	</span>'+
			   				'</div>' +
			   				'<div class="content-popover">'+
				   			   	'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundsTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
				   			   	'	<script type="text/ng-template" id="fundsTpl.html">'+
				   			   	'		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span><br/>' +
				   			   	'	</script>'+
				   			   	'</div>',
				columnFunctions :	{
					funds : function(member){
    				return member.name; 
    			}
       	 }	
        },
        {
       	 field: 'investors',
       	 headerCellLabel : 'Investor',
       	 isMultiple: true,
       	 type: 'object',
       	 cellClass:'multiple-col',
       	 minWidth:'120',
       	 cellTemplate : '<div class="content-participant">'+
  							'	<span class="{{col.field}} row-col">'+
  							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
  							'			{{grid.appScope.investors(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
  							'		</span>'+
  							'	</span>'+
  							'</div>'+
  							'<div class="content-popover">'+
				   			   	'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'investorsTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
				   			   	'	<script type="text/ng-template" id="investorsTpl.html">'+
				   			   	'		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.institutionName +"."}}<br/>' +
				   			   	'	</script>'+
				   			   	'</div>',
				columnFunctions :	{
					investors : function(member){
    				return member.institutionName; 
    			}
       	 }	
        },
        {
       	 field: 'introducedDate',
       	 headerCellLabel : 'Date ',
       	 type : 'date',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
       	 minWidth:'130'
        },
        {
       	 field: 'type.value',
       	 displayName: 'Type',
       	 headerCellLabel : 'Type',
       	 type: 'string',
       	 minWidth:'100'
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
    	                   '<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'internalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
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
    	    minWidth:'180',
    	    headerCellLabel : 'External participants',
    	    cellTemplate : '<div class="content-participant">'+
    	    			   '<span class="{{col.field}} row-col">'+
    	                   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
    	                   '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
    	                   '</span>'+
    	                   '</span></div>'+
    	                   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'externalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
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
       	field: 'subject',
       	headerCellLabel : 'Subject',
       	type : 'string',
       	minWidth:'120'
        },
        {
       	field: 'introducer.name',
       	displayName:'Created By',
       	headerCellLabel : 'Created By',
       	type : 'string',
       	minWidth:'120'
        }
        ];
	$scope.showGrid=false ;
	var refresh=function(page){
		$scope.loaderPage = true ;
			activityFactory.getFundRaisingActivities(page,$scope.itemsPerPage).then(function(data){
				$scope.data = data.results ;
				
				/***	contacts grid initialization	***/
				$scope.paginationOptions = {
						totalItems: data.count,
						getPage:function(newPage,pageSize){
							refresh(newPage);
						},
						itemsPerPage : $scope.itemsPerPage 
				}
				
				$scope.showGrid=true ;
				$scope.loaderPage = false ;
				
			},function(error){
				console.log(error);
			});
	}
	refresh(1);
	
	var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
	
	$scope.options = { 
             		edit : function(entity){
             			if($scope.HasAddActivityPermission){
             				$scope.addActivity(entity);
             			}else{
             				var message="Sorry you do not have permission to edit activities";
        					var popupType = popupTypesEnum.WARNING;
        	    			var modalInstance = $uibModal.open({
        	    				templateUrl: 'alertFundList.html',
        	    				backdrop : false,
        	    				windowClass: 'modal-1',
        	    				controller : 'alertFundListController',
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
             		add : function () {
             			$scope.addActivity();
             		},
             		remove : function(row){
             			if($scope.HasRemoveActivityPermission){
             				var message="Do you really want to delete this Fund Raising Activity ?";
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
            					activityFactory.removeFundRaisingActivity(row.id).then(function(){
            						refresh(1);
            					});
            				});
             			}else{
             				var message="Sorry you do not have permission to delete activities";
        					var popupType = popupTypesEnum.WARNING;
        	    			var modalInstance = $uibModal.open({
        	    				templateUrl: 'alertFundList.html',
        	    				backdrop : false,
        	    				windowClass: 'modal-1',
        	    				controller : 'alertFundListController',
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
             		title: "funds raising activities",
             		content: "fund raising activity",
             		withFixedHeader: true
             };
	
	/** Modal Add new Activity **/
	$scope.addActivity = function(activity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundRaisingActivity.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	immediatelySaveActivity: function(){
		        	return true;
		        },
		        activity : function(){
		        	var activityCone = angular.copy(activity);
		        	return activityCone ;
		        },
		        id : function(){
	        		return -1;
	        	},
	        },
	        controller : 'addFundRaisingActivityController',
	      });
		
		modalInstance.result.then(function(result){
			if($scope.isDataFiltered){
				$scope.filterResult($scope.itemPerPage);
			}else{
			if(result){
				refresh(1);
			}
			}
			NotificationMsg.successMsg('Success','The activity was successfully saved');
		})
    };
    
    $scope.getActivityParameters = function(){
		$scope.filterElement = !$scope.filterElement;
	}
	
	//***	refresh funds 	****
	$scope.refreshFundParameters = function(word){
		$scope.funds =[];
		if(word){
			$scope.showSpinner = true ;
			africinvestFactory.getFoundFunds(word).then(function(data){
				$scope.funds = data;
				$timeout(function(){
					$scope.showSpinner = false ;/*** Sort ***/
					var sortCategoriesMap = {
							creationDate: "Default sort",
							status: "Investor Status",
					};
					$scope.sortCategories = ["creationDate","status"];
					$scope.displayParam = function(param){
						return sortCategoriesMap[param];
					}
					
					/***/
				},1500);
			})
		}
	} 
	
	//***	refresh company 	****
	$scope.refreshInvestorParameters = function(word){
		$scope.investors =[];
		if(word){
			$scope.showInvestorsSpinner = true ;
			africinvestFactory.getFoundInvestors(word).then(function(data){
				$scope.investors = data;
				$timeout(function(){
					$scope.showInvestorsSpinner = false ;
				},1500);
			})
		}
	} 
	
	$scope.showGrid=false ;
	$scope.filterResult = function(page,itemsPerPage){
		$scope.isDataFiltered = true;
		$scope.filterDto = {investors : [], funds : [], date:undefined};
		for(var i = 0;i < $scope.filter.investors.length; i ++){
			$scope.filterDto.investors.push($scope.filter.investors[i].id);
		}
		for(var i = 0;i < $scope.filter.funds.length; i ++){
			$scope.filterDto.funds.push($scope.filter.funds[i].id);
		}
		$scope.filterDto.date = $scope.filter.date;
		$scope.loaderPage = true ;
		activityFactory.getFilteredFundRaisingActivities($scope.filterDto,page,itemsPerPage).then(function(data){
			$scope.data = data.results ;
			
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						activityFactory.getFilteredFundRaisingActivities($scope.filterDto,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
							$scope.data = pageData.results ;
							
							$scope.loaderPage = false ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : itemsPerPage
			};
				
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
		})
		
	}
	
	$scope.resetFilter = function(){
		$scope.filter = {investors : [], funds : [], date: undefined};
		$scope.filterDto = {investors : [], funds : [], date:undefined};
	}
	
	/**************/
	$scope.sort = function(){
		$scope.showGrid=false ;
		refresh(1,$scope.itemsPerPage,$scope.filter.sortParam);
	}
})