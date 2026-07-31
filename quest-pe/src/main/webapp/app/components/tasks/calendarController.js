app.controller("calendarController",function($timeout,$scope,$filter,$uibModal,$compile,NotificationMsg,DealProcess,RedirectionFactory){
	var dealProcessFactory = new DealProcess();
	/** calender config object  **/
	var date = new Date();
	var d = date.getDate();
	var m = date.getMonth();
	var y = date.getFullYear();
	  /* Render Tooltip */
    $scope.eventRender = function( event, element, view ) { 
	    element.attr({ "tooltip-placement":"top", 
	            "uib-tooltip": event.title, 
	            "tooltip-append-to-body": true });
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
    	dealProcessFactory.getEventsBetweenDates((start._d).getTime(),(end._d).getTime()).then(function(data){
    		
    		for(var i=0;i<data.length;i++){
    			if( data[i].type=='FUND_DATE'||data[i].type=='EVENT'){
    				 data[i].className='custom-fund';
    			}
    			if(data[i].type=='ALERT'||data[i].type=='RECEIVABLE'||data[i].type=='AGM'){
    				 data[i].className='custom-company';
    			}
    			
    			var startDate = new Date(data[i].start);
    			var endDate = new Date(data[i].end);
    			
    			data[i].start = startDate.setDate(startDate.getDate()+1);
    			data[i].end = endDate.setDate(endDate.getDate()+1);
    			
    		}
    		callback(data);
    		console.log("data",data);
    	})
    };

    $scope.eventSources = [$scope.eventsF];
});