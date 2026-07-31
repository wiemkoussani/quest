app.service("counter", function() {
  var count = 0;
  this.getCounterValue = function() {
    return ++count;
  };
});