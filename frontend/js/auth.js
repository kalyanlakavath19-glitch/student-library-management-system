/**
 * Auth & User Session Helper Module
 */
function getCurrentUser() {
  const userJson = localStorage.getItem('user_info');
  return userJson ? JSON.parse(userJson) : null;
}

function checkAuth(requiredRole = null) {
  const token = localStorage.getItem('jwt_token');
  const user = getCurrentUser();

  if (!token || !user) {
    window.location.href = '/pages/login.html';
    return null;
  }

  if (requiredRole && user.role !== requiredRole) {
    showToast('Unauthorized access to this page', 'error');
    if (user.role === 'ADMIN') {
      window.location.href = '/pages/admin-dashboard.html';
    } else {
      window.location.href = '/pages/student-dashboard.html';
    }
    return null;
  }

  return user;
}

function updateNavbarUser() {
  const user = getCurrentUser();
  if (!user) return;

  const nameEl = document.querySelector('.user-name');
  const roleEl = document.querySelector('.user-role');
  const avatarEl = document.querySelector('.avatar');

  if (nameEl) nameEl.textContent = user.name;
  if (roleEl) roleEl.textContent = user.role;
  if (avatarEl) avatarEl.textContent = user.name.charAt(0).toUpperCase();
}

async function handleLogin(email, password) {
  try {
    const data = await apiPost('/auth/login', { email, password });
    
    localStorage.setItem('jwt_token', data.token);
    localStorage.setItem('user_info', JSON.stringify({
      id: data.id,
      name: data.name,
      email: data.email,
      role: data.role,
      studentId: data.studentId
    }));

    showToast('Login successful!', 'success');

    setTimeout(() => {
      if (data.role === 'ADMIN') {
        window.location.href = '/pages/admin-dashboard.html';
      } else {
        window.location.href = '/pages/student-dashboard.html';
      }
    }, 800);
  } catch (error) {
    showToast(error.message || 'Invalid email or password', 'error');
  }
}

async function handleRegister(formData) {
  try {
    await apiPost('/auth/register', formData);
    showToast('Registration successful! Please log in.', 'success');
    setTimeout(() => {
      window.location.href = '/pages/login.html';
    }, 1200);
  } catch (error) {
    showToast(error.message || 'Registration failed', 'error');
  }
}

function handleLogout() {
  localStorage.clear();
  showToast('Logged out successfully', 'info');
  setTimeout(() => {
    window.location.href = '/pages/login.html';
  }, 500);
}
