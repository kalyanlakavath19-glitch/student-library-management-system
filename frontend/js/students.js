/**
 * Student Management Module (Admin)
 */
async function renderStudentsPage() {
  const tableBody = document.getElementById('students-table-body');
  if (!tableBody) return;

  try {
    const students = await apiGet('/students');
    renderStudentsTable(students, tableBody);
  } catch (error) {
    tableBody.innerHTML = `<tr><td colspan="7" style="text-align:center; color: var(--danger);">Failed to load students.</td></tr>`;
  }
}

function renderStudentsTable(students, tableBody) {
  if (!students || students.length === 0) {
    tableBody.innerHTML = `<tr><td colspan="7" style="text-align:center; padding: 24px; color: var(--text-muted);">No students registered yet.</td></tr>`;
    return;
  }

  tableBody.innerHTML = students.map(s => `
    <tr>
      <td>#${s.id}</td>
      <td><strong>${s.name}</strong></td>
      <td><span class="badge badge-student">${s.rollNumber}</span></td>
      <td>${s.department} (Year ${s.year})</td>
      <td>${s.email}</td>
      <td>${s.phone}</td>
      <td>
        <div class="table-actions">
          <button class="btn-icon" onclick="openEditStudentModal(${s.id})" title="Edit"><i class="fa-solid fa-pen"></i></button>
          <button class="btn-icon btn-icon-danger" onclick="deleteStudentAction(${s.id})" title="Delete"><i class="fa-solid fa-trash"></i></button>
        </div>
      </td>
    </tr>
  `).join('');
}

async function handleSaveStudent(event) {
  event.preventDefault();
  const studentId = document.getElementById('student-id').value;

  const payload = {
    name: document.getElementById('student-name').value,
    email: document.getElementById('student-email').value,
    rollNumber: document.getElementById('student-roll').value,
    department: document.getElementById('student-dept').value,
    year: parseInt(document.getElementById('student-year').value),
    phone: document.getElementById('student-phone').value
  };

  const password = document.getElementById('student-password').value;
  if (password) payload.password = password;

  try {
    if (studentId) {
      await apiPut(`/students/${studentId}`, payload);
      showToast('Student updated successfully!', 'success');
    } else {
      await apiPost('/students', payload);
      showToast('Student registered successfully!', 'success');
    }
    closeStudentModal();
    renderStudentsPage();
  } catch (error) {
    showToast(error.message || 'Failed to save student', 'error');
  }
}

async function openEditStudentModal(id) {
  try {
    const student = await apiGet(`/students/${id}`);
    document.getElementById('student-modal-title').textContent = 'Edit Student';
    document.getElementById('student-id').value = student.id;
    document.getElementById('student-name').value = student.name;
    document.getElementById('student-email').value = student.email;
    document.getElementById('student-roll').value = student.rollNumber;
    document.getElementById('student-dept').value = student.department;
    document.getElementById('student-year').value = student.year;
    document.getElementById('student-phone').value = student.phone;
    document.getElementById('student-password').value = '';

    document.getElementById('student-modal').classList.add('active');
  } catch (error) {
    showToast('Failed to load student details', 'error');
  }
}

function openAddStudentModal() {
  document.getElementById('student-modal-title').textContent = 'Add New Student';
  document.getElementById('student-form').reset();
  document.getElementById('student-id').value = '';
  document.getElementById('student-modal').classList.add('active');
}

function closeStudentModal() {
  document.getElementById('student-modal').classList.remove('active');
}

async function deleteStudentAction(id) {
  if (!confirm('Are you sure you want to delete this student record?')) return;

  try {
    await apiDelete(`/students/${id}`);
    showToast('Student record deleted', 'success');
    renderStudentsPage();
  } catch (error) {
    showToast(error.message || 'Failed to delete student', 'error');
  }
}
