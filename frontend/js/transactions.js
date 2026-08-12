/**
 * Transaction Management Module (Issue / Return)
 */
async function loadIssueDropdowns() {
  const studentSelect = document.getElementById('issue-student');
  const bookSelect = document.getElementById('issue-book');
  if (!studentSelect || !bookSelect) return;

  try {
    const students = await apiGet('/students');
    const books = await apiGet('/books');

    studentSelect.innerHTML = '<option value="">Select Student</option>' +
      students.map(s => `<option value="${s.id}">${s.name} (${s.rollNumber})</option>`).join('');

    bookSelect.innerHTML = '<option value="">Select Book</option>' +
      books.filter(b => b.availableCopies > 0).map(b => `<option value="${b.id}">${b.title} [Avail: ${b.availableCopies}]</option>`).join('');
  } catch (error) {
    showToast('Failed to load students/books for issuing', 'error');
  }
}

async function handleIssueBook(event) {
  event.preventDefault();
  const studentId = parseInt(document.getElementById('issue-student').value);
  const bookId = parseInt(document.getElementById('issue-book').value);
  const dueDateVal = document.getElementById('issue-duedate').value;

  if (!studentId || !bookId) {
    showToast('Please select both a student and a book', 'error');
    return;
  }

  const payload = {
    studentId,
    bookId,
    dueDate: dueDateVal || null
  };

  try {
    await apiPost('/transactions/issue', payload);
    showToast('Book issued successfully!', 'success');
    document.getElementById('issue-form').reset();
    renderTransactionsPage();
    loadIssueDropdowns();
  } catch (error) {
    showToast(error.message || 'Failed to issue book', 'error');
  }
}

async function renderTransactionsPage() {
  const tableBody = document.getElementById('transactions-table-body');
  if (!tableBody) return;

  try {
    const transactions = await apiGet('/transactions');
    renderTransactionsTable(transactions, tableBody);
  } catch (error) {
    tableBody.innerHTML = `<tr><td colspan="7" style="text-align:center; color: var(--danger);">Failed to load transactions.</td></tr>`;
  }
}

function renderTransactionsTable(transactions, tableBody) {
  if (!transactions || transactions.length === 0) {
    tableBody.innerHTML = `<tr><td colspan="7" style="text-align:center; padding: 24px; color: var(--text-muted);">No transaction history available.</td></tr>`;
    return;
  }

  tableBody.innerHTML = transactions.map(tx => `
    <tr>
      <td>#${tx.id}</td>
      <td><strong>${tx.studentName}</strong> <br><small class="text-muted">${tx.rollNumber}</small></td>
      <td><strong>${tx.bookTitle}</strong> <br><small class="text-muted">ISBN: ${tx.isbn}</small></td>
      <td>${tx.issueDate}</td>
      <td>${tx.dueDate}</td>
      <td><span class="badge ${tx.status === 'ISSUED' ? 'badge-issued' : 'badge-returned'}">${tx.status}</span></td>
      <td>
        ${tx.status === 'ISSUED' ? `
          <button class="btn btn-sm btn-primary" onclick="returnBookAction(${tx.id})">
            <i class="fa-solid fa-rotate-left"></i> Return
          </button>
        ` : `<span class="text-muted" style="font-size:12px;">Completed</span>`}
      </td>
    </tr>
  `).join('');
}

async function returnBookAction(id) {
  if (!confirm('Confirm return for transaction #' + id + '?')) return;

  try {
    await apiPut(`/transactions/${id}/return`, {});
    showToast('Book returned successfully!', 'success');
    renderTransactionsPage();
    loadIssueDropdowns();
  } catch (error) {
    showToast(error.message || 'Failed to return book', 'error');
  }
}
