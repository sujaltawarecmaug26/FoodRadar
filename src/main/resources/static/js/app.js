(() => {
  const byId = id => document.getElementById(id);
  const form = byId('searchForm');
  if (!form) return;
  const area = byId('locationText'), mode = byId('modeSelect');
  const lat = byId('latitude'), lng = byId('longitude'), selection = byId('selection');
  const locate = byId('locateBtn'), check = byId('verifyLocation');
  const status = byId('locationStatus'), error = byId('locationError');
  const card = byId('addressCard'), suggestions = byId('suggestions'), choices = byId('choices');
  const csrf = form.querySelector('input[name="_csrf"]');
  const invalid = 'Invalid location. Please enter a valid area, city or address.';
  const unavailable = 'The location service is temporarily unavailable. Please try again.';
  const validArea = /^(?=.*\p{L})[\p{L}\p{Mn}\p{Mc}\p{Nd} .,'’()/&+#\-]{1,180}$/u;
  let version = 0, timer, controller, busy = false;
  locate.hidden = false;
  check.hidden = !area.value;
  form.noValidate = true;

  function loading(message = '') {
    busy = !!message;
    locate.disabled = check.disabled = busy;
    byId('locationSpinner').hidden = !busy;
    status.textContent = message;
    form.setAttribute('aria-busy', String(busy));
  }

  function feedback(message = '', verified = false) {
    error.textContent = message;
    area.setCustomValidity(message);
    area.setAttribute('aria-invalid', String(!!message));
    area.classList.toggle('is-invalid', !!message);
    area.classList.toggle('is-valid', verified);
  }

  function cancel() {
    version++;
    clearTimeout(timer);
    controller?.abort();
    suggestions.replaceChildren();
    loading();
    return version;
  }

  function reset() {
    cancel();
    lat.value = lng.value = selection.value = '';
    selection.disabled = true;
    card.hidden = true;
    area.placeholder = 'Area, city or address';
    choices.replaceChildren();
    check.hidden = true;
    feedback();
  }

  function manualValid() {
    const value = area.value.normalize('NFC');
    if (!validArea.test(value) || value.trim().toLowerCase() === 'current location') {
      feedback(invalid);
      return false;
    }
    return true;
  }

  async function post(path, data) {
    controller = new AbortController();
    const abort = controller;
    const timeout = setTimeout(() => abort.abort(), 20000);
    try {
      const response = await fetch(form.dataset.base + path, {
        method: 'POST', body: new URLSearchParams({...data, [csrf.name]: csrf.value}),
        signal: abort.signal, headers: {Accept: 'application/json'}
      });
      if (response.redirected || response.status === 403 || response.status === 401)
        return {error: 'Your session has expired. Please sign in again.'};
      const result = await response.json();
      return response.ok ? result : {error: result.error || unavailable};
    } catch {
      return {error: unavailable};
    } finally {
      clearTimeout(timeout);
    }
  }

  function option(parent, label, action) {
    const button = document.createElement('button');
    button.type = 'button';
    button.textContent = label;
    button.addEventListener('click', action);
    parent.append(button);
  }

  function credit(parent) {
    if (form.dataset.demo === 'true') return;
    const source = document.createElement('div');
    source.className = 'maps-credit';
    source.textContent = 'Google Maps';
    parent.append(source);
  }

  function display(match) {
    choices.replaceChildren();
    selection.value = match.selection;
    selection.disabled = false;
    byId('addressTitle').textContent = match.gps ? 'Your Current Location' : 'Selected Location';
    byId('fullAddress').textContent = match.address;
    const list = byId('addressFields');
    list.replaceChildren();
    for (const [label, value] of Object.entries(match.fields)) {
      const item = document.createElement('div');
      const dt = document.createElement('dt'), dd = document.createElement('dd');
      dt.textContent = label;
      dd.textContent = value;
      item.append(dt, dd);
      list.append(item);
    }
    card.hidden = false;
    check.hidden = true;
    if (match.gps) area.placeholder = 'Using GPS · Type to change';
    feedback('', true);
    status.textContent = match.gps ? 'Location detected successfully.' : 'Location selected.';
  }

  async function resolve(submit = false) {
    const gps = !!(lat.value && lng.value);
    if (!gps && !manualValid()) return;
    const current = cancel();
    choices.replaceChildren();
    feedback();
    loading(gps ? 'Finding your address…' : 'Checking the address…');
    mode.value = gps ? 'nearby' : 'text';
    const result = await post('resolve', gps ? {latitude: lat.value, longitude: lng.value, mode: 'nearby'}
      : {locationText: area.value, mode: 'text'});
    if (current !== version) return;
    loading();
    if (!result.matches?.length) {
      if (gps) reset();
      feedback(result.error || unavailable);
      return;
    }
    if (result.matches.length > 1) {
      status.textContent = 'We found several matches. Choose the correct location.';
      for (const match of result.matches) option(choices, match.address, () => display(match));
      credit(choices);
      choices.firstElementChild.focus();
      return;
    }
    display(result.matches[0]);
    if (submit) form.requestSubmit();
  }

  area.addEventListener('input', event => {
    reset();
    mode.value = 'text';
    if (event.isComposing || !manualValid()) return;
    check.hidden = false;
    if (form.dataset.demo === 'true' || area.value.trim().length < 3) return;
    const current = version;
    timer = setTimeout(async () => {
      const result = await post('suggest', {locationText: area.value});
      if (current !== version) return;
      if (result.error) {
        status.textContent = 'Suggestions unavailable. Use Check address to verify your entry.';
        return;
      }
      for (const label of result.suggestions || []) {
        option(suggestions, label, () => {
          area.value = label;
          resolve();
        });
      }
      if (suggestions.childElementCount) credit(suggestions);
    }, 400);
  });

  area.addEventListener('keydown', event => {
    if (event.key === 'ArrowDown' && suggestions.firstElementChild) {
      event.preventDefault();
      suggestions.firstElementChild.focus();
    }
    if (event.key === 'Escape' && !busy) cancel();
  });

  check.addEventListener('click', () => resolve());
  byId('changeLocation').addEventListener('click', () => {
    reset();
    area.value = '';
    mode.value = 'text';
    area.focus();
  });
  mode.addEventListener('change', () => {
    if (mode.value === 'nearby') {
      reset();
      locate.click();
    }
    else {
      reset();
      area.focus();
      check.hidden = !area.value;
    }
  });

  locate.addEventListener('click', () => {
    reset();
    area.value = '';
    mode.value = 'nearby';
    const current = version;
    const failed = code => {
      if (current !== version) return;
      reset();
      mode.value = 'text';
      feedback(({1: 'Location permission denied. Allow access in your browser or enter an area manually.',
        3: 'Location request timed out. Try again or enter an area manually.'})[code]
        || 'GPS is unavailable. Enter an area manually.');
    };
    if (!navigator.geolocation) return failed(2);
    loading('Detecting your location…');
    navigator.geolocation.getCurrentPosition(position => {
      if (current !== version) return;
      lat.value = position.coords.latitude;
      lng.value = position.coords.longitude;
      resolve();
    }, error => failed(error.code), {enableHighAccuracy: true, timeout: 12000, maximumAge: 30000});
  });

  form.addEventListener('submit', event => {
    if (event.submitter?.name === 'selection') return;
    if (busy) return event.preventDefault();
    if (!selection.disabled && selection.value) {
      loading('Finding food places…');
      return;
    }
    event.preventDefault();
    if (choices.childElementCount) return choices.firstElementChild.focus();
    if (manualValid()) resolve(true);
    else area.focus();
  });
  window.addEventListener('pageshow', event => {
    if (event.persisted) {
      loading();
      if (selection.disabled) check.hidden = !area.value;
    }
  });
})();
