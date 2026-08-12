/**
 * Dashboard Controller
 */
async function loadAdminDashboard() {
  try {
    const stats = await apiGet('/dashboard/admin/stats');
    
    if (document.getElementById('stat-total-books')) document.getElementById('stat-total-books').textContent = stats.totalBooks;
    if (document.getElementById('stat-total-students')) document.getElementById('stat-total-students').textContent = stats.totalStudents;
    if (document.getElementById('stat-issued-books')) document.getElementById('stat-issued-books').textContent = stats.issuedBooks;
    if (document.getElementById('stat-available-books')) document.getElementById('stat-available-books').textContent = stats.availableBooks;
    if (document.getElementById('stat-overdue-books')) document.getElementById('stat-overdue-books').textContent = stats.overdueBooks;

    loadRecentTransactionsTable();
  } catch (error) {
    showToast('Failed to load dashboard metrics', 'error');
  }
}

async function loadStudentDashboard(studentId) {
  try {
    const stats = await apiGet(`/dashboard/student/stats/${studentId}`);
    
    if (document.getElementById('stat-total-books')) document.getElementById('stat-total-books').textContent = stats.totalBooks;
    if (document.getElementById('stat-issued-books')) document.getElementById('stat-issued-books').textContent = stats.issuedBooks;
    if (document.getElementById('stat-overdue-books')) document.getElementById('stat-overdue-books').textContent = stats.overdueBooks;

    loadStudentTransactionsTable(studentId);
  } catch (error) {
    showToast('Failed to load student dashboard', 'error');
  }
}

async function loadRecentTransactionsTable() {
  const tableBody = document.getElementById('recent-tx-table-body');
  if (!tableBody) return;

  try {
    const transactions = await apiGet('/transactions');
    const recent = transactions.slice(-5).reverse();

    if (recent.length === 0) {
      tableBody.innerHTML = `<tr><td colspan="6" style="text-align:center;">No recent transactions found.</td></tr>`;
      return;
    }

    tableBody.innerHTML = recent.map(tx => `
      <tr>
        <td>#${tx.id}</td>
        <td><strong>${tx.studentName}</strong> (${tx.rollNumber})</td>
        <td>${tx.bookTitle}</td>
        <td>${tx.issueDate}</td>
        <td>${tx.dueDate}</td>
        <td><span class="badge ${tx.status === 'ISSUED' ? 'badge-issued' : 'badge-returned'}">${tx.status}</span></td>
      </tr>
    `).join('');
  } catch (error) {
    tableBody.innerHTML = `<tr><td colspan="6" style="text-align:center; color: var(--danger);">Failed to load transactions.</td></tr>`;
  }
}

async function loadStudentTransactionsTable(studentId) {
  const tableBody = document.getElementById('student-tx-table-body');
  if (!tableBody) return;

  try {
    const transactions = await apiGet(`/transactions/student/${studentId}`);

    if (transactions.length === 0) {
      tableBody.innerHTML = `<tr><td colspan="5" style="text-align:center;">You have no borrowed books.</td></tr>`;
      return;
    }

    tableBody.innerHTML = transactions.map(tx => `
      <tr>
        <td>${tx.bookTitle}</td>
        <td>${tx.isbn}</td>
        <td>${tx.issueDate}</td>
        <td>${tx.dueDate}</td>
        <td><span class="badge ${tx.status === 'ISSUED' ? 'badge-issued' : 'badge-returned'}">${tx.status}</span></td>
      </tr>
    `).join('');
  } catch (error) {
    tableBody.innerHTML = `<tr><td colspan="5" style="text-align:center; color: var(--danger);">Failed to load your borrowing history.</td></tr>`;
  }
}
