/* ==========================================================================
   app.js - shared helpers used across every page:
   - session (login) handling
   - sidebar / topbar rendering
   - a small localStorage-backed demo data store standing in for the
     Java + MySQL backend, so the UI is fully clickable out of the box.
     Wire fetch() calls to a real API/servlet layer to connect it to the
     Core Java backend described in the README.
   ========================================================================== */

const HMS = (function () {

  const SESSION_KEY = 'hms_session';
  const DATA_KEY = 'hms_data';

  // ---------------------------------------------------------------- SESSION
  function setSession(session) {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  }

  function getSession() {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  }

  function clearSession() {
    localStorage.removeItem(SESSION_KEY);
  }

  /** Call at the top of every protected page. Redirects to login if not signed in. */
  function guard() {
    if (!getSession()) {
      window.location.href = 'login.html';
    }
  }

  function logout() {
    clearSession();
    window.location.href = 'login.html';
  }

  // ------------------------------------------------------------ DEMO STORE
  function seedData() {
    return {
      patients: [
        { id: 101, name: 'Ramesh Gupta', age: 55, gender: 'Male', bloodGroup: 'B+', phone: '9998887771', address: 'Pune, MH', disease: 'Hypertension', doctorId: 1 },
        { id: 102, name: 'Sunita Rao', age: 30, gender: 'Female', bloodGroup: 'O+', phone: '9998887772', address: 'Mumbai, MH', disease: 'Fever', doctorId: 2 },
        { id: 103, name: 'Arjun Singh', age: 42, gender: 'Male', bloodGroup: 'A+', phone: '9998887773', address: 'Nagpur, MH', disease: 'Fracture', doctorId: 3 }
      ],
      doctors: [
        { id: 1, name: 'Dr. Rajesh Verma', specialization: 'Cardiology', experience: 15, fee: 800, availableTime: '09:00 AM - 01:00 PM', contact: '9876543210' },
        { id: 2, name: 'Dr. Priya Nair', specialization: 'Pediatrics', experience: 10, fee: 600, availableTime: '10:00 AM - 02:00 PM', contact: '9876543211' },
        { id: 3, name: 'Dr. Sameer Khan', specialization: 'Orthopedics', experience: 20, fee: 900, availableTime: '11:00 AM - 03:00 PM', contact: '9876543212' }
      ],
      appointments: [
        { id: 1001, patientId: 101, doctorId: 1, date: todayStr(), time: '10:00', status: 'SCHEDULED' },
        { id: 1002, patientId: 102, doctorId: 2, date: todayStr(), time: '11:00', status: 'SCHEDULED' }
      ],
      medicines: [
        { id: 1, name: 'Paracetamol 500mg', company: 'Cipla', price: 20.0, quantity: 150, expiry: '2027-12-31' },
        { id: 2, name: 'Amoxicillin 250mg', company: 'Sun Pharma', price: 45.5, quantity: 8, expiry: '2026-11-30' },
        { id: 3, name: 'Ibuprofen 400mg', company: 'GSK', price: 30.0, quantity: 5, expiry: '2026-09-15' }
      ],
      bills: [
        { id: 5001, patientId: 101, consultationFee: 800, medicineCharges: 150, roomCharges: 0, testCharges: 500, gst: 18, date: todayStr(), status: 'PENDING' },
        { id: 5002, patientId: 102, consultationFee: 600, medicineCharges: 90, roomCharges: 0, testCharges: 0, gst: 18, date: todayStr(), status: 'PAID' }
      ]
    };
  }

  function todayStr() {
    return new Date().toISOString().split('T')[0];
  }

  function getData() {
    let raw = localStorage.getItem(DATA_KEY);
    if (!raw) {
      const seeded = seedData();
      localStorage.setItem(DATA_KEY, JSON.stringify(seeded));
      return seeded;
    }
    return JSON.parse(raw);
  }

  function saveData(data) {
    localStorage.setItem(DATA_KEY, JSON.stringify(data));
  }

  function resetDemoData() {
    localStorage.setItem(DATA_KEY, JSON.stringify(seedData()));
  }

  function nextId(list) {
    return list.length ? Math.max(...list.map(i => i.id)) + 1 : 1;
  }

  // ------------------------------------------------------------------ UI
  const NAV_ITEMS = [
    { href: 'dashboard.html', icon: '&#9635;', label: 'Dashboard' },
    { href: 'patients.html', icon: '&#128100;', label: 'Patients' },
    { href: 'doctors.html', icon: '&#127973;', label: 'Doctors' },
    { href: 'appointments.html', icon: '&#128197;', label: 'Appointments' },
    { href: 'medicines.html', icon: '&#128138;', label: 'Medicines' },
    { href: 'billing.html', icon: '&#128179;', label: 'Billing' },
    { href: 'reports.html', icon: '&#128202;', label: 'Reports' }
  ];

  function renderShell(activeHref, pageTitle) {
    const session = getSession();
    const initials = session ? session.username.slice(0, 2).toUpperCase() : 'HM';

    const navHtml = NAV_ITEMS.map(item => `
      <li><a href="${item.href}" class="${item.href === activeHref ? 'active' : ''}">
        <span class="icon">${item.icon}</span> ${item.label}
      </a></li>
    `).join('');

    document.body.insertAdjacentHTML('afterbegin', `
      <div class="app-shell">
        <aside class="sidebar" id="sidebar">
          <div class="brand">
            <div class="logo-circle">H</div>
            <strong>MediCare HMS</strong>
          </div>
          <ul class="nav-menu">${navHtml}</ul>
          <div class="sidebar-footer">
            <a href="#" class="logout-link" id="logoutLink">&#8630; Logout</a>
          </div>
        </aside>
        <div class="main-area">
          <header class="topbar">
            <div style="display:flex;align-items:center;gap:12px;">
              <button class="menu-toggle" id="menuToggle">&#9776;</button>
              <h2>${pageTitle}</h2>
            </div>
            <div class="user-chip">
              <div class="avatar">${initials}</div>
              <span>${session ? session.username + ' &middot; ' + session.role : ''}</span>
            </div>
          </header>
          <main class="content" id="pageContent"></main>
        </div>
      </div>
    `);

    document.getElementById('logoutLink').addEventListener('click', (e) => {
      e.preventDefault();
      logout();
    });
    document.getElementById('menuToggle').addEventListener('click', () => {
      document.getElementById('sidebar').classList.toggle('open');
    });
  }

  function formatCurrency(value) {
    return '₹' + Number(value).toFixed(2);
  }

  function escapeHtml(str) {
    const div = document.createElement('div');
    div.innerText = str == null ? '' : str;
    return div.innerHTML;
  }

  return {
    setSession, getSession, clearSession, guard, logout,
    getData, saveData, resetDemoData, nextId,
    renderShell, formatCurrency, escapeHtml, todayStr
  };
})();
