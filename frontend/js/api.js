const API_BASE_URL = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'
  ? 'http://localhost:8080/api'
  : 'https://student-library-backend-qc8e.onrender.com/api';

/**
 * Core HTTP Fetch Helper with automatic JWT Attachment & Error Handling
 */
async function apiRequest(endpoint, method = 'GET', body = null) {
  const token = localStorage.getItem('jwt_token');
  const headers = {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  };

  const isAuthEndpoint =
    endpoint === '/auth/login' ||
    endpoint === '/auth/register';

  if (token && !isAuthEndpoint) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const config = {
    method,
    headers
  };

  if (body) {
    config.body = JSON.stringify(body);
  }

  try {
    const response = await fetch(`${API_BASE_URL}${endpoint}`, config);

    // Handle Token Expiration or Authorization Failures
    if (response.status === 401 || response.status === 403) {
      if (!endpoint.startsWith('/auth/')) {
        console.warn('Session expired or unauthorized. Redirecting to login...');
        localStorage.clear();
        window.location.href = 'login.html';
        return;
      }
    }

    const data = await response.json().catch(() => null);

    if (!response.ok) {
      const errorMessage =
        data?.message ||
        data?.error ||
        `Request failed with status ${response.status}`;

      throw new Error(errorMessage);
    }

    return data;
  } catch (error) {
    console.error(`API Error [${method} ${endpoint}]:`, error);
    throw error;
  }
}

// Convenience Methods
function apiGet(endpoint) {
  return apiRequest(endpoint, 'GET');
}

function apiPost(endpoint, body) {
  return apiRequest(endpoint, 'POST', body);
}

function apiPut(endpoint, body) {
  return apiRequest(endpoint, 'PUT', body);
}

function apiDelete(endpoint) {
  return apiRequest(endpoint, 'DELETE');
}

// Toast Notification Helper
function showToast(message, type = 'info') {
  let container = document.querySelector('.toast-container');

  if (!container) {
    container = document.createElement('div');
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.innerHTML = `<i class="fa-solid ${
    type === 'success'
      ? 'fa-check-circle'
      : type === 'error'
        ? 'fa-exclamation-circle'
        : 'fa-info-circle'
  }"></i> <span>${message}</span>`;

  container.appendChild(toast);

  setTimeout(() => {
    toast.remove();
  }, 4000);
}