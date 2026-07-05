/* ==========================================================================
   doctor.js - CRUD, search and validation for the Doctors page.
   ========================================================================== */

(function () {
  let data = HMS.getData();
  let editingId = null;

  const modal = document.getElementById('doctorModal');
  const form = document.getElementById('doctorForm');
  const formError = document.getElementById('formError');

  function renderRows(filterText = '') {
    const rows = data.doctors.filter(d =>
      d.name.toLowerCase().includes(filterText.toLowerCase())
    );
    const tbody = document.getElementById('doctorRows');

    if (!rows.length) {
      tbody.innerHTML = `<tr><td colspan="8" class="empty-state">No doctors found.</td></tr>`;
      return;
    }

    tbody.innerHTML = rows.map(d => `
      <tr>
        <td>${d.id}</td>
        <td>${HMS.escapeHtml(d.name)}</td>
        <td><span class="badge badge-info">${HMS.escapeHtml(d.specialization)}</span></td>
        <td>${d.experience} yrs</td>
        <td>${HMS.formatCurrency(d.fee)}</td>
        <td>${HMS.escapeHtml(d.availableTime || '')}</td>
        <td>${d.contact || ''}</td>
        <td class="row-actions">
          <button class="icon-btn edit-btn" data-id="${d.id}" title="Edit">&#9998;</button>
          <button class="icon-btn delete-btn" data-id="${d.id}" title="Delete">&#128465;</button>
        </td>
      </tr>`
    ).join('');

    tbody.querySelectorAll('.edit-btn').forEach(btn =>
      btn.addEventListener('click', () => openModal(Number(btn.dataset.id)))
    );
    tbody.querySelectorAll('.delete-btn').forEach(btn =>
      btn.addEventListener('click', () => deleteDoctor(Number(btn.dataset.id)))
    );
  }

  function openModal(id = null) {
    editingId = id;
    formError.classList.remove('show');

    if (id) {
      const d = data.doctors.find(d => d.id === id);
      document.getElementById('modalTitle').textContent = 'Update Doctor';
      document.getElementById('doctorId').value = d.id;
      document.getElementById('fName').value = d.name;
      document.getElementById('fSpecialization').value = d.specialization;
      document.getElementById('fExperience').value = d.experience;
      document.getElementById('fFee').value = d.fee;
      document.getElementById('fAvailableTime').value = d.availableTime;
      document.getElementById('fContact').value = d.contact;
    } else {
      document.getElementById('modalTitle').textContent = 'Add Doctor';
      form.reset();
      document.getElementById('doctorId').value = '';
    }
    modal.classList.add('open');
  }

  function closeModal() {
    modal.classList.remove('open');
  }

  function validate() {
    const name = document.getElementById('fName').value.trim();
    const experience = Number(document.getElementById('fExperience').value);
    const fee = Number(document.getElementById('fFee').value);

    if (!name) return 'Name is required.';
    if (experience < 0) return 'Experience cannot be negative.';
    if (fee < 0) return 'Consultation fee cannot be negative.';
    return null;
  }

  function saveDoctor() {
    const err = validate();
    if (err) {
      formError.textContent = err;
      formError.classList.add('show');
      return;
    }

    const doctor = {
      id: editingId || HMS.nextId(data.doctors),
      name: document.getElementById('fName').value.trim(),
      specialization: document.getElementById('fSpecialization').value.trim(),
      experience: Number(document.getElementById('fExperience').value),
      fee: Number(document.getElementById('fFee').value),
      availableTime: document.getElementById('fAvailableTime').value.trim(),
      contact: document.getElementById('fContact').value.trim()
    };

    if (editingId) {
      data.doctors = data.doctors.map(d => d.id === editingId ? doctor : d);
    } else {
      data.doctors.push(doctor);
    }

    HMS.saveData(data);
    closeModal();
    renderRows(document.getElementById('searchInput').value);
  }

  function deleteDoctor(id) {
    if (!confirm('Delete this doctor record?')) return;
    data.doctors = data.doctors.filter(d => d.id !== id);
    HMS.saveData(data);
    renderRows(document.getElementById('searchInput').value);
  }

  document.getElementById('addBtn').addEventListener('click', () => openModal());
  document.getElementById('modalClose').addEventListener('click', closeModal);
  document.getElementById('cancelBtn').addEventListener('click', closeModal);
  document.getElementById('saveBtn').addEventListener('click', saveDoctor);
  document.getElementById('searchInput').addEventListener('input', (e) => renderRows(e.target.value));

  renderRows();
})();
