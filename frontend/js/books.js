/**
 * Book Management Module
 */
let allCategories = [];

async function loadCategoriesDropdown(selectId = 'book-category') {
  try {
    allCategories = await apiGet('/categories');
    const select = document.getElementById(selectId);
    if (!select) return;

    select.innerHTML = '<option value="">Select Category</option>' +
      allCategories.map(c => `<option value="${c.id}">${c.name}</option>`).join('');
  } catch (error) {
    console.error('Failed to load categories', error);
  }
}

async function renderBooksPage(userRole) {
  const container = document.getElementById('books-container');
  if (!container) return;

  try {
    const books = await apiGet('/books');
    renderBooksGrid(books, container, userRole);
  } catch (error) {
    container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: var(--danger);">Failed to load books.</div>`;
  }
}

function renderBooksGrid(books, container, userRole) {
  if (!books || books.length === 0) {
    container.innerHTML = `<div style="grid-column: 1/-1; text-align: center; color: var(--text-muted); padding: 40px;">No books found in the library.</div>`;
    return;
  }

  container.innerHTML = books.map(b => `
    <div class="book-card">
      <div>
        <div class="book-tag">${b.categoryName || 'General'}</div>
        <h3 class="book-title">${b.title}</h3>
        <p class="book-author">by ${b.author}</p>
        <div class="book-meta">
          <span><i class="fa-solid fa-barcode"></i> ISBN: ${b.isbn}</span>
          <span><i class="fa-solid fa-building"></i> ${b.publisher || 'N/A'} (${b.publicationYear || 'N/A'})</span>
        </div>
      </div>
      <div class="book-footer">
        <span class="availability-badge ${b.availableCopies > 0 ? 'avail-green' : 'avail-red'}">
          <i class="fa-solid ${b.availableCopies > 0 ? 'fa-circle-check' : 'fa-circle-xmark'}"></i>
          ${b.availableCopies} / ${b.totalCopies} Available
        </span>
        ${userRole === 'ADMIN' ? `
          <div class="table-actions">
            <button class="btn-icon" onclick="openEditBookModal(${b.id})" title="Edit"><i class="fa-solid fa-pen"></i></button>
            <button class="btn-icon btn-icon-danger" onclick="deleteBookAction(${b.id})" title="Delete"><i class="fa-solid fa-trash"></i></button>
          </div>
        ` : ''}
      </div>
    </div>
  `).join('');
}

async function searchBooksHandler(keyword, userRole) {
  const container = document.getElementById('books-container');
  if (!container) return;

  try {
    const books = await apiGet(`/books/search?keyword=${encodeURIComponent(keyword)}`);
    renderBooksGrid(books, container, userRole);
  } catch (error) {
    showToast('Search failed', 'error');
  }
}

async function handleSaveBook(event) {
  event.preventDefault();
  const bookId = document.getElementById('book-id').value;
  
  const payload = {
    title: document.getElementById('book-title').value,
    author: document.getElementById('book-author').value,
    isbn: document.getElementById('book-isbn').value,
    publisher: document.getElementById('book-publisher').value,
    publicationYear: parseInt(document.getElementById('book-year').value) || null,
    categoryId: parseInt(document.getElementById('book-category').value),
    totalCopies: parseInt(document.getElementById('book-copies').value)
  };

  try {
    if (bookId) {
      await apiPut(`/books/${bookId}`, payload);
      showToast('Book updated successfully!', 'success');
    } else {
      await apiPost('/books', payload);
      showToast('Book created successfully!', 'success');
    }
    closeBookModal();
    const user = getCurrentUser();
    renderBooksPage(user ? user.role : 'STUDENT');
  } catch (error) {
    showToast(error.message || 'Failed to save book', 'error');
  }
}

async function openEditBookModal(id) {
  try {
    const book = await apiGet(`/books/${id}`);
    document.getElementById('book-modal-title').textContent = 'Edit Book';
    document.getElementById('book-id').value = book.id;
    document.getElementById('book-title').value = book.title;
    document.getElementById('book-author').value = book.author;
    document.getElementById('book-isbn').value = book.isbn;
    document.getElementById('book-publisher').value = book.publisher || '';
    document.getElementById('book-year').value = book.publicationYear || '';
    document.getElementById('book-category').value = book.categoryId;
    document.getElementById('book-copies').value = book.totalCopies;

    document.getElementById('book-modal').classList.add('active');
  } catch (error) {
    showToast('Failed to load book details', 'error');
  }
}

function openAddBookModal() {
  document.getElementById('book-modal-title').textContent = 'Add New Book';
  document.getElementById('book-form').reset();
  document.getElementById('book-id').value = '';
  document.getElementById('book-modal').classList.add('active');
}

function closeBookModal() {
  document.getElementById('book-modal').classList.remove('active');
}

async function deleteBookAction(id) {
  if (!confirm('Are you sure you want to delete this book?')) return;

  try {
    await apiDelete(`/books/${id}`);
    showToast('Book deleted successfully', 'success');
    const user = getCurrentUser();
    renderBooksPage(user ? user.role : 'STUDENT');
  } catch (error) {
    showToast(error.message || 'Failed to delete book', 'error');
  }
}
