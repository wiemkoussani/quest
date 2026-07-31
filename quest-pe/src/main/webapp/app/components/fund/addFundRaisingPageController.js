app.controller("addFundRaisingPageController",function($scope,$timeout,FundRaising,Fund,$location,$uibModal,NotificationMsg,$state,AfricinvestEntity,RedirectionFactory){
	
	$scope.showGridNextActionsGrid = false ;
	$scope.showContactGrid = false ;
	$scope.showFndRsngActivitiesGrid = false ;
	$scope.fund = false;
	var fundRaisingFactory = new FundRaising();
	var fundFactory = new Fund();
	var africinvestFactory = new AfricinvestEntity();
	$scope.fundRaisingParameters = {} ;
	$scope.fundRaisingToSave = {};
	fundRaisingFactory.getFundRaisingParameters().then(function(data){
		$scope.fundRaisingParameters = data;
	});
		
	/** Active class **/
	$scope.currentView = $state.current.params['name'];
	$scope.openView = function (item) {
		$scope.currentView = item ; 
	}
	$scope.isActive = function(item) {
		return $scope.currentView === item;
	}
	
	/** Get Fund Url Params**/
	$scope.fundId = function(){
		var params = $location.search();
		if(params && params.id){
			return params.id;
		}
		return null;
	};
	
	$scope.id = $scope.fundId();
	
	if($scope.id){
		$scope.fundRaisingToSave = {actions : [],source : [], investors : undefined,temperature :undefined,fundRaisingStatus :undefined,fundName :undefined};
		fundFactory.getFund($scope.id).then(function(data){
			$scope.fund = true;
			$scope.fundRaisingToSave.fundName = data;
		})
	}
	
	$scope.fundRaisingId = function(){
		var params = $location.search();
		if(params && params.fundRaisingId){
			return params.fundRaisingId;
		}
		return null;
	};
	
	$scope.fundRaisingId = $scope.fundRaisingId();
	
	if($scope.fundRaisingId) {		
		fundRaisingFactory.getFundRaising($scope.fundRaisingId).then(function(data){
			$scope.fundRaisingToSave = data;
			$scope.nextActionsData = data.actions;
		})
	}
	
	$scope.fundRaisingToSave.nextActionDate = (new Date()).setHours(0,0,0,0);
	
	/** save **/
	$scope.ok = function () {
		fundRaisingFactory.saveFundRaising($scope.fundRaisingToSave).then(function(data){
			NotificationMsg.successMsg('Success','Your changes are saved with success');
			RedirectionFactory.redirectToFundRaisingDetails($scope.id,data.id) ;
		})
    };
    $scope.doesExist = false;
    $scope.checkFundRaisingExistance = function(){
    	fundRaisingFactory.getFundRaisingExistance($scope.fundRaisingToSave.fundName.id,$scope.fundRaisingToSave.investor.id).then(function(data){
    		if(data.exist>0){
    			$scope.doesExist = true;
    		}else{
    			$scope.doesExist = false;
    		}
    	})
    }
    
    /*************************************************************	initialize grid	Actions & Next Steps	************************************************************/
    
	/** Columns of next actions/steps **/
	$scope.nextActionStepsColumnDefs = [
		{
			field: 'actionDate',
			headerCellLabel : 'Date',
			type: 'date',
			cellFilter: 'date:\'dd/MM/yyyy\'',
			minWidth:'140'
		},
		{
			field: 'note',
			headerCellLabel : 'Note',
			type : 'string',
			minWidth:'110',
		    cellFilter: 'htmlToPlaintext',
		},
		{
			field: 'owners',
			headerCellLabel : 'Owner(s)',
			isMultiple: true,
			type: 'object',
			cellClass:'multiple-col',
			cellTemplate : '<div class="content-participant">'+
			   			   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.owners(item)+", "}}'+
			               '		</span>' + 
			               '	</span>' +
			               '</div>' +
			               '<div class="content-popover">'+
				           '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" popover-append-to-body="true"  uib-popover-template="\'ownersTpl.html\'" popover-placement="bottom-left"></i>'+
				           '	<script type="text/ng-template" id="ownersTpl.html">'+
				           '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.firstName +" "+item.lastName}}</span>' +
				           '	</script>'+
				           '</div>',
			columnFunctions :	{
				owners : function(aiUser){
					return aiUser.firstName+" "+aiUser.lastName; 
				}
			},
			minWidth:'120'
		},
		{
			field: 'comment',
			headerCellLabel : 'Comment',
			type : 'string',
			minWidth:'130',
		    cellFilter: 'htmlToPlaintext',
		},
		{
			field: 'progress',
			headerCellLabel : 'Progress',
			type : 'number',
			minWidth:'120',
			cellTemplate : '<span class="cell-height center-item">'+
			   '{{grid.getCellValue(row, col)+"%"}}'+
			   '</span>',
		}
		];
	
	$scope.nextActionsStepsOptions = {
			edit : function(entity){
    			$scope.addAction(entity,true);
    		},
    		add : function(){
    			$scope.addAction();
    		},
    		scrollable:true,
			title:'actions/steps',
			content:'action/step',
			withFixedHeaderSmall: true			

	}
	$scope.showGridNextActionsGrid = true ;
	$scope.nextActionsData = [];
	
	$scope.addAction = function(action,toEdit){
		 var modalInstance = $uibModal.open({
				templateUrl: 'addAction.html',
				backdrop : false,
				windowClass: 'modal-1',
				resolve : {
					actionToEdit : function(){
				        	var actionCone = angular.copy(action);
				        	return actionCone ;
				        }
				},
				controller : 'addActionController',
			})
			modalInstance.result.then(function(result){
				if(result){
					if(toEdit != undefined){
						for(var i=0;i<$scope.fundRaisingToSave.actions.length;i++){
							if($scope.fundRaisingToSave.actions[i] == action)
								$scope.fundRaisingToSave.actions[i] = result;
						}
					}else{
						result.actionDate = result.actionDate;
						$scope.fundRaisingToSave.actions.push(result);
						$scope.nextActionsData = $scope.fundRaisingToSave.actions;
					}
				}
			})
	 }
	 $scope.actionControl = {addFunction: $scope.addAction};
	
	/** Columns of activities **/
	$scope.fndRsngactivitiesColumnDefs = [
	                 	{
	                 		field: 'introducedDate',
	                 	    type: 'date',
	                 	    cellFilter: 'date:\'dd/MM/yyyy\'',
	                 	    headerCellLabel : 'Creation date',
	                 	},    
	                 	{
	                 		field: 'internalParticipants',
	                 	    isMultiple: true,
	                 	    type: 'object',
	                 	    width:'18%',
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
	                 	    width:'18%',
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
	                 	    cellClass:'multiple-col',
	                 	    cellTemplate : '<div class="content-participant">'+
	                       				   '<span class="{{col.field}} row-col">'+
	                       				   '<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	                       				   '{{grid.appScope.relatedTo(item)}}{{$index !== (row.entity[col.field].length -1)?", ":"" }}'+
	                       				   '</span>' +
	                       				   '</span>'+
	                       				   '</div>' + 
	                       				   '<div class="content-popover"><i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'relatedToTpl.html\'" popover-placement="bottom-left"></i>'+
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
	                 	    headerCellLabel : 'Type',
	                 	    type : 'string'
	                 	},
	                 	{
	                 		field: 'subject',
	                 	    headerCellLabel : 'Subject',
	                 	    type : 'string'
	                 	},
	                 	{
	                 		field: 'notes',
	                 	    headerCellLabel : 'Notes',
	                 	    type : 'string'
	                 	},                   
	                 	];
	
	$scope.showFndRsngActivitiesGrid = true ;
	$scope.fndRsngActivities = [] ;
	
	$scope.fndRsngActivitiesOptions = {
			add : function (entity){
				$scope.addActivity(entity);
			},
			title:'activities',
			content:'activity',
	}
	
	/** Modal Add new Activity **/
	$scope.addActivity = function(activity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundRaisingActivity.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addFundRaisingActivityController',
	      });
    };
    
  //***	refresh investor ****
	$scope.refreshInvestorParameters = function(word){
		$scope.investors =[];
		if(word){
			$scope.showInvestorSpinner = true ;
			africinvestFactory.getInvestors(word).then(function(data){
				$scope.investors = data;
				$timeout(function(){
					$scope.showInvestorSpinner = false ;
				},1500);
			})
		}
	} 
	
	 //***	refresh source ****
	$scope.refreshSourceParameters = function(word){
		$scope.sources =[];
		if(word){
			$scope.showSourceSpinner = true ;
			africinvestFactory.getUsers(word).then(function(data){
				$scope.sources = data;
				$timeout(function(){
					$scope.showSourceSpinner = false ;
				},1500);
			})
		}
	}
	
	 //***	refresh Lead Contact ****
	$scope.refreshContactLeadParameters = function(word){
		$scope.contacts =[];
		if(word){
			$scope.showContactSpinner = true ;
			africinvestFactory.getContacts(word).then(function(data){
				$scope.contacts = data;
				$timeout(function(){
					$scope.showContactSpinner = false ;
				},1500);
			})
		}
	} 
});