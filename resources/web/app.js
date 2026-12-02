const state = {
    user: null,
    patients: [],
    doctors: [],
    appointments: [],
    bills: []
};

function esc(val) {
    return String(val ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[c]));
}

async function api(url, options = {}) {
    const res = await fetch(url, {
        headers: { 'Content-Type': 'application/json' },
        ...options
    });
    const data = await res.json();
    if (!res.ok) {
        throw new Error(data.error || 'Request failed');
    }
    return data;
}

// --- Modal Helpers ---
const modalBackdrop = document.getElementById('modalBackdrop');
const modalTitle = document.getElementById('modalTitle');
const modalBody = document.getElementById('modalBody');

function openModal(title, html) {
    modalTitle.textContent = title;
    modalBody.innerHTML = html;
    modalBackdrop.classList.remove('hidden');
}

function closeModal() {
    modalBackdrop.classList.add('hidden');
    modalBody.innerHTML = '';
}

document.getElementById('modalCloseBtn').addEventListener('click', closeModal);
modalBackdrop.addEventListener('click', (e) => {
    if (e.target === modalBackdrop) closeModal();
});

// --- Auth ---
document.getElementById('demoFillBtn').addEventListener('click', () => {
    document.getElementById('loginUsername').value = 'admin';
    document.getElementById('loginPassword').value = 'admin123';
});

document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const errBox = document.getElementById('loginError');
    errBox.classList.add('hidden');
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value.trim();
    try {
        const res = await api('/api/login', {
            method: 'POST',
            body: JSON.stringify({ username, password })
        });
        state.user = res.user;
        document.getElementById('userBadge').textContent = `👤 ${res.user.fullName} [${res.user.role}]`;
        document.getElementById('loginView').classList.add('hidden');
        document.getElementById('dashboardView').classList.remove('hidden');
        await refreshAll();
    } catch (err) {
        errBox.textContent = err.message;
        errBox.classList.remove('hidden');
    }
});

document.getElementById('logoutBtn').addEventListener('click', () => {
    state.user = null;
    document.getElementById('dashboardView').classList.add('hidden');
    document.getElementById('loginView').classList.remove('hidden');
});

// --- Tabs ---
document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', async () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-panel').forEach(p => p.classList.remove('active'));
        btn.classList.add('active');
        const tab = btn.dataset.tab;
        document.getElementById(`tab-${tab}`).classList.add('active');
        if (tab === 'patients') await loadPatients();
        if (tab === 'doctors') await loadDoctors();
        if (tab === 'appointments') await loadAppointments();
        if (tab === 'billing') await loadBills();
        if (tab === 'reports') await loadDashboardMetrics();
    });
});

async function refreshAll() {
    await Promise.all([loadPatients(), loadDoctors(), loadAppointments(), loadBills(), loadDashboardMetrics()]);
}

// --- Dashboard Metrics ---
async function loadDashboardMetrics() {
    const m = await api('/api/dashboard');
    document.getElementById('dbBadge').textContent = `JDBC: ${(m.dbType || 'sqlite').toUpperCase()}`;
    document.getElementById('kpiPatients').textContent = m.patients;
    document.getElementById('kpiDoctors').textContent = m.doctors;
    document.getElementById('kpiAppointments').textContent = m.scheduledAppointments;
    document.getElementById('kpiRevenue').textContent = `₹ ${Number(m.revenue).toFixed(2)}`;
}

// --- Patients ---
async function loadPatients(q = '') {
    const url = q ? `/api/patients?q=${encodeURIComponent(q)}` : '/api/patients';
    state.patients = await api(url);
    const tbody = document.getElementById('patientsBody');
    tbody.innerHTML = state.patients.map(p => `
        <tr>
            <td>${p.id}</td>
            <td><strong>${esc(p.name)}</strong></td>
            <td>${p.age}</td>
            <td>${esc(p.gender)}</td>
            <td>${esc(p.phone)}</td>
            <td><span class="badge badge-info">${esc(p.bloodGroup)}</span></td>
            <td>${esc(p.address)}</td>
            <td>${esc(p.medicalHistory)}</td>
            <td class="actions-cell">
                <button class="btn btn-outline btn-xs" onclick="editPatient(${p.id})">Edit</button>
                <button class="btn btn-danger btn-xs" onclick="deletePatient(${p.id})">Delete</button>
            </td>
        </tr>
    `).join('');
}

document.getElementById('patientSearchBtn').addEventListener('click', () => {
    loadPatients(document.getElementById('patientSearch').value.trim());
});

document.getElementById('patientSearch').addEventListener('keyup', (e) => {
    if (e.key === 'Enter') loadPatients(e.target.value.trim());
});

document.getElementById('addPatientBtn').addEventListener('click', () => showPatientModal());

window.editPatient = function(id) {
    const p = state.patients.find(x => x.id === id);
    if (p) showPatientModal(p);
};

window.deletePatient = async function(id) {
    if (!confirm(`Delete patient #${id}?`)) return;
    await api(`/api/patients/${id}`, { method: 'DELETE' });
    await refreshAll();
};

function showPatientModal(p = null) {
    const isEdit = !!p;
    openModal(isEdit ? 'Edit Patient' : 'Register New Patient', `
        <form id="patientForm">
            <div class="form-group"><label>Full Name *</label><input id="pName" value="${esc(p?.name || '')}" required></div>
            <div class="form-group"><label>Age *</label><input id="pAge" type="number" min="1" max="130" value="${esc(p?.age || '')}" required></div>
            <div class="form-group"><label>Gender</label>
                <select id="pGender">
                    ${['Male', 'Female', 'Other'].map(g => `<option ${p?.gender === g ? 'selected' : ''}>${g}</option>`).join('')}
                </select>
            </div>
            <div class="form-group"><label>Phone *</label><input id="pPhone" value="${esc(p?.phone || '')}" required></div>
            <div class="form-group"><label>Blood Group</label>
                <select id="pBlood">
                    ${['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-'].map(b => `<option ${p?.bloodGroup === b ? 'selected' : ''}>${b}</option>`).join('')}
                </select>
            </div>
            <div class="form-group"><label>Address</label><input id="pAddress" value="${esc(p?.address || '')}"></div>
            <div class="form-group"><label>Medical History</label><input id="pHistory" value="${esc(p?.medicalHistory || '')}"></div>
            <button type="submit" class="btn btn-primary btn-block">${isEdit ? 'Update Patient' : 'Save Patient'}</button>
        </form>
    `);
    document.getElementById('patientForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const payload = {
            name: document.getElementById('pName').value.trim(),
            age: Number(document.getElementById('pAge').value),
            gender: document.getElementById('pGender').value,
            phone: document.getElementById('pPhone').value.trim(),
            bloodGroup: document.getElementById('pBlood').value,
            address: document.getElementById('pAddress').value.trim(),
            medicalHistory: document.getElementById('pHistory').value.trim()
        };
        if (isEdit) {
            await api(`/api/patients/${p.id}`, { method: 'PUT', body: JSON.stringify(payload) });
        } else {
            await api('/api/patients', { method: 'POST', body: JSON.stringify(payload) });
        }
        closeModal();
        await refreshAll();
    });
}

// --- Doctors ---
async function loadDoctors() {
    state.doctors = await api('/api/doctors');
    const tbody = document.getElementById('doctorsBody');
    tbody.innerHTML = state.doctors.map(d => `
        <tr>
            <td>${d.id}</td>
            <td><strong>${esc(d.name)}</strong></td>
            <td>${esc(d.specialization)}</td>
            <td>${esc(d.qualification)}</td>
            <td>${esc(d.phone)}</td>
            <td>₹ ${Number(d.consultationFee).toFixed(2)}</td>
            <td>${esc(d.availableDays)}</td>
            <td><span class="badge ${d.status === 'AVAILABLE' ? 'badge-ok' : 'badge-err'}">${esc(d.status)}</span></td>
            <td class="actions-cell">
                <button class="btn btn-outline btn-xs" onclick="toggleDoctor(${d.id})">Toggle Status</button>
                <button class="btn btn-danger btn-xs" onclick="deleteDoctor(${d.id})">Delete</button>
            </td>
        </tr>
    `).join('');
}

window.toggleDoctor = async function(id) {
    await api(`/api/doctors/${id}/toggle`, { method: 'PUT' });
    await refreshAll();
};

window.deleteDoctor = async function(id) {
    if (!confirm(`Delete doctor #${id}?`)) return;
    await api(`/api/doctors/${id}`, { method: 'DELETE' });
    await refreshAll();
};

document.getElementById('addDoctorBtn').addEventListener('click', () => {
    openModal('Add New Doctor', `
        <form id="doctorForm">
            <div class="form-group"><label>Doctor Name *</label><input id="dName" value="Dr. " required></div>
            <div class="form-group"><label>Specialization *</label><input id="dSpec" value="General Physician" required></div>
            <div class="form-group"><label>Qualification</label><input id="dQual" value="MBBS, MD"></div>
            <div class="form-group"><label>Phone</label><input id="dPhone"></div>
            <div class="form-group"><label>Email</label><input id="dEmail"></div>
            <div class="form-group"><label>Consultation Fee (₹) *</label><input id="dFee" type="number" value="500" required></div>
            <div class="form-group"><label>Available Days</label><input id="dDays" value="Mon-Sat"></div>
            <button type="submit" class="btn btn-primary btn-block">Register Doctor</button>
        </form>
    `);
    document.getElementById('doctorForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        await api('/api/doctors', {
            method: 'POST',
            body: JSON.stringify({
                name: document.getElementById('dName').value.trim(),
                specialization: document.getElementById('dSpec').value.trim(),
                qualification: document.getElementById('dQual').value.trim(),
                phone: document.getElementById('dPhone').value.trim(),
                email: document.getElementById('dEmail').value.trim(),
                consultationFee: Number(document.getElementById('dFee').value),
                availableDays: document.getElementById('dDays').value.trim(),
                status: 'AVAILABLE'
            })
        });
        closeModal();
        await refreshAll();
    });
});

// --- Appointments ---
async function loadAppointments() {
    const filter = document.getElementById('appointmentFilter').value;
    const url = filter && filter !== 'ALL' ? `/api/appointments?status=${encodeURIComponent(filter)}` : '/api/appointments';
    state.appointments = await api(url);
    const tbody = document.getElementById('appointmentsBody');
    tbody.innerHTML = state.appointments.map(a => {
        const cls = a.status === 'COMPLETED' ? 'badge-ok' : (a.status === 'CANCELLED' ? 'badge-err' : 'badge-info');
        return `
        <tr>
            <td>${a.id}</td>
            <td><strong>${esc(a.patientName)}</strong></td>
            <td>${esc(a.doctorName)}</td>
            <td>${esc(a.doctorSpecialization)}</td>
            <td>${esc(a.appointmentDate)}</td>
            <td>${esc(a.appointmentTime)}</td>
            <td>${esc(a.reason)}</td>
            <td><span class="badge ${cls}">${esc(a.status)}</span></td>
            <td class="actions-cell">
                <button class="btn btn-success btn-xs" onclick="setAppointmentStatus(${a.id}, 'COMPLETED')">Complete</button>
                <button class="btn btn-danger btn-xs" onclick="setAppointmentStatus(${a.id}, 'CANCELLED')">Cancel</button>
            </td>
        </tr>`;
    }).join('');
}

document.getElementById('appointmentFilter').addEventListener('change', loadAppointments);

window.setAppointmentStatus = async function(id, status) {
    await api(`/api/appointments/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) });
    await refreshAll();
};

document.getElementById('bookAppointmentBtn').addEventListener('click', () => {
    const patOpts = state.patients.map(p => `<option value="${p.id}">${esc(p.name)} (${esc(p.phone)})</option>`).join('');
    const docOpts = state.doctors.filter(d => d.status === 'AVAILABLE').map(d => `<option value="${d.id}">${esc(d.name)} - ${esc(d.specialization)}</option>`).join('');
    const today = new Date().toISOString().slice(0, 10);
    const slots = ['09:00 AM','10:00 AM','11:00 AM','02:00 PM','03:00 PM','04:00 PM','05:00 PM'];
    openModal('Book Appointment', `
        <form id="apptForm">
            <div class="form-group"><label>Patient *</label><select id="aPatient">${patOpts}</select></div>
            <div class="form-group"><label>Doctor *</label><select id="aDoctor">${docOpts}</select></div>
            <div class="form-group"><label>Date *</label><input id="aDate" type="date" value="${today}" required></div>
            <div class="form-group"><label>Time Slot *</label><select id="aTime">${slots.map(s => `<option>${s}</option>`).join('')}</select></div>
            <div class="form-group"><label>Reason / Symptoms</label><input id="aReason" value="General Consultation"></div>
            <button type="submit" class="btn btn-primary btn-block">Confirm Booking</button>
        </form>
    `);
    document.getElementById('apptForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        await api('/api/appointments', {
            method: 'POST',
            body: JSON.stringify({
                patientId: Number(document.getElementById('aPatient').value),
                doctorId: Number(document.getElementById('aDoctor').value),
                appointmentDate: document.getElementById('aDate').value,
                appointmentTime: document.getElementById('aTime').value,
                reason: document.getElementById('aReason').value.trim()
            })
        });
        closeModal();
        await refreshAll();
    });
});

// --- Billing ---
async function loadBills() {
    state.bills = await api('/api/bills');
    const tbody = document.getElementById('billsBody');
    tbody.innerHTML = state.bills.map(b => `
        <tr>
            <td>#${b.id}</td>
            <td><strong>${esc(b.patientName)}</strong></td>
            <td>${Number(b.consultationFee).toFixed(2)}</td>
            <td>${Number(b.treatmentCharges).toFixed(2)}</td>
            <td>${Number(b.medicineCharges).toFixed(2)}</td>
            <td>${Number(b.discount).toFixed(2)}</td>
            <td><strong>₹ ${Number(b.totalAmount).toFixed(2)}</strong></td>
            <td>${esc(b.paymentMode)}</td>
            <td><span class="badge ${b.paymentStatus === 'PAID' ? 'badge-ok' : 'badge-warn'}">${esc(b.paymentStatus)}</span></td>
            <td>${esc(b.billDate)}</td>
            <td class="actions-cell">
                <button class="btn btn-outline btn-xs" onclick="viewInvoice(${b.id})">Invoice</button>
                ${b.paymentStatus !== 'PAID' ? `<button class="btn btn-success btn-xs" onclick="markBillPaid(${b.id})">Mark Paid</button>` : ''}
            </td>
        </tr>
    `).join('');
}

window.markBillPaid = async function(id) {
    await api(`/api/bills/${id}/pay`, { method: 'PUT' });
    await refreshAll();
};

window.viewInvoice = function(id) {
    const b = state.bills.find(x => x.id === id);
    if (!b) return;
    const subtotal = Number(b.consultationFee) + Number(b.treatmentCharges) + Number(b.medicineCharges);
    const receipt = `====================================================
             MEDCARE PRO HEALTHCARE
         Official Tax Invoice & Receipt
====================================================
Invoice No:   #INV-${String(b.id).padStart(5, '0')}
Date:         ${b.billDate}
----------------------------------------------------
Patient ID:   ${b.patientId}
Patient Name: ${b.patientName}
----------------------------------------------------
Doctor Consultation Fee:       ₹ ${Number(b.consultationFee).toFixed(2)}
Procedures & Treatment:        ₹ ${Number(b.treatmentCharges).toFixed(2)}
Pharmacy / Medications:        ₹ ${Number(b.medicineCharges).toFixed(2)}
----------------------------------------------------
Subtotal:                      ₹ ${subtotal.toFixed(2)}
Special Discount:              ₹ ${Number(b.discount).toFixed(2)}
====================================================
NET PAYABLE TOTAL:             ₹ ${Number(b.totalAmount).toFixed(2)}
====================================================
Payment Mode:    ${b.paymentMode}
Payment Status:  ${b.paymentStatus}
====================================================`;
    openModal(`Invoice #INV-${String(b.id).padStart(5, '0')}`, `
        <pre class="invoice-pre">${esc(receipt)}</pre>
        <button class="btn btn-primary btn-block" onclick="window.print()">Print Invoice</button>
    `);
};

document.getElementById('createBillBtn').addEventListener('click', () => {
    const patOpts = state.patients.map(p => `<option value="${p.id}">${esc(p.name)}</option>`).join('');
    openModal('Generate Patient Invoice', `
        <form id="billForm">
            <div class="form-group"><label>Patient *</label><select id="bPatient">${patOpts}</select></div>
            <div class="form-group"><label>Consultation Fee (₹)</label><input id="bConsult" type="number" step="0.01" value="500"></div>
            <div class="form-group"><label>Treatment Charges (₹)</label><input id="bTreat" type="number" step="0.01" value="0"></div>
            <div class="form-group"><label>Medicine Charges (₹)</label><input id="bMed" type="number" step="0.01" value="250"></div>
            <div class="form-group"><label>Discount (₹)</label><input id="bDisc" type="number" step="0.01" value="0"></div>
            <div class="form-group"><label>Payment Mode</label><select id="bMode"><option>UPI</option><option>CASH</option><option>CARD</option></select></div>
            <div class="form-group"><label>Payment Status</label><select id="bStatus"><option>PAID</option><option>PENDING</option></select></div>
            <button type="submit" class="btn btn-primary btn-block">Generate &amp; Save Invoice</button>
        </form>
    `);
    document.getElementById('billForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        await api('/api/bills', {
            method: 'POST',
            body: JSON.stringify({
                patientId: Number(document.getElementById('bPatient').value),
                consultationFee: Number(document.getElementById('bConsult').value),
                treatmentCharges: Number(document.getElementById('bTreat').value),
                medicineCharges: Number(document.getElementById('bMed').value),
                discount: Number(document.getElementById('bDisc').value),
                paymentMode: document.getElementById('bMode').value,
                paymentStatus: document.getElementById('bStatus').value
            })
        });
        closeModal();
        await refreshAll();
    });
});

document.getElementById('refreshMetricsBtn').addEventListener('click', loadDashboardMetrics);

// --- CSV Exports ---
function downloadCsv(filename, rows) {
    const csv = rows.map(r => r.map(v => `"${String(v ?? '').replace(/"/g, '""')}"`).join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const a = document.createElement('a');
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    a.click();
}

document.getElementById('exportPatientsBtn').addEventListener('click', () => {
    downloadCsv('patients_report.csv', [
        ['ID', 'Name', 'Age', 'Gender', 'Phone', 'Blood Group', 'Address', 'Medical History'],
        ...state.patients.map(p => [p.id, p.name, p.age, p.gender, p.phone, p.bloodGroup, p.address, p.medicalHistory])
    ]);
});

document.getElementById('exportBillsBtn').addEventListener('click', () => {
    downloadCsv('financial_bills.csv', [
        ['Bill ID', 'Patient Name', 'Consultation', 'Treatment', 'Medicine', 'Discount', 'Total', 'Mode', 'Status', 'Date'],
        ...state.bills.map(b => [b.id, b.patientName, b.consultationFee, b.treatmentCharges, b.medicineCharges, b.discount, b.totalAmount, b.paymentMode, b.paymentStatus, b.billDate])
    ]);
});
