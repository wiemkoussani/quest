app.directive("slickTags", function($timeout){
	return {
		restrict: 'E',
		templateUrl:'/africinvest-erp/v1/app/shared/slickTags/slickTags.html',
		scope: {
			tagsData : "=",
			model : "=",
			fieldName : "@",
			placeHolder :"@",
			footerLabel : "@",
			footerFn : "&"
		},
		link : function(scope, element, attr) {
			
			$timeout(function(){				
				angular.element("#"+attr.id+" .ui-select-search" ).on("focus",function() {
					angular.element("#"+attr.id+" .ui-select-search" ).click();
				});
			});
			
			scope.getWidths = function(){
				var listWidth = angular.element('.ui-select-match-item').map(function(){
				    return angular.element(this).width() +15;
				});
				return listWidth ;
			}
			
			scope.selectItem = function (id) {
				if (attr.id == "related-to"){
					$("#related-to span.ui-select-match-item").each(function(){
						if ($(this).context.children[1].textContent.startsWith('#'))
						   $(this).addClass('hashtags-item');
					})
				}
				scope.taggsWidth = angular.element("#"+attr.id+" .ui-select-match").width() ;
				scope.containerElements = angular.element("#"+attr.id+" .ui-select-container").width();
				angular.element("#"+attr.id+" .ui-select-multiple > div").scrollLeft(0);
				if(scope.taggsWidth > scope.containerElements)
					angular.element("#"+attr.id+" .fa-angle-right.tagsicon-is-hidden").css({"opacity":"1"}); 
				
				scope.widths = scope.getWidths();
			};
			
			scope.showNavsTags = function(){				
				$timeout(function(){
					scope.selectItem();
				},100);
			}
			scope.showNavsTags();
			
			scope.removeItem = function() {
				scope.taggsWidth = angular.element("#"+attr.id+" .ui-select-match").width() ;
				scope.containerElements = angular.element("#"+attr.id+" .ui-select-container").width();
				if(scope.taggsWidth < scope.containerElements)
					angular.element("#"+attr.id+" .fa-angle-right.tagsicon-is-hidden").css("opacity","0");
				scope.widths = scope.getWidths();
			};
			
			/** Navs NEXT/PRED Icons **/ ;
			scope.count = 0;scope.sumWidth = 0;
			scope.predTags = function() {
				if(scope.count > 0 &&  scope.widths.length >= scope.count){			
					scope.sumWidth -= scope.widths[scope.count-1];
					angular.element("#"+attr.id+" .ui-select-multiple > div").scrollLeft(scope.sumWidth);
					angular.element("#"+attr.id+" .fa-angle-left").css({"opacity":"1"});
					angular.element("#"+attr.id+" .fa-angle-right").css({"opacity":"1"});
				}
				if (scope.sumWidth > 0)
					scope.count-- ;
				else if(scope.sumWidth == 0){					
					scope.count = 0;
					angular.element("#"+attr.id+" .fa-angle-left").css({"opacity":"0"});
					angular.element("#"+attr.id+" .fa-angle-right").css({"opacity":"1"});
				}
			}
			
			scope.nextTags = function() {	
				if(scope.count <= scope.widths.length-1){			
					scope.sumWidth += scope.widths[scope.count];
					angular.element("#"+attr.id+" .ui-select-multiple > div").scrollLeft(scope.sumWidth);
					scope.count++;
					angular.element("#"+attr.id+" .fa-angle-left").css({"opacity":"1"});
					angular.element("#"+attr.id+" .fa-angle-right").css({"opacity":"1"});
				}
				if(scope.count == scope.widths.length){
					angular.element("#"+attr.id+" .fa-angle-right").css({"opacity":"0"});
				}
					
			}
		},controller : function ($scope,$timeout){
			
			$scope.objectModel= {model : undefined} ;
			
			$scope.updateModel=function(){
				$scope.model = $scope.objectModel.model;
			}
			
			$timeout(function(){
				$scope.objectModel= {model : $scope.model} ;
			},200)
			
			
			$scope.$watch('model',function(){
				$scope.objectModel= {model : $scope.model} ;
			})
			
		    $scope.transformTagTorelatedToObject = function (newTag) {
			  if(newTag.startsWith("#")){
				  var item = { id:null, name: newTag};
				  return item;
			  }
			  return null;
		    };
			
		}
	}
});