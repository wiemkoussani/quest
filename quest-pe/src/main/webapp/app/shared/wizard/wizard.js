app.directive("wizard",function(){
    return {
        restrict: 'E',
        transclude: true,
        scope: {
          activeInputWizard :'=',
          changeDealStatusFunction : "&",
          currentStatus:'=',
          requestedStatus : '=',
          currentStatusOnHold :"=",
          followOnDeal:"=",
          onHoldDeal:"=",
          deadDeal:"=",
          validateDates : "="
        },
        templateUrl:"/africinvest-erp/v1/app/shared/wizard/wizard.html",
        controller: function($scope){
        	
        	$scope.checkSkipped = function (toSkip) {
        		$scope.skippedStatus = ['IDENTIFIED','SCREENING_COMMITTEE','TERM_SHEET','DUE_DILIGENCE','SIGNING','IN_PORTFOLIO'];
        		var indx =  $scope.skippedStatus.indexOf(toSkip);
    			$scope.indxSkippedStatus =  $scope.skippedStatus.indexOf($scope.currentStatus);
    			
        		if($scope.followOnDeal === undefined) {        			
	    			if(indx !== undefined && (indx < $scope.indxSkippedStatus || (indx == $scope.indxSkippedStatus && $scope.deadDeal)) ) {
	    				return true;
	    			}
        		}else if ($scope.followOnDeal == "IN_PORTFOLIO") {
        			if(indx !== undefined && indx <= $scope.indxSkippedStatus && toSkip == "IN_PORTFOLIO") {
        				return false;
        			}else {
        				return true;
        			}
        		}else if ($scope.followOnDeal == "SCREENING_COMMITTEE" ){
        			if(indx !== undefined && indx < $scope.indxSkippedStatus && toSkip == "SCREENING_COMMITTEE") {
        				return false;
        			}else {
        				return true;
        			}
        		}
        	}
        	
        	$scope.toTab = function(obj){
        		$scope.statusDeal = Object.keys(obj);
        		$scope.statusDeal.pop();
        		$scope.statusDeal.pop();
        		var array = [...$scope.statusDeal];
		      return array.map(function (key) {
		    	  var value = obj[key];
		    	  return angular.isObject(value) ?
        		          Object.defineProperty(value, '$key', { enumerable: false, value: key}) :
        		          { $key: key, $value: value };
		      	});
        	};
        	
            $scope.$watch('currentStatus', function(){
            	if($scope.currentStatus) {
            		$scope.checkSkipped();
            	}
            });
            
            $scope.$watch('followOnDeal', function(){
            	console.log($scope.followOnDeal);
            });
            
            $scope.$watch('validateDates', function(){
            	if($scope.validateDates) {
            		$scope.dates = $scope.toTab($scope.validateDates);
            		$scope.history = [];
            		for(var i = 0; i< $scope.dates.length;i++){
            			if($scope.dates[i].$key == 'IDENTIFIED')
            				$scope.history['IDENTIFIED'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'SCREENING_COMMITTEE')
            				$scope.history['SCREENING_COMMITTEE'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'TERM_SHEET')
            				$scope.history['TERM_SHEET'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'DUE_DILIGENCE')
            				$scope.history['DUE_DILIGENCE'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'SIGNING')
            				$scope.history['SIGNING'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'IN_PORTFOLIO')
            				$scope.history['IN_PORTFOLIO'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'EXITED')
            				$scope.history['EXITED'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'ON_HOLD')
            				$scope.history['ON_HOLD'] = $scope.dates[i].$value;
            			else if($scope.dates[i].$key == 'DEAD')
            				$scope.history['DEAD'] = $scope.dates[i].$value;
            		}
            	}
            });
        	
        }
    };
})
