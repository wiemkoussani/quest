app.controller('froalaTextEditorController',function($scope,$uibModalInstance,text){
	
	$scope.myHtml = text;
	$scope.froalaOptions = {
			key:'8SXSJ1LHAFJVCXCLS==',
			toolbarButtons: ['fullscreen', 'bold', 'italic', 'underline', 'strikeThrough', 'subscript', 'superscript', '|', 'fontFamily', 'fontSize', 'color', 'inlineStyle', 'paragraphStyle', '|', 'paragraphFormat', 'align', 'formatOL', 'formatUL', 'outdent', 'indent', 'quote', 'insertLink', 'insertImage', 'insertVideo', 'insertFile', 'insertTable', '|', 'emoticons', 'specialCharacters', 'insertHR', 'selectAll', 'clearFormatting', '|', 'print', 'help', 'html'],
		    pluginsEnabled: null,
		    fontSize: ['8'],
	}

	$scope.save = function(){
		$uibModalInstance.close($scope.myHtml);
	}
	
	$scope.cancel = function(){
		$uibModalInstance.dismiss('cancel');
	};
	
	 
//	setTimeout(function () {
//		$scope.draggableModal = {containment: 'parent', scroll:false } ;
//		$('.modal-dialog').draggable($scope.draggableModal);
//	},500);
})