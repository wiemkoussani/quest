app.controller("profileFundRaisingActivitiesController",function($scope,$uibModal,FundRaising,Investor,NotificationMsg,$timeout,AfricinvestEntity){
	
	var investorFactory = new Investor();
	var africinvestFactory= new AfricinvestEntity();
	var fundRaisingFactory = new FundRaising();
	$scope.itemsPerPage = 20;
	$scope.filter = {"fund" : [],"investor" : []};
	/******************************		Activity 	************************************/
	$scope.activitiesColumnDefs=[
        {
       	 field: 'funds',
       	 headerCellLabel : 'Fund Name ',
       	 isMultiple: true,
       	 type: 'object',
       	 cellClass:'multiple-col',
       	 cellTemplate : '<div class="content-participant">'+
  							'	<span class="{{col.field}} row-col">'+
  							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
  							'			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
  							'		</span>'+
  							'	</span>' +
  							'</div>'+
  							'<div class="content-popover">'+
			   				'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundTpl.html\'" popover-append-to-body="true"  popover-placement="bottom-left"></i>'+
			   				'	<script type="text/ng-template" id="fundTpl.html">'+
			   				'		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span><br>' +
			   				'	</script>'+
			   				'</div>',
				columnFunctions :	{
					funds : function(member){
    				return member.name; 
    			}
       	 },
          minWidth:'120'
        },
        {
       	 field: 'investors',
       	 headerCellLabel : 'Investor',
       	 isMultiple: true,
       	 type: 'object',
       	 cellClass:'multiple-col',
       	 minWidth:'110',
       	 cellTemplate : '<div class="content-participant">'+
			   				'	<span class="{{col.field}} row-col">'+
			   				'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+ 			                    		 
			   				'			{{grid.appScope.investors(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
			   				'		</span>' + 
			   				'	</span>' +
			   				'</div>' + 
			   				'<div class="content-popover">'+
			   				'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'investorsTpl.html\'" popover-append-to-body="true"  popover-placement="bottom-left"></i>'+
			   				'	<script type="text/ng-template" id="investorsTpl.html">'+
			   				'		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.institutionName +"."}}</span>' +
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
       	 minWidth:'120',
       	 cellFilter: 'date:\'dd/MM/yyyy\'',
        },
        {
       	 field: 'type.value',
       	 displayName: 'Type',
       	 headerCellLabel : 'Type',
       	 type: 'string',
       	 minWidth:'110'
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
    	    minWidth:'170',
    	    cellClass:'multiple-col',
    	    headerCellLabel : 'External participants',
    	    cellTemplate : '<div class="content-participant">'+
    	    			   '<span class="{{col.field}} row-col">'+
    	                   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
    	                   '{{grid.appScope.externalParticipants(item)}} {{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
    	                   '</span>'+
    	                   '</span></div>'+
    	                   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col"  aria-hidden="true" uib-popover-template="\'externalTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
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
       	 field: 'notes',
       	 headerCellLabel : 'Event',
       	 minWidth:'120',
       	 type : 'string',
       	 cellFilter: 'htmlToPlaintext',
        },
        {
       	 field: 'subject',
       	 headerCellLabel : 'Subject',
       	 minWidth:'120',
       	 type : 'string',
        },
        {
       	 field: 'introducer.name',
       	 displayName:'Created By',
       	 headerCellLabel : 'Created By',
       	 minWidth:'130',
       	 type : 'string',
        }
        ];
	

	$scope.showGrid=false ;
	$scope.refreshGrid = function(page,itemsPerPage){
			$scope.loaderPage = true;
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
	
	$scope.refreshGrid(1,$scope.itemsPerPage);
	

	$scope.activitiesOptions= {
			
			add : function () {
				$scope.addActivity();
			},
			edit : function(entity){
				$scope.addActivity(entity);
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
						$scope.showGrid=false ;
						$scope.refreshGrid($scope.currentPage,$scope.itemsPerPage);
					});
				});
    		},
			scrollable:true,
			title : "activities",
			content: "activity"
	}
	
	/** Modal Add new Activity **/
	$scope.addActivity = function(activity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addActivity.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        resolve : {
	        	activityToEdit : function(){
		        	return angular.copy(activity);
		        },
		        investorId : function(){
		        	return $scope.investorId;
		        }
	        },
	        controller : 'addActivityController',
	      });
		
		modalInstance.result.then(function(result){
			if(result){
				$scope.refreshGrid(1,$scope.itemsPerPage);
				NotificationMsg.successMsg('Success','The activity was successfully saved');
				
			}
		})
    };
    
   $scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement;
		investorFactory.getInvestor($scope.investorId).then(function(data){
			data.name = data.shortName;
			$scope.filter.investor.push(data);
		})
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
	
	//***	refresh investors 	****
	$scope.refreshInvestorParameters = function(word){
			$scope.investors =[];
			if(word){
				$scope.showInvestorLoader = true;
				africinvestFactory.getFoundInvestors(word).then(function(data){
					$scope.investors = data;
					$scope.showInvestorLoader = false;
				})
			}
		}
	
	$scope.resetFilter = function(){
		$scope.filter = {"fund" : [],"investor" : [],"fundRaisingStatus" : []};
		$scope.pageFilter = 1;
	}
	
	$scope.showGrid=false ;
	$scope.filterResult = function(){
		$scope.loaderPage = true ;
		fundRaisingFactory.getFilteredFundRaisingActivity($scope.filter,1,$scope.itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						fundRaisingFactory.getFilteredFundRaising($scope.filter,newPage,$scope.paginationOptions.itemsPerPage).then(function(pageData){
								
							$scope.data = pageData.results ;
							
							$scope.loaderPage = false ;
						},function(error){
							console.log(error);
						});
					},
					itemsPerPage : $scope.itemsPerPage
			};
				
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
				
		});
	}
	
});