app.controller('fundRaisingActivitiesController',function($scope,$uibModal,Fund,FundRaising,Activity,$timeout,NotificationMsg,AfricinvestEntity){
	/***	initialization	***/
	$scope.fundRaisingActivityToSave = {};
	var activityFactory = new Activity();
	var africinvestFactory= new AfricinvestEntity();
	var fundFactory = new Fund();
	var fundRaisingFactory = new FundRaising();
	$scope.showGrid=false ;
	$scope.itemsPerPage = 20;
	$scope.isDataFiltered = false;
	$scope.filter = {"funds" : [],"investors" : []};
	$scope.refreshGrid=function(page){
		$scope.loaderPage = true ;
		activityFactory.getFundRaisingActivityByFund(page,$scope.itemsPerPage,$scope.id).then(function(data){
			$scope.data = data.results ;
			for(var i=0;i<$scope.data.length;i++){
				for(var j=0;j<$scope.data[i].relatedTo.length;j++){
					if($scope.data[i].relatedTo[j].id==$scope.id)
						$scope.data[i].relatedTo[j].status='inactive';
				}
			}
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage){
						$scope.refreshGrid(newPage) 
					},
					itemsPerPage : 20
			}
			
			$scope.showGrid=true ;
			$scope.loaderPage = false ;
			
		},function(error){
			console.log(error);
		});
	}
	$scope.refreshGrid(1);

	$scope.columnDefs = [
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
	$scope.options = { 
     		edit : function(entity){
     			$scope.addActivity(entity);
     		},
     		add: function () {
     			$scope.addActivity();
     		},
     		remove : function(row){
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
					$scope.refreshGrid(1);
				});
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
	        		return $scope.id;
	        	},
	        },
	        controller : 'addFundRaisingActivityController',
	      });
		
		modalInstance.result.then(function(result){
			
			if($scope.isDataFiltered){
				$scope.filterResult();
			}else{
				$scope.refreshGrid(1);
			}
			NotificationMsg.successMsg('Success','The activity was successfully saved');
		})
    };
    
    $scope.getParameters = function(){
		$scope.filterElement = !$scope.filterElement;
		fundFactory.getFund($scope.id).then(function(data){
			data.name = data.shortName;
			$scope.filter.funds.push(data);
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
		$scope.filter.investors=[];
		//$scope.pageFilter = 1;
		$scope.filterDto.investors=[];
	}
	
	$scope.showGrid=false ;
	$scope.filterResult = function(){
		$scope.isDataFiltered = true;
		$scope.loaderPage = true ;
		console.log("filter==>",$scope.filter);
		$scope.filterDto = {investors : [], funds : [], date:undefined};
		for(var i = 0;i < $scope.filter.investors.length; i ++){
			$scope.filterDto.investors.push($scope.filter.investors[i].id);
		}
		for(var i = 0;i < $scope.filter.funds.length; i ++){
			$scope.filterDto.funds.push($scope.filter.funds[i].id);
		}
		console.log("filterDto==>",$scope.filterDto);
		activityFactory.getFilteredFundRaisingActivities($scope.filterDto,1,$scope.itemsPerPage).then(function(data){
			
			$scope.data = data.results ;
				
			/***	contacts grid initialization	***/
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						$scope.loaderPage = true ;
						console.log("$scope.filterDto===>(pagination) ",$scope.filterDto);
						activityFactory.getFilteredFundRaisingActivities($scope.filterDto,newPage,$scope.itemsPerPage).then(function(pageData){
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
})