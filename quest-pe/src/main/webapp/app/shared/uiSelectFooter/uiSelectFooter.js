app.directive('customOption', function($timeout, $document,$compile,$parse){
return {
    restrict: 'A',
    require: "uiSelect",
    link: function(scope, el, attrs){
      var options = JSON.parse(attrs.customOption);
      var buttonText  = options.buttonText;
      var buttonText2 = options.buttonText2;
      var buttonText3 = options.buttonText3;
      
      var tabHideComponent = attrs.tabHideComponent;
      
      $timeout(function(){
    		if(options.buttonText && options.control ){    			
    			el.find('.ui-select-choices-group').append(scope.tplItem);
    			el.find(".ui-select-dropdown").addClass("visible-ui-select");
    		}
      });
      
      scope.tplView = "<div class='ui-select-footer' > "+
	      				  "<span class='group-footer'>"+
	      				   	"<i class='fa fa-plus-circle' aria-hidden='true'></i><span ng-click='showAdd();close();' class='ui-select-btn'>"+buttonText+"</span>"+
	      				    "<i class='fa fa-plus-circle' ng-if='!showBtn2'  aria-hidden='true'></i><span ng-if='!showBtn2' ng-click='elemFn();close();' class='ui-select-btn'>"+buttonText2+"</span>"+
	      				    "<i class='fa fa-plus-circle' ng-if='!showBtn3'  aria-hidden='true'></i><span ng-if='!showBtn3' ng-click='elemFn3();close();' class='ui-select-btn'>"+buttonText3+"</span>"+
	      				    "<span>"+
      				   "</div>";
  	  scope.tplItem = $compile(scope.tplView)(scope);
  	  scope.showBtn2 = (buttonText2 === undefined);  
  	  scope.showBtn3 = (buttonText3 === undefined);  
  	  /** Close the dropdown **/
  	  scope.close = function(){
  		  angular.element('.ui-select-dropdown').css({"opacity":"0"});
  	  }
  	  
  	  /** Call function in controller **/
  	  scope.showModal = function() {
  		  var elem = $parse(options.control) ;
          elem(scope);
  	  }
  	  
  	  scope.elemFn  = function () {  		  
  		  var elem2 = $parse(options.control2) ;
  		  elem2(scope);
  	  }
  	  
  	  scope.elemFn3  = function () {  
  		  console.log(options)
		  var elem3 = $parse(options.control3) ;
		  elem3(scope);
	  }
  	  
	  	/** close dropdown list while tabulation **/
  	  // on clicking tab hide the element with the class in tabHideComponent
  	  if(tabHideComponent){
  		$(el).on('keydown', '.ui-select-search',function(e){
  	  	    if(event.keyCode == 9) {
//  	  	       $(e.target).parents(".selectize-input").next().addClass('ng-hide');
  	  	        $(el).find(tabHideComponent).addClass('ng-hide');
            }
  	  	})
  	  }
  	  
    },
    controller:function($scope,$compile,$uibModal){
    	/** Show Modal when user click ADD USER **/
        $scope.showAdd = function() {
        	$scope.showModal();
        	$scope.close();
        }
     }
  };
})