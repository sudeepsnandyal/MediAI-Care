/* ====================================================
   MediAI Care - Main Application JavaScript
   ==================================================== */

const API_BASE = 'http://localhost:8080';

/* ── Auth Helpers ── */
const Auth = {
  getToken: () => localStorage.getItem('token'),
  getUser: () => JSON.parse(localStorage.getItem('user') || 'null'),
  getRole: () => localStorage.getItem('role'),
  isLoggedIn: () => !!localStorage.getItem('token'),

  setSession: (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('role', data.role);
    localStorage.setItem('user', JSON.stringify({ id: data.id, name: data.name, email: data.email, role: data.role }));
  },

  clearSession: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('user');
  },

  requireLogin: () => {
    if (!Auth.isLoggedIn()) {
      window.location.href = '../pages/login.html';
      return false;
    }
    return true;
  },

  requireRole: (role) => {
    if (!Auth.isLoggedIn() || Auth.getRole() !== role) {
      window.location.href = '../pages/login.html';
      return false;
    }
    return true;
  }
};

/* ── HTTP Client ── */
const Http = {
  headers: () => {
    const h = { 'Content-Type': 'application/json' };
    const token = Auth.getToken();
    if (token) h['Authorization'] = `Bearer ${token}`;
    return h;
  },

  get: async (url) => {
    const res = await fetch(API_BASE + url, { headers: Http.headers() });
    return res.json();
  },

  post: async (url, body) => {
    const res = await fetch(API_BASE + url, {
      method: 'POST',
      headers: Http.headers(),
      body: JSON.stringify(body)
    });
    return res.json();
  },

  put: async (url, body) => {
    const res = await fetch(API_BASE + url, {
      method: 'PUT',
      headers: Http.headers(),
      body: JSON.stringify(body)
    });
    return res.json();
  },

  delete: async (url) => {
    const res = await fetch(API_BASE + url, { method: 'DELETE', headers: Http.headers() });
    return res.json();
  }
};

/* ── Toast Notifications ── */
const Toast = {
  success: (msg) => Swal.fire({ icon: 'success', title: msg, toast: true, position: 'top-end', showConfirmButton: false, timer: 3000, timerProgressBar: true }),
  error: (msg)   => Swal.fire({ icon: 'error',   title: msg, toast: true, position: 'top-end', showConfirmButton: false, timer: 4000, timerProgressBar: true }),
  warning: (msg) => Swal.fire({ icon: 'warning', title: msg, toast: true, position: 'top-end', showConfirmButton: false, timer: 3500, timerProgressBar: true }),
  info: (msg)    => Swal.fire({ icon: 'info',    title: msg, toast: true, position: 'top-end', showConfirmButton: false, timer: 3000 }),

  confirm: (title, text, confirmText = 'Yes, proceed') => Swal.fire({
    title, text,
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#2563eb',
    cancelButtonColor: '#d1d5db',
    confirmButtonText: confirmText
  })
};

/* ── Loader ── */
const Loader = {
  show: () => {
    let el = document.getElementById('pageLoader');
    if (!el) {
      el = document.createElement('div');
      el.id = 'pageLoader';
      el.className = 'page-loader';
      el.innerHTML = `<div class="spinner"></div><p class="text-muted small">Loading...</p>`;
      document.body.appendChild(el);
    }
    el.style.display = 'flex';
  },
  hide: () => {
    const el = document.getElementById('pageLoader');
    if (el) el.style.display = 'none';
  }
};

/* ── Utility Functions ── */
const Utils = {
  formatDate: (dateStr) => {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  },

  formatDateTime: (dateStr) => {
    if (!dateStr) return '-';
    const d = new Date(dateStr);
    return d.toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  },

  statusBadge: (status) => {
    const map = {
      SCHEDULED: 'badge-scheduled',
      CONFIRMED: 'badge-confirmed',
      COMPLETED: 'badge-completed',
      CANCELLED: 'badge-cancelled',
      NO_SHOW: 'bg-secondary text-white'
    };
    return `<span class="status-badge ${map[status] || 'bg-secondary'}">${status}</span>`;
  },

  starRating: (rating) => {
    const full = Math.floor(rating);
    const half = rating % 1 >= 0.5;
    let stars = '';
    for (let i = 0; i < full; i++) stars += '<i class="fas fa-star text-warning fa-sm"></i>';
    if (half) stars += '<i class="fas fa-star-half-alt text-warning fa-sm"></i>';
    return stars;
  },

  getSpecializationColor: (spec) => {
    const colors = {
      Cardiology: 'danger', Dermatology: 'success', Neurology: 'purple',
      Pediatrics: 'warning', Orthopedic: 'info', Gynecology: 'pink',
      'General Physician': 'primary', Psychiatry: 'teal'
    };
    return colors[spec] || 'primary';
  },

  initDarkMode: () => {
    const dark = localStorage.getItem('darkMode') === 'true';
    if (dark) document.body.classList.add('dark-mode');
  },

  toggleDarkMode: () => {
    document.body.classList.toggle('dark-mode');
    localStorage.setItem('darkMode', document.body.classList.contains('dark-mode'));
  }
};

/* ── Sidebar Active Link ── */
function setActiveSidebarLink() {
  const path = window.location.pathname;
  document.querySelectorAll('.sidebar-link').forEach(link => {
    if (link.getAttribute('href') && path.includes(link.getAttribute('href').replace('../', ''))) {
      link.classList.add('active');
    }
  });
}

/* ── User Info in Dashboard ── */
function loadUserInfo() {
  const user = Auth.getUser();
  if (!user) return;
  const nameEl = document.getElementById('userName');
  const roleEl = document.getElementById('userRole');
  const avatarEl = document.getElementById('userAvatar');
  if (nameEl) nameEl.textContent = user.name;
  if (roleEl) roleEl.textContent = user.role;
  if (avatarEl) avatarEl.textContent = user.name?.charAt(0)?.toUpperCase() || 'U';
}

/* ── Logout ── */
function logout() {
  Toast.confirm('Logout', 'Are you sure you want to logout?', 'Yes, Logout').then(result => {
    if (result.isConfirmed) {
      Auth.clearSession();
      window.location.href = '../pages/login.html';
    }
  });
}

/* ── Mobile Sidebar Toggle ── */
function toggleSidebar() {
  document.querySelector('.sidebar')?.classList.toggle('open');
}

/* ── Init on every page ── */
document.addEventListener('DOMContentLoaded', () => {
  Utils.initDarkMode();
  setActiveSidebarLink();
  loadUserInfo();
});
