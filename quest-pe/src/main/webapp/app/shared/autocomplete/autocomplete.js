app.directive("autoComplete",["$timeout",function($timeout){
  return {
    restrict: 'E',
    transclude: true,
    templateUrl:'/africinvest-erp/v1/app/shared/autocomplete/autocomplete.html',
    scope : {
         itemsData : '=',
         labelAddItem: '@',
         placeholderVal: '@',
         autoCompId: '@',
//         autocompleteName :"@"
    },
    link: function(scope){
      if(scope.labelAddItem){
        $timeout(function(){
          angular.element("#"+scope.autoCompId+"_dropdown").append(scope.item);
        });
      }
      
      scope.removeClass = function(){
        angular.element(".angucomplete-row").removeClass('angucomplete-selected-row'); 
      }
    },
    controller: function($scope,$timeout,$compile,$uibModal){
      $scope.showAddUser = false ;
      
      /** Add element to DropDown template **/
      if ($scope.labelAddItem){
        var appendItem = '<div class="angucomplete-row last-item" ng-show="showAddUser" ng-mouseenter="removeClass()" '+ 
                       'ng-show="!showDropdown" ng-click="showModal()"><i class="fa fa-plus" aria-hidden="true"></i> '+ 
                       '<span>{{labelAddItem}}</span></div>';
        $scope.item = $compile(appendItem)($scope);    
      }
      
      /** Select Object From List  **/
      $scope.selectedPerson = function(selected){
        if(typeof selected != 'undefined'){
          if(selected.originalObject != null)
               $scope.showAddUser = false ;
        }      
      }
      
      /** Callback when user try to enter string in input **/
      $scope.inputChanged = function($item){
        if ($item.length > 0)
          $scope.showAddUser = true ;
        else 
          $scope.showAddUser = false ;
      }
  
      /** Show Modal when user click ADD USER **/
      $scope.showModal = function() {
        var modalInstance = $uibModal.open({
          templateUrl: '../../app/components/crm/addCompany.html',
          backdrop : false,
          windowClass:'modal-complete',
          controller : ['$scope','$uibModalInstance',function($scope, $uibModalInstance) {
             $scope.cancel = function(){
               $uibModalInstance.close()
             }
             
             $timeout(function () {
            	 $('.modal-dialog').draggable();
             },1000);
          }],
       });
        
        $scope.$broadcast('angucomplete-alt:clearInput', 'ex2');
        $scope.showAddUser = false ;
      }
      
     }
    };
}]);