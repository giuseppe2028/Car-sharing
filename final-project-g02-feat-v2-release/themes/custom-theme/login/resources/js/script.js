document.addEventListener('DOMContentLoaded', () => {
    const birthdateInput = document.querySelector('input[type="date"][name="birthdate"]');
    if (birthdateInput) {
        // Set min and max attributes
        birthdateInput.setAttribute('min', '1900-01-01');

        const today = new Date();
        const maxDate = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate());
        const maxDateStr = maxDate.toISOString().split('T')[0];
        birthdateInput.setAttribute('max', maxDateStr);
    }

    const form = document.querySelector('form#kc-register-form');
    if (form && birthdateInput) {
        form.addEventListener('submit', (e) => {
            const val = birthdateInput.value;
            if (!val) return; // required validation handled elsewhere
            const dateVal = new Date(val);
            const minDate = new Date('1900-01-01');
            const today = new Date();
            const maxDate = new Date(today.getFullYear() - 18, today.getMonth(), today.getDate());

            if (dateVal < minDate || dateVal > maxDate) {
                e.preventDefault();
                alert('Date of birth must be between 1900-01-01 and at least 18 years ago.');
                birthdateInput.focus();
            }
        });
    }
});
