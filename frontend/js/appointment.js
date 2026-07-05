/* ==========================================================================
   appointment.js - booking, updating, cancelling appointments.
   Prevents double-booking a doctor for the same date & time
   (mirrors AppointmentException on the Java backend).
   ========================================================================== */

(function () {
  let data = HMS.getData();
  let editingId = null;

  const modal = document.getElementById('apptModal');
  const formError = document.getElementById('formError');

  function patientName(id) {
    const p = data.patients.find(p => p.id === id);
    return p ? p.name : 'Unknown';
  }

  function doctorName(id) {
    const d = data.doctors.find(d => d.id === id);
    return d ? d.name : 'Unknown';
  }

  function statusBadge(status) {
    const map = { SCHEDULED: 'badge-info', COMPLETED: 'badge-success', CANCELLED: 'badge-danger' };
    return `<span class="badge ${map[status] || 'badge-info'}">${status}</span>`;
  }

  function renderRows(filterText = '') {
    const rows = data.appointments.filter(a =>
      filterText ? String(a.patientId).includes(filterText) : true
    );
    const tbody = document.getElementById('apptRows');

    if (!rows.length) {
      tbody.innerHTML = `<tr><td colspan="7" class="empty-state">No appointments found.</td></tr>`;
      return;
    }

    tbody.innerHTML = rows.map(a => `
      <tr>
        <td>${a.id}</td>
        <td>${HMS.escapeHtml(patientName(a.patientId))}</td>
        <td>${HMS.escapeHtml(doctorName(a.doctorId))}</td>
        <td>${a.date}</td>
        <td>${a.time}</td>
        <td>${statusBadge(a.status)}</td>
        <td class="row-actions">
          <button class="icon-btn edit-btn" data-id="${a.id}" title="Edit">&#9998;</button>
          <button class="icon-btn cancel-btn" data-id="${a.id}" title="Cancel">&#10060;</button>
        </td>
      </tr>`
    ).join('');

    tbody.querySelectorAll('.edit-btn').forEach(btn =>
      btn.addEventListener('click', () => openModal(Number(btn.dataset.id)))
    );
    tbody.querySelectorAll('.cancel-btn').forEach(btn =>
      btn.addEventListener('click', () => cancelAppt(Number(btn.dataset.id)))
    );
  }

  function fillSelects(selectedPatient, selectedDoctor) {
    document.getElementById('fPatient').innerHTML = data.patients.map(p =>
      `<option value="${p.id}" ${p.id === selectedPatient ? 'selected' : ''}>${HMS.escapeHtml(p.name)} (#${p.id})</option>`
    ).join('');
    document.getElementById('fDoctor').innerHTML = data.doctors.map(d =>
      `<option value="${d.id}" ${d.id === selectedDoctor ? 'selected' : ''}>${HMS.escapeHtml(d.name)} (#${d.id})</option>`
    ).join('');
  }

  function openModal(id = null) {
    editingId = id;
    formError.classList.remove('show');

    if (id) {
      const a = data.appointments.find(a => a.id === id);
      fillSelects(a.patientId, a.doctorId);
      document.getElementById('modalTitle').textContent = 'Update Appointment';
      document.getElementById('apptId').value = a.id;
      document.getElementById('fDate').value = a.date;
      document.getElementById('fTime').value = a.time;
      document.getElementById('fStatus').value = a.status;
    } else {
      fillSelects(null, null);
      document.getElementById('modalTitle').textContent = 'Book Appointment';
      document.getElementById('apptId').value = '';
      document.getElementById('fDate').value = HMS.todayStr();
      document.getElementById('fTime').value = '';
      document.getElementById('fStatus').value = 'SCHEDULED';
    }
    modal.classList.add('open');
  }

  function closeModal() {
    modal.classList.remove('open');
  }

  function saveAppt() {
    const doctorId = Number(document.getElementById('fDoctor').value);
    const date = document.getElementById('fDate').value;
    const time = document.getElementById('fTime').value;

    if (!date || !time) {
      formError.textContent = 'Please choose both a date and a time.';
      formError.classList.add('show');
      return;
    }

    const clash = data.appointments.some(a =>
      a.doctorId === doctorId && a.date === date && a.time === time &&
      a.status !== 'CANCELLED' && a.id !== editingId
    );
    if (clash) {
      formError.textContent = 'This doctor already has an appointment at that date and time.';
      formError.classList.add('show');
      return;
    }

    const appt = {
      id: editingId || HMS.nextId(data.appointments),
      patientId: Number(document.getElementById('fPatient').value),
      doctorId,
      date,
      time,
      status: document.getElementById('fStatus').value
    };

    if (editingId) {
      data.appointments = data.appointments.map(a => a.id === editingId ? appt : a);
    } else {
      data.appointments.push(appt);
    }

    HMS.saveData(data);
    closeModal();
    renderRows(document.getElementById('searchInput').value);
  }

  function cancelAppt(id) {
    if (!confirm('Cancel this appointment?')) return;
    data.appointments = data.appointments.map(a => a.id === id ? { ...a, status: 'CANCELLED' } : a);
    HMS.saveData(data);
    renderRows(document.getElementById('searchInput').value);
  }

  document.getElementById('addBtn').addEventListener('click', () => openModal());
  document.getElementById('modalClose').addEventListener('click', closeModal);
  document.getElementById('cancelBtn').addEventListener('click', closeModal);
  document.getElementById('saveBtn').addEventListener('click', saveAppt);
  document.getElementById('searchInput').addEventListener('input', (e) => renderRows(e.target.value));

  renderRows();
})();
