/* BEAUTY ZONE - page scripts: navbar, confirmations, live slot picker, live admin stats */
document.addEventListener('DOMContentLoaded', function () {

  // Navbar gets a hairline once the page scrolls
  var nav = document.querySelector('.bz-navbar');
  if (nav) {
    var onScroll = function () { nav.classList.toggle('scrolled', window.scrollY > 20); };
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
  }

  // Flash messages fade out after a few seconds
  setTimeout(function () {
    document.querySelectorAll('.alert.auto-dismiss').forEach(function (a) {
      if (window.bootstrap) { bootstrap.Alert.getOrCreateInstance(a).close(); }
    });
  }, 7000);

  // Confirm before destructive actions: <form data-confirm="Are you sure?">
  document.querySelectorAll('form[data-confirm]').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      if (!window.confirm(f.dataset.confirm)) { e.preventDefault(); }
    });
  });

  // Ask for an optional reason: <form data-prompt="Reason?"><input type="hidden" name="remark">
  document.querySelectorAll('form[data-prompt]').forEach(function (f) {
    f.addEventListener('submit', function (e) {
      var reason = window.prompt(f.dataset.prompt, '');
      if (reason === null) { e.preventDefault(); return; }
      var input = f.querySelector('input[name="remark"]');
      if (input) { input.value = reason; }
    });
  });

  // Payment form: fill the amount from the chosen booking
  var bookingSelect = document.getElementById('paymentBooking');
  var amountInput = document.getElementById('paymentAmount');
  if (bookingSelect && amountInput) {
    bookingSelect.addEventListener('change', function () {
      var opt = bookingSelect.options[bookingSelect.selectedIndex];
      if (opt && opt.dataset.amount && !amountInput.value) { amountInput.value = opt.dataset.amount; }
    });
  }

  initSlotPicker();
  initAdminStats();
});

/* Live slot picker: reads free slots from /api/slots/available and refreshes every 10 s,
   so a slot taken by someone else disappears while you are still choosing. */
function initSlotPicker() {
  var box = document.getElementById('slotPicker');
  if (!box) { return; }
  var dateInput = document.getElementById('bookingDate');
  var hidden = document.getElementById('slotId');
  var list = document.getElementById('slotList');
  var msg = document.getElementById('slotMessage');
  var submit = document.getElementById('bookBtn');
  var required = box.dataset.required === 'true';

  function toggleSubmit() { if (submit) { submit.disabled = required && !hidden.value; } }

  function load() {
    if (!dateInput.value) {
      list.innerHTML = '';
      msg.textContent = 'Choose a date to see which times are free.';
      return;
    }
    fetch(box.dataset.url + '?date=' + encodeURIComponent(dateInput.value), { headers: { 'Accept': 'application/json' } })
      .then(function (r) { if (!r.ok) { throw new Error('bad status'); } return r.json(); })
      .then(function (slots) {
        var selected = hidden.value;
        var stillThere = false;
        list.innerHTML = '';
        slots.forEach(function (s) {
          var b = document.createElement('button');
          b.type = 'button';
          b.className = 'slot-chip' + (String(s.id) === selected ? ' active' : '');
          b.textContent = s.label;
          if (String(s.id) === selected) { stillThere = true; }
          b.addEventListener('click', function () {
            hidden.value = s.id;
            list.querySelectorAll('.slot-chip').forEach(function (x) { x.classList.remove('active'); });
            b.classList.add('active');
            msg.textContent = 'Selected: ' + s.label;
            toggleSubmit();
          });
          list.appendChild(b);
        });
        if (!slots.length) {
          hidden.value = '';
          msg.textContent = 'No free times on this date. Try another day.';
        } else if (selected && !stillThere) {
          hidden.value = '';
          msg.textContent = 'That time was just booked by someone else. Please choose another.';
        } else if (!selected) {
          msg.textContent = slots.length + ' time(s) free. Pick one.';
        }
        toggleSubmit();
      })
      .catch(function () { msg.textContent = 'Could not load times right now. Check your connection and try again.'; });
  }

  dateInput.addEventListener('change', function () { hidden.value = ''; load(); toggleSubmit(); });
  setInterval(load, 10000);
  load();
  toggleSubmit();
}

/* Admin dashboard: refresh the headline numbers every 15 seconds */
function initAdminStats() {
  var holder = document.getElementById('adminStats');
  if (!holder) { return; }
  function set(key, value) {
    var el = document.querySelector('[data-stat="' + key + '"]');
    if (el) { el.textContent = value; }
  }
  function refresh() {
    fetch('/api/admin/stats', { headers: { 'Accept': 'application/json' } })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (d) {
        if (!d) { return; }
        set('customers', d.totalCustomers);
        set('bookings', d.totalBookings);
        set('pending', d.pendingRequests);
        set('revenue', '\u20B9' + Number(d.revenue).toLocaleString('en-IN'));
        set('openSlots', d.openSlots);
      })
      .catch(function () { /* keep the numbers already on screen */ });
  }
  setInterval(refresh, 15000);
}
