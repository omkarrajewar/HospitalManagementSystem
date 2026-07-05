/* ==========================================================================
   billing.js - generates bills with automatic GST calculation and a
   printable receipt modal.
   ========================================================================== */

(function () {
  let data = HMS.getData();

  const modal = document.getElementById('billModal');
  const printModal = document.getElementById('printModal');
  const formError = document.getElementById('formError');

  function patientName(id) {
    const p = data.patients.find(p => p.id === id);
    return p ? p.name : 'Unknown';
  }

  function subTotal(b) {
    return b.consultationFee + b.medicineCharges + b.roomCharges + b.testCharges;
  }
  function gstAmount(b) {
    return subTotal(b) * (b.gst / 100);
  }
  function total(b) {
    return subTotal(b) + gstAmount(b);
  }

  function renderRows() {
    const tbody = document.getElementById('billRows');
    if (!data.bills.length) {
      tbody.innerHTML = `<tr><td colspan="7" class="empty-state">No bills generated yet.</td></tr>`;
      return;
    }
    tbody.innerHTML = data.bills.map(b => `
      <tr>
        <td>${b.id}</td>
        <td>${HMS.escapeHtml(patientName(b.patientId))}</td>
        <td>${HMS.formatCurrency(subTotal(b))}</td>
        <td>${HMS.formatCurrency(gstAmount(b))}</td>
        <td><strong>${HMS.formatCurrency(total(b))}</strong></td>
        <td>${b.status === 'PAID'
          ? '<span class="badge badge-success">PAID</span>'
          : '<span class="badge badge-warning">PENDING</span>'}</td>
        <td class="row-actions">
          <button class="icon-btn view-btn" data-id="${b.id}" title="View / Print">&#128424;</button>
          ${b.status === 'PENDING' ? `<button class="icon-btn pay-btn" data-id="${b.id}" title="Mark Paid">&#10003;</button>` : ''}
        </td>
      </tr>`
    ).join('');

    tbody.querySelectorAll('.view-btn').forEach(btn => btn.addEventListener('click', () => showReceipt(Number(btn.dataset.id))));
    tbody.querySelectorAll('.pay-btn').forEach(btn => btn.addEventListener('click', () => markPaid(Number(btn.dataset.id))));
  }

  function fillPatientSelect() {
    document.getElementById('fPatient').innerHTML = data.patients.map(p =>
      `<option value="${p.id}">${HMS.escapeHtml(p.name)} (#${p.id})</option>`
    ).join('');
  }

  function updatePreview() {
    const consult = Number(document.getElementById('fConsult').value) || 0;
    const medicine = Number(document.getElementById('fMedicine').value) || 0;
    const room = Number(document.getElementById('fRoom').value) || 0;
    const test = Number(document.getElementById('fTest').value) || 0;
    const gst = Number(document.getElementById('fGst').value) || 0;
    const sub = consult + medicine + room + test;
    const totalAmt = sub + sub * (gst / 100);
    document.getElementById('billPreview').textContent = HMS.formatCurrency(totalAmt);
  }

  function openModal() {
    formError.classList.remove('show');
    fillPatientSelect();
    document.getElementById('billForm').reset();
    document.getElementById('fGst').value = 18;
    updatePreview();
    modal.classList.add('open');
  }

  function closeModal() {
    modal.classList.remove('open');
  }

  function saveBill() {
    const bill = {
      id: HMS.nextId(data.bills),
      patientId: Number(document.getElementById('fPatient').value),
      consultationFee: Number(document.getElementById('fConsult').value) || 0,
      medicineCharges: Number(document.getElementById('fMedicine').value) || 0,
      roomCharges: Number(document.getElementById('fRoom').value) || 0,
      testCharges: Number(document.getElementById('fTest').value) || 0,
      gst: Number(document.getElementById('fGst').value) || 0,
      date: HMS.todayStr(),
      status: 'PENDING'
    };
    data.bills.push(bill);
    HMS.saveData(data);
    closeModal();
    renderRows();
    showReceipt(bill.id);
  }

  function markPaid(id) {
    data.bills = data.bills.map(b => b.id === id ? { ...b, status: 'PAID' } : b);
    HMS.saveData(data);
    renderRows();
  }

  function showReceipt(id) {
    const b = data.bills.find(b => b.id === id);
    document.getElementById('printBody').innerHTML = `
      <div style="font-family: monospace; font-size: 13px;">
        <p><strong>MediCare Hospital</strong><br>Official Bill Receipt</p>
        <p>Bill ID: ${b.id}<br>Patient: ${HMS.escapeHtml(patientName(b.patientId))}<br>Date: ${b.date}</p>
        <hr>
        <p>
          Consultation Fee: ${HMS.formatCurrency(b.consultationFee)}<br>
          Medicine Charges: ${HMS.formatCurrency(b.medicineCharges)}<br>
          Room Charges: ${HMS.formatCurrency(b.roomCharges)}<br>
          Test Charges: ${HMS.formatCurrency(b.testCharges)}
        </p>
        <hr>
        <p>
          Sub Total: ${HMS.formatCurrency(subTotal(b))}<br>
          GST (${b.gst}%): ${HMS.formatCurrency(gstAmount(b))}<br>
          <strong>Total: ${HMS.formatCurrency(total(b))}</strong>
        </p>
        <p>Status: ${b.status}</p>
      </div>
    `;
    printModal.classList.add('open');
  }

  document.getElementById('addBtn').addEventListener('click', openModal);
  document.getElementById('modalClose').addEventListener('click', closeModal);
  document.getElementById('cancelBtn').addEventListener('click', closeModal);
  document.getElementById('saveBtn').addEventListener('click', saveBill);
  document.getElementById('printClose').addEventListener('click', () => printModal.classList.remove('open'));
  ['fConsult', 'fMedicine', 'fRoom', 'fTest', 'fGst'].forEach(id =>
    document.getElementById(id).addEventListener('input', updatePreview)
  );

  renderRows();
})();
