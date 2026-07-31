app.directive('myModelValue', function () {
    return {
        restrict: 'A',
        require: 'ngModel',
        scope: {
            model: '=ngModel'
        },
        link: function (scope, element, attr, controller) {
            attr.$observe('myModelValue', function (finalValue) {
            	if(!isNaN(finalValue))
            		scope.model = Number(finalValue);
            	else
            		scope.model = null;
            });
        }
    };
});