app.directive('sidebarDirective', function() {
    return {
        link : function(scope, element, attr) {
            scope.$watch(attr.sidebarDirective, function(newVal) {
                 scope.stateSideBar = newVal ;
            	 scope.footerClass = angular.element(".footer-add-contact") ;
            	 scope.footerClassRole = angular.element(".footer-save-role") ;
            	 
                 if(newVal)
                  {
                    element.addClass('show'); 
                    if(angular.element(".footer-add-contact").length !== 0 || scope.footerClassRole.length !== 0){
                    	angular.element(".footer-add-contact").addClass("full-footer");
                    	scope.footerClassRole.addClass("full-footer");
                    }
                    return;
                  }
                  element.removeClass('show');
                  if(scope.footerClass.length !== 0 || scope.footerClassRole.length !== 0) {                	  
                	  scope.footerClass.removeClass("full-footer");
                	  scope.footerClassRole.removeClass("full-footer");
                  }
            });
        }
    };
});