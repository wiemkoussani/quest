app.directive('commentItem',function(){
	return {
		templateUrl: '/africinvest-erp/v1/app/shared/commentItem/commentItem.html',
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
