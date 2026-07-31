app.directive("resize", function ($window)  {
  return {
	  link: function(scope) {
			function onResize(e) {
		        scope.$broadcast('resizewindow');
		    }
			
		    function cleanUp() {
		        angular.element($window).off('resize', onResize);
		    }
		    
		    angular.element($window).on('resize', onResize);
		    
		    scope.$on('$destroy', cleanUp);
	  }
  }
});