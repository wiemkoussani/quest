app.controller('fundRaisingEventController',function($scope,$uibModal,$timeout,FundRaising,NotificationMsg){
	/** Initialization **/
	$scope.showFndRsngEventsGrid = false ;
	var fundRaisingFactory = new FundRaising();
	$scope.fundRaisingEventscolumnDefs = [
        {
        	field: 'eventType.value',
    	    headerCellLabel : 'Event Type',
    	    type : 'string',
    	    minWidth:'120'
        },
        {
        	field: 'eventName',
        	headerCellLabel : 'Event',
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
        	minWidth:'140',
        	cellClass:'multiple-col',
	      	cellTemplate : '<div class="content-participant">'+
	 							'	<span class="{{col.field}} row-col">'+
	 							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
	 							'			{{grid.appScope.eventLocations(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
	 							'		</span>'+
	 							'	</span>' +
	 							'</div>'+
	 							'<div class="content-popover">'+
					   			'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundTpl.html\'" popover-placement="bottom-left"></i>'+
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
            headerCellLabel : 'AfricInvest Participatio',
            isMultiple: true,
          	type: 'object',
          	minWidth:'140',
          	cellClass:'multiple-col',
          	cellTemplate : '<div class="content-participant">'+
     							'	<span class="{{col.field}} row-col">'+
     							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
     							'			{{grid.appScope.users(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
     							'		</span>'+
     							'	</span>' +
     							'</div>'+
     							'<div class="content-popover">'+
   				   				'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'users.html\'" popover-placement="bottom-left"></i>'+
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
        {	field: 'targetInvestors',
       	 	headerCellLabel: 'Target Investors',
       	 	isMultiple: true,
       	 	type: 'object',
       	 	minWidth:'140',
       	 	cellClass:'multiple-col',
       	 	cellTemplate : '<div class="content-participant">'+
  							'	<span class="{{col.field}} row-col">'+
  							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
  							'			{{grid.appScope.targetInvestors(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
  							'		</span>'+
  							'	</span>' +
  							'</div>'+
  							'<div class="content-popover">'+
				   			'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'investorTpl.html\'" popover-placement="bottom-left"></i>'+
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
       	 	minWidth:'120',
       	 	cellClass:'multiple-col',
       	 	cellTemplate : '<div class="content-participant">'+
  							'	<span class="{{col.field}} row-col">'+
  							'		<span class="cell-height" ng-repeat="item in row.entity[col.field]">'+
  							'			{{grid.appScope.funds(item)}}{{$index !== (row.entity[col.field].length -1)?", ":""}}'+
  							'		</span>'+
  							'	</span>' +
  							'</div>'+
  							'<div class="content-popover">'+
				   			'	<i ng-show="row.entity[col.field].length > 0 && grid.appScope.getNmbrRow(col.field)" ng-click="grid.appScope.getNmbrRow(col.field)"  class="fa fa-ellipsis-h ellipsis-col" aria-hidden="true" uib-popover-template="\'fundTpl.html\'" popover-placement="bottom-left"></i>'+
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
	$scope.showFndRsngEventsGrid = true ;
	$scope.data = [];
	$scope.options = { 
     		edit : function(entity){
     			$scope.addFundRaisingEvent(entity);
     		},
     		add: function () {
     			$scope.addFundRaisingEvent();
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
			fundRaisingFactory.getEventsByFundId($scope.id,1).then(function(data){
				$scope.data = data.results;
				NotificationMsg.successMsg('Success','Your changes are saved with success');
			},function(error){
				console.log(error);
			});
		})
    };
	
	$scope.refreshGrid = function (page) {		
		fundRaisingFactory.getEventsByFundId($scope.id,page).then(function(data){
			$scope.data = data.results;
			$scope.paginationOptions={
					totalItems: data.count,
					getPage:function(newPage,pageSize){
						currentPage = newPage;
						$scope.refreshGrid(newPage)
					},
					itemsPerPage : 5
			}
			
			$scope.showFndRsngEventsGrid = true ;
			$scope.loaderPage = false ;
		},function(error){
			console.log(error);
		});
	} 
	$scope.refreshGrid(1);
	
	/** calender config object  **/
	var date = new Date();
	var d = date.getDate();
	var m = date.getMonth();
	var y = date.getFullYear();
	
	$scope.uiConfig = {
      calendar:{
        height: 450,
        editable: true,
        header:{
          left: 'month basicWeek basicDay agendaWeek agendaDay',
          center: 'title',
          right: 'today prev,next'
        },
        eventClick: $scope.alertEventOnClick,
        eventDrop: $scope.alertOnDrop,
        eventResize: $scope.alertOnResize
      }
    };
    
    $scope.events = [
                     {title: 'All Day Event',start: new Date(y, m, 1)},
                     {title: 'Long Event',start: new Date(y, m, d - 5),end: new Date(y, m, d - 2)},
                     {title: 'Repeating Event',start: new Date(y, m, d - 3, 16, 0),allDay: false},
                     {title: 'Repeating Event',start: new Date(y, m, d + 4, 16, 0),allDay: false},
                     {title: 'Birthday Party',start: new Date(y, m, d + 1, 19, 0),end: new Date(y, m, d + 1, 22, 30),allDay: false},
                     {title: 'Click for Google',start: new Date(y, m, 28),end: new Date(y, m, 29),url: 'http://google.com/'}
                   ];
    
    $scope.eventSources = [$scope.events];
    
    $scope.showGridOrCalender = function (uiType) {
		if (uiType === 'calender') {
			$scope.uiTypeShown = true;
		}else {
			$scope.uiTypeShown = false;
		}
	}
});