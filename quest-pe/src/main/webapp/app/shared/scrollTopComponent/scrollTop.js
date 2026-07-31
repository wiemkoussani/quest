app.directive("scrollTop", function($timeout){
	return {
		restrict: 'E',
		templateUrl:'/africinvest-erp/v1/app/shared/scrollTopComponent/scrollTpl.html',
		link:function(scope,$elm){
			//Initialisation
			$doc = angular.element("html,body");
			$elm.css({"display":"none"});
			
			// Test if the class existed on the DOM 
			scope.verifExistedFooter = function () {				
				scope.footerExist = angular.element(".footer-add-contact");
				if (scope.footerExist.length) {
					$elm.children().css({"bottom":"67px"});
				}else {
					$elm.children().css({"bottom":"13px"});
				}
			}

			// When the user scrolls down 20px from the top of the document, show the button
			window.onscroll = function() {scrollFunction()};
			function scrollFunction() {
				scope.verifExistedFooter();
			    if (document.body.scrollTop > 120 || document.documentElement.scrollTop > 120) {
			    	$elm.css({"display":"block"});
			    }else {
			    	$elm.css({"display":"none"});
			    }
			}
			
			// When the user clicks on the icon, scroll to the top of the document
			scope.topFunction = function () {
				$doc.animate({scrollTop: 0}, 400);
			}
		}
	}
});