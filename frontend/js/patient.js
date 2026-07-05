/* ==========================================================================
   patient.js - CRUD, search and validation for the Patients page.
   ========================================================================== */

(function () {
  let data = HMS.getData();
  let editingId = null;

  const modal = document.getElementById('patientModal');
  const form = document.getElementById('patientForm');
  const formError = document.getElementById('formError');

  function doctorOptions(selectedId) {
    return data.doctors.map(d =>
      `<option value="${d.id}" ${d.id === selectedId ? 'selected' : ''}>${HMS.escapeHtml(d.name)}</option>`
    ).join('');
  }

  function renderRows(filterText = '') {
    const rows = data.patients.filter(p =>
      p.name.toLowerCase().includes(filterText.toLowerCase())
    );
    const tbody = document.getElementById('patientRows');

    if (!rows.length) {
      tbody.innerHTML = `<tr><td colspan="9" class="empty-state">No patients found.</td></tr>`;
      return;
    }

    tbody.innerHTML = rows.map(p => {
      const doctor = data.doctors.find(d => d.id === p.doctorId);
      return `<tr>
        <td>${p.id}</td>
        <td>${HMS.escapeHtml(p.name)}</td>
        <td>${p.age}</td>
        <td>${p.gender}</td>
        <td>${p.bloodGroup}</td>
        <td>${p.phone}</td>
        <td>${HMS.escapeHtml(p.disease)}</td>
        <td>${doctor ? HMS.escapeHtml(doctor.name) : '—'}</td>
        <td class="row-actions">
          <button class="icon-btn edit-btn" data-id="${p.id}" title="Edit">&#9998;</button>
          <button class="icon-btn delete-btn" data-id="${p.id}" title="Delete">&#128465;</button>
        </td>
      </tr>`;
    }).join('');

    tbody.querySelectorAll('.edit-btn').forEach(btn =>
      btn.addEventListener('click', () => openModal(Number(btn.dataset.id)))
    );
    tbody.querySelectorAll('.delete-btn').forEach(btn =>
      btn.addEventListener('click', () => deletePatient(Number(btn.dataset.id)))
    );
  }

  function openModal(id = null) {
    editingId = id;
    formError.classList.remove('show');
    document.getElementById('fDoctor').innerHTML = doctorOptions(null);

    if (id) {
      const p = data.patients.find(p => p.id === id);
      document.getElementById('modalTitle').textContent = 'Update Patient';
      document.getElementById('patientId').value = p.id;
      document.getElementById('fName').value = p.name;
      document.getElementById('fAge').value = p.age;
      document.getElementById('fGender').value = p.gender;
      document.getElementById('fBloodGroup').value = p.bloodGroup;
      document.getElementById('fPhone').value = p.phone;
      document.getElementById('fAddress').value = p.address;
      document.getElementById('fDisease').value = p.disease;
      document.getElementById('fDoctor').value = p.doctorId;
    } else {
      document.getElementById('modalTitle').textContent = 'Add Patient';
      form.reset();
      document.getElementById('patientId').value = '';
    }
    modal.classList.add('open');
  }

  function closeModal() {
    modal.classList.remove('open');
  }

  function validate() {
    const name = document.getElementById('fName').value.trim();
    const age = Number(document.getElementById('fAge').value);
    const phone = document.getElementById('fPhone').value.trim();

    if (!name) return 'Name is required.';
    if (!age || age <= 0 || age > 130) return 'Please enter a valid age between 1 and 130.';
    if (!/^[6-9]\d{9}$/.test(phone)) return 'Please enter a valid 10-digit mobile number.';
    return null;
  }

  function savePatient() {
    const err = validate();
    if (err) {
      formError.textContent = err;
      formError.classList.add('show');
      return;
    }

    const patient = {
      id: editingId || HMS.nextId(data.patients),
      name: document.getElementById('fName').value.trim(),
      age: Number(document.getElementById('fAge').value),
      gender: document.getElementById('fGender').value,
      bloodGroup: document.getElementById('fBloodGroup').value,
      phone: document.getElementById('fPhone').value.trim(),
      address: document.getElementById('fAddress').value.trim(),
      disease: document.getElementById('fDisease').value.trim(),
      doctorId: Number(document.getElementById('fDoctor').value)
    };

    if (editingId) {
      data.patients = data.patients.map(p => p.id === editingId ? patient : p);
    } else {
      // duplicate ID guard (mirrors DuplicatePatientException on the backend)
      if (data.patients.some(p => p.id === patient.id)) {
        formError.textContent = 'A patient with this ID already exists.';
        formError.classList.add('show');
        return;
      }
      data.patients.push(patient);
    }

    HMS.saveData(data);
    closeModal();
    renderRows(document.getElementById('searchInput').value);
  }

  function deletePatient(id) {
    if (!confirm('Delete this patient record?')) return;
    data.patients = data.patients.filter(p => p.id !== id);
    HMS.saveData(data);
    renderRows(document.getElementById('searchInput').value);
  }

  document.getElementById('addBtn').addEventListener('click', () => openModal());
  document.getElementById('modalClose').addEventListener('click', closeModal);
  document.getElementById('cancelBtn').addEventListener('click', closeModal);
  document.getElementById('saveBtn').addEventListener('click', savePatient);
  document.getElementById('searchInput').addEventListener('input', (e) => renderRows(e.target.value));

  renderRows();
})();
