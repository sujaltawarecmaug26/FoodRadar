(() => {
  const form = document.querySelector('#registerForm, #loginForm');
  if (!form) return;
  const fields = [...form.querySelectorAll('input:not([type=hidden])')];
  const fullName = /^(?!.*[\uFE0E\uFE0F])\p{L}[\p{L}\p{Mn}\p{Mc}]*(?: \p{L}[\p{L}\p{Mn}\p{Mc}]*)*$/u;
  const email = /^(?=[^@]{1,64}@)[a-zA-Z][a-zA-Z0-9_%+-]*(?:\.[a-zA-Z0-9_%+-]+)*@(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\.)+[a-zA-Z]{2,63}$/;
  const clean = text => text.normalize('NFC').replace(/\p{Zs}+/gu, ' ').replace(/^ | $/g, '');
  const confirmation = document.getElementById('confirmPassword');
  form.noValidate = true;

  function errorFor(field) {
    const value = field.value;
    switch (field.id) {
      case 'name':
        if (!fullName.test(clean(value)) || clean(value).length > 100)
          return 'Invalid username. Only letters and spaces are allowed.';
        break;
      case 'email':
      case 'loginEmail':
        if (value.length > 190 || !email.test(value))
          return 'Invalid email address. Please enter a valid email address such as suraj@gmail.com.';
        break;
      case 'password':
        if (!value.trim() || value.length < 8 || new TextEncoder().encode(value).length > 72)
          return 'Use at least 8 characters and at most 72 UTF-8 bytes.';
        break;
      case 'confirmPassword':
        if (!value || value !== form.elements.password.value) return 'Passwords do not match.';
        break;
      case 'loginPassword':
        if (!value) return 'Enter your password.';
    }
    return '';
  }

  function check(field) {
    const message = errorFor(field);
    field.setCustomValidity(message);
    field.classList.toggle('is-invalid', !!message);
    field.classList.toggle('is-valid', !message);
    field.setAttribute('aria-invalid', String(!!message));
    document.getElementById(field.id + 'Feedback').textContent = message;
    return !message;
  }

  for (const field of fields) {
    field.addEventListener('input', event => {
      if (event.isComposing) return;
      check(field);
      if (field.id === 'password' && confirmation.value) check(confirmation);
    });
    field.addEventListener('blur', () => {
      if (field.id === 'name') field.value = clean(field.value);
      if (!field.classList.contains('is-invalid')) check(field);
    });
  }
  form.addEventListener('submit', event => {
    if (confirmation) form.elements.namedItem('name').value = clean(form.elements.namedItem('name').value);
    const invalid = fields.filter(field => !check(field));
    if (invalid.length) {
      event.preventDefault();
      invalid[0].focus();
    }
  });
})();
