app.directive('africinvestGrid',function(){
	return {
		templateUrl :  '/africinvest-erp/v1/app/shared/africinvestGrid/africinvestGrid.html',
		restrict: 'E',
		scope : {
			columnDefs : '=',
			data : '=',
			id : '@',
			options : '=?',
			paginationOptions :'=?',
	    },
	    controller : function($scope){
	    	
	    }
	}
})