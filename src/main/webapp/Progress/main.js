// Default example
var disneyInterval;

// Example with some options
var supermanInterval;

// Example with overlay
var batmanInterval;

// Examples with directions
var jurassicIntervalLR;
var jurassicIntervalRL;
var jurassicIntervalBT;
var jurassicIntervalTB;

// Examples with filters
var spidermanSepiaInterval;
var spidermanBlurInterval;
var spidermanInvertInterval;
var spidermanOpacityInterval;
var spidermanHueInterval;
var spidermanGrayscaleInterval;

function playDemo (id, index, interval) {
  $('#demo-msg-' + index).animate({
    'opacity': '0'
  });
  $('#demo-progress-' + index).animate({
    'opacity': '1'
  });
  var p = 0;
  $('#' + id).loadgo('resetprogress');
  $('#demo-progress-' + index).html('0%');
  window.setTimeout(function () {
    interval = window.setInterval(function (){
      if ($('#' + id).loadgo('getprogress') === 100) {
        window.clearInterval(interval);
        $('#demo-msg-' + index).animate({
          'opacity': '1'
        });
        $('#demo-progress-' + index).animate({
          'opacity': '0'
        });
        return;
      }

      var prog = p * 10;
      $('#' + id).loadgo('setprogress', prog);
      $('#demo-progress-' + index).html(prog + '%');
      p++;
    }, 150);
  }, 300);
}

$(window).load(function () {
alert('ok');
  $("#disney").load(function() {
    // Example #1
    $('#disney').loadgo();
  }).each(function() {
    if (this.complete) {
      $(this).load();
    }
  });

 

});
