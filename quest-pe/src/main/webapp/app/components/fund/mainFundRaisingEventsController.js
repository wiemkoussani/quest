app.controller("mainFundRaisingEventsController",function($scope,$uibModal,$compile,$window,FundRaising,NotificationMsg){
	/** Initialization **/
	
	$scope.itemsPerPage = 20;
	var currentPage=1;
	var fundRaisingFactory = new FundRaising();
	
	$scope.HasAddFundRaisingEventPermission = false;
	$scope.HasRemoveFundRaisingEventPermission = false;
	$scope.roles=[];
	$scope.roles=JSON.parse($window.sessionStorage.getItem('roles'));
	if($scope.roles==null){
		$scope.roles=JSON.parse(localStorage.getItem('roles'));
	}
	for(var i = 0; i<$scope.roles.length;i++){
		if($scope.roles[i]=="addEvent"){
			$scope.HasAddFundRaisingEventPermission=true;
		}
		if($scope.roles[i]=="removeEvent"){
			$scope.HasRemoveFundRaisingEventPermission=true;
		}
	}
	
	$scope.fundRaisingEventscolumnDefs = [
        {
        	field: 'eventType.value',
        	displayName:'Event Type',
    	    headerCellLabel : 'Event Type',
    	    type : 'string',
    	    minWidth:'120'
        },
        {
        	field: 'eventName',
        	displayName:'Subject',
        	headerCellLabel : 'Subject',
        	type : 'string',
        	minWidth:'120'
        },
        {
        	field: 'startDate',
        	headerCellLabel : 'Start Date',
       	 	type : 'date',
       	 	cellFilter: 'date:\'dd/MM/yyyy\'',
       	 	minWidth:'140'
        },
        {
        	field: 'endDate',
        	headerCellLabel : 'End Date',
       	 	type : 'date',
       	 	cellFilter: 'date:\'dd/MM/yyyy\'',
       	 	minWidth:'140'
        },
        {
        	field: 'eventLocations',
        	headerCellLabel : 'Location',
        	isMultiple: true,
        	type: 'object',
        	cellClass:'multiple-col',
        	minWidth:'140',
        	cellTemplate : '<div class="content-participant">'+
 						   '	<span class="{{col.field}} row-col">'+
 						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
 						   '			{{grid.appScope.eventLocations(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
 						   '		</span>'+
 						   '	</span>' +
 						   '</div>'+
 						   '<div class="content-popover">'+
				   		   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
				   		   '	<script type="text/ng-template" id="fundTpl.html">'+
				   		   '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span><br>' +
				   		   '	</script>'+
				   		   '</div>',
				columnFunctions :	{
					eventLocations : function(member){
						return member.name; 
					}
				}	
        },
        {
            field: 'users',
            headerCellLabel : 'AfricInvest Participation',
            isMultiple: true,
            type: 'object',
            cellClass:'multiple-col',
            minWidth:'170',
            cellTemplate : '<div class="content-participant">'+
     						   '	<span class="{{col.field}} row-col">'+
     						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
     						   '			{{grid.appScope.users(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
     						   '		</span>'+
     						   '	</span>' +
     						   '</div>'+
     						   '<div class="content-popover">'+
   				   			   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'users.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
   				   			   '	<script type="text/ng-template" id="users.html">'+
   				   			   '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span><br>' +
   				   			   '	</script>'+
   				   			   '</div>',
   				columnFunctions :	{
   					users : function(member){
       				return member.firstName+" "+member.lastName; 
       			}
          	 }	
        },
        {
    		field: 'targetInvestors',
    		headerCellLabel: 'Target Investors',
    		isMultiple: true,
    		type: 'object',
    		cellClass:'multiple-col',
    		minWidth:'140',
    		cellTemplate : '<div class="content-participant">'+
						   '	<span class="{{col.field}} row-col">'+
						   '		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
						   '			{{grid.appScope.targetInvestors(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
						   '		</span>'+
						   '	</span>' +
						   '</div>'+
						   '<div class="content-popover">'+
			   			   '	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'investorTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			   			   '	<script type="text/ng-template" id="investorTpl.html">'+
			   			   '		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.institutionName +"."}}</span><br>' +
			   			   '	</script>'+
			   			   '</div>',
			columnFunctions :	{
				targetInvestors : function(member){
				return member.institutionName; 
			}
       	 }	
        },
        {
   	 		field: 'funds',
   	 		headerCellLabel : 'Fund Name ',
   	 		isMultiple: true,
   	 		type: 'object',
   	 		cellClass:'multiple-col',
   	 	    minWidth:'140',
   	 		cellTemplate : '<div class="content-participant">'+
							'	<span class="{{col.field}} row-col">'+
							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
							'			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
							'		</span>'+
							'	</span>' +
							'</div>'+
							'<div class="content-popover">'+
			   				'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundTpl.html\'" popover-append-to-body="true" popover-placement="bottom-left"></i>'+
			   				'	<script type="text/ng-template" id="fundTpl.html">'+
			   				'		<span class="item-popover" ng-repeat="item in row.entity[col.field]">{{item.name +"."}}</span><br>' +
			   				'	</script>'+
			   				'</div>',
			columnFunctions :	{
				funds : function(member){
				return member.name; 
			}
       	 }	
        }
       ];
	
	/** calender config object  **/
	var date = new Date();
	var d = date.getDate();
	var m = date.getMonth();
	var y = date.getFullYear();
	
	/* Render Tooltip */
    $scope.eventRender = function( event, element, view ) { 
    	element.attr({ "tooltip-placement":"top", 
	   "uib-tooltip": event.title, "tooltip-append-to-body": true });
	    $compile(element)($scope);
	    };
	$scope.uiConfig = {
      calendar:{
        height: 450,
        editable: true,
        displayEventTime: false, 
        header:{
          left: 'month agendaWeek agendaDay',
          center: 'title',
          right: 'today prev,next'
        },
        eventClick: $scope.alertEventOnClick,
        eventDrop: $scope.alertOnDrop,
        eventResize: $scope.alertOnResize,
        eventRender: $scope.eventRender
      }
    };
    
	
	/* event source that calls a function on every view switch */
    $scope.eventsF = function (start, end, timezone, callback) {
    	fundRaisingFactory.getEventsBetweenDates((start._d).getTime(),(end._d).getTime()).then(function(data){
    		for(var i=0;i<data.length;i++){
    			 data[i].className='custom-fund';
    			var startDate = new Date(data[i].start);
    			var endDate = new Date(data[i].end);
    			data[i].start = startDate.setDate(startDate.getDate() + 1);
    			data[i].end = endDate.setDate(endDate.getDate() + 1)
    		}
    		callback(data);
    	})
//    	callback($scope.datas);
    };
    
    $scope.events = [];
   
    
    $scope.eventSources = [$scope.events,$scope.eventsF];
	
    var popupTypesEnum = {
			WARNING : 0,
			CONFIRMATION : 1
		};
    
	$scope.options = { 
     		edit : function(entity){
     			if($scope.HasAddFundRaisingEventPermission){
     				$scope.addFundRaisingEvent(entity);
     			}else{
     				var message="Sorry you do not have permission to edit fund raising events";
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
     		add: function () {
     			$scope.addFundRaisingEvent();
     		},
     		remove : function(row){
     			if($scope.HasRemoveFundRaisingEventPermission){
     				var message="Do you really want to delete this Event ?";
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
    					fundRaisingFactory.removeEvent(row.id).then(function(){
    						$scope.refreshGrid(currentPage, $scope.itemsPerPage);
    					});

    				});
     			}else{
     				var message="Sorry you do not have permission to delete fund raising events";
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
     		title : "event",
     		content: "event",
     		withFixedHeader: true
     };
	
	$scope.addFundRaisingEvent = function (entity) {
		var modalInstance = $uibModal.open({
	        templateUrl: 'addFundRaisingEvent.html',
	        backdrop : false,
	        windowClass: 'modal-1',
	        controller : 'addFundRaisingEventController',
	        resolve : {
		        entity : function(){
		        	return entity ;
		        }
	        },
	      });
		modalInstance.result.then(function(result){
//			fundRaisingFactory.getEvents(1,$scope.itemPerPage).then(function(data){
//				$scope.data = data.results;
				$scope.refreshGrid(1, $scope.itemsPerPage);
				NotificationMsg.successMsg('Success','Your changes are saved with success');
//			},function(error){
//				console.log(error);
//			});
		})
    };
	
    $scope.showFndRsngEventsGrid = false ;
	$scope.refreshGrid = function (page,itemsPerPage) {
		$scope.showFndRsngEventsGrid=false;
		$scope.loaderPage = true ;
		fundRaisingFactory.getEvents(page,itemsPerPage).then(function(data){
			currentPage=page;
			$scope.data = data.results;
			$scope.paginationOptions = {
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						currentPage=newPage;
						$scope.refreshGrid(newPage, $scope.paginationOptions.itemsPerPage)
					},
					itemsPerPage : itemsPerPage
			}
			
			$scope.showFndRsngEventsGrid = true ;
			$scope.loaderPage = false ;
		},function(error){
			console.log(error);
		});
	} 
	$scope.refreshGrid(1, $scope.itemsPerPage);
	
	$scope.showGridOrCalender = function (uiType) {
		if (uiType === 'calender') {
			$scope.uiTypeShown = true;
		}else {
			$scope.uiTypeShown = false;
		}
	}
});