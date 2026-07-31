app.animation('.content-fieldset', function(){
  return {
    beforeAddClass : function(element, className){  
      if (className == 'ng-hide')
        $(element).slideUp({duration: 400});    
    },
    beforeRemoveClass :  function(element, className){
      if (className == 'ng-hide')
        $(element).slideDown({duration: 400});    
    }
}
});

app.directive("accordion",['counter',function(counter){
    return {
        restrict: 'E',
        transclude: true,
        templateUrl:'/africinvest-erp/v1/app/shared/accordion/accordion.html',
        scope : {
          isVisible : '=?',
         // addNew:'=',
          title:'@',
          control:'=',
          disabled:'='
        },
        link: function(scope){
          scope.elemNum = counter.getCounterValue() ;
          scope.fieldSetId = "fieldset-" + scope.elemNum;
          scope.contentFieldSet = "content-fieldset-" + scope.elemNum ;
        },
        controller: function($scope,$timeout){
        	if($scope.control && $scope.control.addFunction)
        		$scope.showAddIcon=true ; 
        	else
        		$scope.showAddIcon=false ; 
        	
        	
          $scope.isVisible = true ;
          $scope.toggleContent = function(isVisible,accordionId,accordionContent){
            if (this.isVisible){
              $scope.isVisible = false ; 
              setTimeout(function(){
                angular.element("#"+accordionId).addClass("fieldset-close");
              },300);
            }else{
              $scope.isVisible = true ;
              angular.element("#"+accordionId).removeClass("fieldset-close");
            }
          } 
        }
    };
}]);