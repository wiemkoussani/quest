app.directive("checkListItem", function(){
	return {
		templateUrl: '/africinvest-erp/v1/app/shared/checkListItem/checkListItem.html',
		restrict: 'E',
		scope : {
			ngModel:'=',
			name:'@',
			isDisabled : '=?'
	    },
	    controller : function($scope){
	    		    	
	    	
	    }
	}
})