/* =====================================================
   App.js — Single Page Application Router & UI Logic
   ===================================================== */

// ─── Toast System ────────────────────────────────
function showToast(message, type = 'info') {
  let container = document.querySelector('.toast-container');
  if (!container) {
    container = document.createElement('div');
    container.className = 'toast-container';
    document.body.appendChild(container);
  }
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  const icons = { success: 'fa-check-circle', error: 'fa-exclamation-circle', info: 'fa-info-circle' };
  toast.innerHTML = `<i class="fas ${icons[type] || icons.info}"></i><span>${message}</span>`;
  container.appendChild(toast);
  requestAnimationFrame(() => toast.classList.add('show'));
  setTimeout(() => {
    toast.classList.remove('show');
    setTimeout(() => toast.remove(), 300);
  }, 3500);
}

// ─── Router ──────────────────────────────────────
const routes = {
  '/':            renderLanding,
  '/login':       renderLogin,
  '/register':    renderRegister,
  '/dashboard':   renderDashboard,
  '/doctors':     renderDoctors,
  '/book':        renderBooking,
  '/appointments':renderAppointments,
  '/profile':     renderProfile,
  '/messages':    renderMessages,
  '/admin':       renderAdmin,
};

function navigate(hash) {
  window.location.hash = hash;
}

function router() {
  const hash = window.location.hash.slice(1) || '/';
  const [path, query] = hash.split('?');
  const params = new URLSearchParams(query || '');
  const render = routes[path];

  if (!render) { routes['/'](); return; }

  // Auth guard
  const publicPages = ['/', '/login', '/register'];
  if (!publicPages.includes(path) && !ApiClient.isLoggedIn()) {
    navigate('#/login');
    return;
  }

  render(params);
  updateNavbar();
}

window.addEventListener('hashchange', router);
window.addEventListener('DOMContentLoaded', () => {
  router();
  window.addEventListener('scroll', () => {
    const navbar = document.querySelector('.navbar');
    if (navbar) navbar.classList.toggle('scrolled', window.scrollY > 50);
  });
});

// ─── Update Navbar ───────────────────────────────
function updateNavbar() {
  const navbar = document.getElementById('main-navbar');
  if (!navbar) return;

  const user = ApiClient.getUser();
  const type = ApiClient.getUserType();

  if (user) {
    navbar.querySelector('.nav-auth').innerHTML = `
      <span style="color:var(--text-secondary);font-size:0.85rem">
        <i class="fas fa-user-circle" style="color:var(--primary-light)"></i> ${user.name}
        <span class="badge badge-info" style="margin-left:4px">${type}</span>
      </span>
      <a href="#/dashboard" class="btn btn-sm btn-outline"><i class="fas fa-th-large"></i> Dashboard</a>
      <a href="#" onclick="ApiClient.logout();return false;" class="btn btn-sm btn-danger"><i class="fas fa-sign-out-alt"></i></a>
    `;
  } else {
    navbar.querySelector('.nav-auth').innerHTML = `
      <a href="#/login" class="btn btn-sm btn-outline">Đăng nhập</a>
      <a href="#/register" class="btn btn-sm btn-primary">Đăng ký</a>
    `;
  }
}

// ─── Get App Container ───────────────────────────
function getApp() {
  return document.getElementById('app');
}

// ═══════════════════════════════════════════════════
//  PAGE RENDERS
// ═══════════════════════════════════════════════════

// ─── Landing Page ────────────────────────────────
function renderLanding() {
  getApp().innerHTML = `
    <section class="fullscreen-section" id="hero">
      <img src="assets/images/hero-bg.png" alt="Healthcare" class="bg-image">
      <div class="bg-overlay"></div>
      <div class="content" style="text-align:center">
        <div class="animate-fade-up">
          <p style="color:var(--primary-light);font-weight:600;font-size:0.95rem;letter-spacing:0.1em;text-transform:uppercase;margin-bottom:1rem">
            <i class="fas fa-heartbeat"></i> Hệ thống đặt lịch khám bệnh
          </p>
          <h1 style="font-family:'Playfair Display',serif;font-size:clamp(2.5rem,5vw,4.5rem);font-weight:700;line-height:1.15;margin-bottom:1.5rem">
            Chăm sóc sức khỏe<br>
            <span style="background:linear-gradient(135deg,var(--primary-light),var(--accent));-webkit-background-clip:text;-webkit-text-fill-color:transparent;background-clip:text">
              thông minh hơn
            </span>
          </h1>
          <p style="font-size:1.15rem;color:var(--text-secondary);max-width:600px;margin:0 auto 2.5rem">
            Đặt lịch khám với bác sĩ chuyên khoa hàng đầu, quản lý hồ sơ sức khỏe và nhắn tin tư vấn — tất cả trong một nền tảng duy nhất.
          </p>
          <div style="display:flex;gap:1rem;justify-content:center;flex-wrap:wrap">
            <a href="#/register" class="btn btn-lg btn-primary">
              <i class="fas fa-user-plus"></i> Đăng ký ngay
            </a>
            <a href="#/login" class="btn btn-lg btn-outline">
              <i class="fas fa-sign-in-alt"></i> Đăng nhập
            </a>
          </div>
        </div>

        <div class="stats-grid" style="margin-top:5rem;max-width:800px;margin-left:auto;margin-right:auto">
          <div class="glass-card" style="text-align:center;padding:1.5rem;animation:fadeInUp 0.6s ease-out 0.2s both">
            <div style="font-size:2.2rem;font-weight:800;color:var(--primary-light)">500+</div>
            <div style="color:var(--text-muted);font-size:0.85rem;margin-top:0.3rem">Bác sĩ chuyên khoa</div>
          </div>
          <div class="glass-card" style="text-align:center;padding:1.5rem;animation:fadeInUp 0.6s ease-out 0.4s both">
            <div style="font-size:2.2rem;font-weight:800;color:var(--accent)">10K+</div>
            <div style="color:var(--text-muted);font-size:0.85rem;margin-top:0.3rem">Lượt đặt khám</div>
          </div>
          <div class="glass-card" style="text-align:center;padding:1.5rem;animation:fadeInUp 0.6s ease-out 0.6s both">
            <div style="font-size:2.2rem;font-weight:800;color:var(--accent-warm)">4.9★</div>
            <div style="color:var(--text-muted);font-size:0.85rem;margin-top:0.3rem">Đánh giá trung bình</div>
          </div>
        </div>
      </div>
    </section>
  `;
}

// ─── Login Page ──────────────────────────────────
function renderLogin() {
  getApp().innerHTML = `
    <section class="fullscreen-section">
      <img src="assets/images/auth-bg.png" alt="" class="bg-image">
      <div class="bg-overlay"></div>
      <div class="content" style="display:flex;justify-content:center">
        <div class="glass-card animate-fade-up" style="width:100%;max-width:440px;padding:2.5rem">
          <div style="text-align:center;margin-bottom:2rem">
            <div style="width:60px;height:60px;border-radius:50%;background:linear-gradient(135deg,var(--primary),var(--secondary));display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;font-size:1.5rem">
              <i class="fas fa-user-lock" style="color:white"></i>
            </div>
            <h2 style="font-size:1.6rem;font-weight:700">Đăng nhập</h2>
            <p style="color:var(--text-muted);font-size:0.9rem;margin-top:0.3rem">Chào mừng bạn trở lại</p>
          </div>

          <div style="display:flex;gap:0;margin-bottom:1.5rem;background:var(--bg-card);border-radius:var(--radius-sm);padding:3px;border:1px solid var(--border)">
            <button id="tab-patient" class="btn btn-sm btn-primary" style="flex:1;border-radius:6px" onclick="switchLoginTab('patient')">
              <i class="fas fa-user"></i> Bệnh nhân
            </button>
            <button id="tab-doctor" class="btn btn-sm btn-outline" style="flex:1;border:none;border-radius:6px" onclick="switchLoginTab('doctor')">
              <i class="fas fa-user-md"></i> Bác sĩ
            </button>
          </div>

          <form id="login-form" onsubmit="handleLogin(event)">
            <input type="hidden" id="login-type" value="patient">
            <div class="form-group">
              <label><i class="fas fa-phone"></i> Số điện thoại</label>
              <input type="text" class="form-control" id="login-mobile" placeholder="Nhập số điện thoại" required>
            </div>
            <div class="form-group">
              <label><i class="fas fa-lock"></i> Mật khẩu</label>
              <input type="password" class="form-control" id="login-password" placeholder="Nhập mật khẩu" required>
            </div>
            <button type="submit" class="btn btn-primary btn-lg" id="login-btn" style="width:100%;margin-top:0.5rem">
              <i class="fas fa-sign-in-alt"></i> Đăng nhập
            </button>
          </form>

          <p style="text-align:center;margin-top:1.5rem;font-size:0.9rem;color:var(--text-muted)">
            Chưa có tài khoản? <a href="#/register">Đăng ký ngay</a>
          </p>
        </div>
      </div>
    </section>
  `;
}

function switchLoginTab(type) {
  document.getElementById('login-type').value = type;
  const patientBtn = document.getElementById('tab-patient');
  const doctorBtn = document.getElementById('tab-doctor');
  if (type === 'patient') {
    patientBtn.className = 'btn btn-sm btn-primary';
    patientBtn.style.cssText = 'flex:1;border-radius:6px';
    doctorBtn.className = 'btn btn-sm btn-outline';
    doctorBtn.style.cssText = 'flex:1;border:none;border-radius:6px';
  } else {
    doctorBtn.className = 'btn btn-sm btn-primary';
    doctorBtn.style.cssText = 'flex:1;border-radius:6px';
    patientBtn.className = 'btn btn-sm btn-outline';
    patientBtn.style.cssText = 'flex:1;border:none;border-radius:6px';
  }
}

async function handleLogin(e) {
  e.preventDefault();
  const btn = document.getElementById('login-btn');
  const mobile = document.getElementById('login-mobile').value;
  const password = document.getElementById('login-password').value;
  const type = document.getElementById('login-type').value;

  btn.disabled = true;
  btn.innerHTML = '<span class="loader"></span> Đang đăng nhập...';

  try {
    if (type === 'patient') {
      await ApiClient.patientLogin(mobile, password);
    } else {
      await ApiClient.doctorLogin(mobile, password);
    }
    showToast('Đăng nhập thành công!', 'success');
    navigate('#/dashboard');
  } catch (err) {
    showToast(err.message, 'error');
    btn.disabled = false;
    btn.innerHTML = '<i class="fas fa-sign-in-alt"></i> Đăng nhập';
  }
}

// ─── Register Page ───────────────────────────────
function renderRegister() {
  getApp().innerHTML = `
    <section class="fullscreen-section">
      <img src="assets/images/auth-bg.png" alt="" class="bg-image">
      <div class="bg-overlay"></div>
      <div class="content" style="display:flex;justify-content:center">
        <div class="glass-card animate-fade-up" style="width:100%;max-width:440px;padding:2.5rem">
          <div style="text-align:center;margin-bottom:2rem">
            <div style="width:60px;height:60px;border-radius:50%;background:linear-gradient(135deg,var(--accent),#059669);display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;font-size:1.5rem">
              <i class="fas fa-user-plus" style="color:white"></i>
            </div>
            <h2 style="font-size:1.6rem;font-weight:700">Tạo tài khoản</h2>
            <p style="color:var(--text-muted);font-size:0.9rem;margin-top:0.3rem">Đăng ký để đặt lịch khám</p>
          </div>
          <form id="register-form" onsubmit="handleRegister(event)">
            <div class="form-group">
              <label><i class="fas fa-user"></i> Họ và tên</label>
              <input type="text" class="form-control" id="reg-name" placeholder="Nguyễn Văn A" required>
            </div>
            <div class="form-group">
              <label><i class="fas fa-phone"></i> Số điện thoại</label>
              <input type="text" class="form-control" id="reg-mobile" placeholder="0123456789" required>
            </div>
            <div class="form-group">
              <label><i class="fas fa-envelope"></i> Email</label>
              <input type="email" class="form-control" id="reg-email" placeholder="email@example.com" required>
            </div>
            <div class="form-group">
              <label><i class="fas fa-lock"></i> Mật khẩu</label>
              <input type="password" class="form-control" id="reg-password" placeholder="Tối thiểu 4 ký tự" required minlength="4">
            </div>
            <button type="submit" class="btn btn-accent btn-lg" id="register-btn" style="width:100%;margin-top:0.5rem">
              <i class="fas fa-user-plus"></i> Đăng ký
            </button>
          </form>
          <p style="text-align:center;margin-top:1.5rem;font-size:0.9rem;color:var(--text-muted)">
            Đã có tài khoản? <a href="#/login">Đăng nhập</a>
          </p>
        </div>
      </div>
    </section>
  `;
}

async function handleRegister(e) {
  e.preventDefault();
  const btn = document.getElementById('register-btn');
  btn.disabled = true;
  btn.innerHTML = '<span class="loader"></span> Đang đăng ký...';

  try {
    await ApiClient.patientRegister({
      name: document.getElementById('reg-name').value,
      mobileNo: document.getElementById('reg-mobile').value,
      email: document.getElementById('reg-email').value,
      password: document.getElementById('reg-password').value
    });
    showToast('Đăng ký thành công! Vui lòng đăng nhập.', 'success');
    navigate('#/login');
  } catch (err) {
    showToast(err.message, 'error');
    btn.disabled = false;
    btn.innerHTML = '<i class="fas fa-user-plus"></i> Đăng ký';
  }
}

// ─── Dashboard Layout ────────────────────────────
function dashboardLayout(activeMenu, content) {
  const type = ApiClient.getUserType();
  const user = ApiClient.getUser();
  const isAdmin = type === 'admin';
  const isDoctor = type === 'doctor';

  const menus = isDoctor ? `
    <a class="menu-item ${activeMenu==='dashboard'?'active':''}" href="#/dashboard"><i class="fas fa-th-large"></i> Tổng quan</a>
    <a class="menu-item ${activeMenu==='appointments'?'active':''}" href="#/appointments"><i class="fas fa-calendar-check"></i> Lịch hẹn</a>
    <a class="menu-item ${activeMenu==='messages'?'active':''}" href="#/messages"><i class="fas fa-comments"></i> Nhắn tin</a>
    <a class="menu-item ${activeMenu==='profile'?'active':''}" href="#/profile"><i class="fas fa-user-cog"></i> Hồ sơ</a>
  ` : `
    <a class="menu-item ${activeMenu==='dashboard'?'active':''}" href="#/dashboard"><i class="fas fa-th-large"></i> Tổng quan</a>
    <a class="menu-item ${activeMenu==='doctors'?'active':''}" href="#/doctors"><i class="fas fa-user-md"></i> Bác sĩ</a>
    <a class="menu-item ${activeMenu==='appointments'?'active':''}" href="#/appointments"><i class="fas fa-calendar-check"></i> Lịch hẹn</a>
    <a class="menu-item ${activeMenu==='messages'?'active':''}" href="#/messages"><i class="fas fa-comments"></i> Nhắn tin</a>
    <a class="menu-item ${activeMenu==='profile'?'active':''}" href="#/profile"><i class="fas fa-user-cog"></i> Hồ sơ</a>
    ${isAdmin ? '<div style="border-top:1px solid var(--border);margin:0.75rem 0"></div><a class="menu-item '+((activeMenu==='admin')?'active':'')+'" href="#/admin"><i class="fas fa-shield-alt"></i> Quản trị</a>' : ''}
  `;

  return `
    <div class="page-layout">
      <aside class="sidebar">
        <div style="padding:0.5rem;margin-bottom:1rem">
          <div style="display:flex;align-items:center;gap:0.75rem;padding:0.75rem;background:var(--bg-card);border-radius:var(--radius-md);border:1px solid var(--border)">
            <div style="width:40px;height:40px;border-radius:50%;background:linear-gradient(135deg,var(--primary),var(--secondary));display:flex;align-items:center;justify-content:center;font-weight:700;color:white;font-size:1rem">
              ${(user?.name || 'U').charAt(0).toUpperCase()}
            </div>
            <div>
              <div style="font-weight:600;font-size:0.9rem">${user?.name || 'User'}</div>
              <div style="font-size:0.75rem;color:var(--text-muted)">${type || 'patient'}</div>
            </div>
          </div>
        </div>
        ${menus}
        <div style="border-top:1px solid var(--border);margin:0.75rem 0"></div>
        <a class="menu-item" href="#" onclick="ApiClient.logout();return false;" style="color:#ef4444">
          <i class="fas fa-sign-out-alt"></i> Đăng xuất
        </a>
      </aside>
      <main class="main-content animate-fade">
        ${content}
      </main>
    </div>
  `;
}

// ─── Dashboard ───────────────────────────────────
async function renderDashboard() {
  const type = ApiClient.getUserType();
  const user = ApiClient.getUser();

  getApp().innerHTML = dashboardLayout('dashboard', `
    <div class="page-header">
      <h1>Xin chào, ${user?.name || 'bạn'}! 👋</h1>
      <p>Chào mừng bạn đến với hệ thống đặt lịch khám bệnh</p>
    </div>
    <div class="stats-grid" id="stats-area">
      <div class="stat-card skeleton" style="height:80px"></div>
      <div class="stat-card skeleton" style="height:80px"></div>
      <div class="stat-card skeleton" style="height:80px"></div>
    </div>
    <div id="recent-section"></div>
  `);

  try {
    if (type === 'doctor') {
      const upcoming = await ApiClient.getDoctorUpcoming().catch(()=>[]);
      const past = await ApiClient.getDoctorPast().catch(()=>[]);
      const all = [...(Array.isArray(upcoming) ? upcoming : [upcoming].filter(Boolean)),
                   ...(Array.isArray(past) ? past : [past].filter(Boolean))];

      document.getElementById('stats-area').innerHTML = `
        <div class="stat-card"><div class="stat-icon blue"><i class="fas fa-calendar-alt"></i></div><div><div class="stat-value">${Array.isArray(upcoming)?upcoming.length:0}</div><div class="stat-label">Lịch hẹn sắp tới</div></div></div>
        <div class="stat-card"><div class="stat-icon green"><i class="fas fa-clipboard-check"></i></div><div><div class="stat-value">${Array.isArray(past)?past.length:0}</div><div class="stat-label">Đã hoàn thành</div></div></div>
        <div class="stat-card"><div class="stat-icon purple"><i class="fas fa-star"></i></div><div><div class="stat-value">${all.length}</div><div class="stat-label">Tổng lịch hẹn</div></div></div>
      `;
    } else {
      const appointments = await ApiClient.getMyAppointments().catch(()=>[]);
      const apptArr = Array.isArray(appointments) ? appointments : [appointments].filter(Boolean);
      const doctors = await ApiClient.getValidDoctors().catch(()=>[]);
      const docArr = Array.isArray(doctors) ? doctors : [doctors].filter(Boolean);

      document.getElementById('stats-area').innerHTML = `
        <div class="stat-card"><div class="stat-icon blue"><i class="fas fa-calendar-check"></i></div><div><div class="stat-value">${apptArr.length}</div><div class="stat-label">Lịch hẹn của tôi</div></div></div>
        <div class="stat-card"><div class="stat-icon green"><i class="fas fa-user-md"></i></div><div><div class="stat-value">${docArr.length}</div><div class="stat-label">Bác sĩ sẵn sàng</div></div></div>
        <div class="stat-card"><div class="stat-icon amber"><i class="fas fa-heart"></i></div><div><div class="stat-value">24/7</div><div class="stat-label">Luôn sẵn sàng</div></div></div>
      `;

      if (docArr.length > 0) {
        document.getElementById('recent-section').innerHTML = `
          <div class="page-header" style="margin-top:1rem"><h2 style="font-size:1.3rem;font-weight:700">Bác sĩ nổi bật</h2></div>
          <div class="doctor-grid">${docArr.slice(0,3).map(d => doctorCardHtml(d)).join('')}</div>
        `;
      }
    }
  } catch (err) {
    document.getElementById('stats-area').innerHTML = `<p style="color:var(--text-muted)">Không thể tải dữ liệu: ${err.message}</p>`;
  }
}

function doctorCardHtml(d) {
  return `
    <div class="doctor-card">
      <div class="doctor-header">
        <img src="assets/images/doctor-default.png" class="doctor-avatar" alt="${d.name}">
        <div>
          <div class="doctor-name">${d.name}</div>
          <div class="doctor-specialty">${d.specialty || 'Đa khoa'}</div>
        </div>
      </div>
      <div class="doctor-body">
        <div class="doctor-info"><i class="fas fa-map-marker-alt"></i> ${d.location || 'N/A'}</div>
        <div class="doctor-info"><i class="fas fa-graduation-cap"></i> ${d.education || 'N/A'}</div>
        <div class="doctor-info"><i class="fas fa-briefcase-medical"></i> ${d.experience || 'N/A'}</div>
        <div class="doctor-info"><i class="fas fa-clock"></i> ${d.appointmentFromTime || 9}:00 - ${d.appointmentToTime || 17}:00</div>
      </div>
      <div class="doctor-footer">
        <a href="#/book?doctorId=${d.doctorId}" class="btn btn-primary btn-sm" style="flex:1"><i class="fas fa-calendar-plus"></i> Đặt lịch</a>
        <button class="btn btn-outline btn-sm" onclick="viewDoctorDetail(${d.doctorId})"><i class="fas fa-info-circle"></i></button>
      </div>
    </div>
  `;
}

// ─── Doctors Page ────────────────────────────────
let allAvailableDoctors = []; // Lưu danh sách bác sĩ đầy đủ để trích xuất specialty

async function renderDoctors() {
  getApp().innerHTML = dashboardLayout('doctors', `
    <div class="page-header">
      <h1>Danh sách bác sĩ</h1>
      <p>Chọn bác sĩ phù hợp và đặt lịch khám</p>
    </div>
    
    <div class="glass-card animate-fade-up" style="padding:1.5rem;margin-bottom:2rem;display:flex;gap:1rem;flex-wrap:wrap;align-items:end">
      <div class="form-group" style="flex:2;margin:0;min-width:200px">
        <label><i class="fas fa-search" style="color:var(--primary-light)"></i> Tìm kiếm bác sĩ</label>
        <input type="text" class="form-control" id="search-name" placeholder="Nhập tên bác sĩ..." onkeydown="if(event.key==='Enter')filterDoctors()">
      </div>
      <div class="form-group" style="flex:1;margin:0;min-width:150px">
        <label><i class="fas fa-stethoscope" style="color:var(--accent)"></i> Chuyên khoa</label>
        <select class="form-control" id="search-specialty" onchange="filterDoctors()">
          <option value="">Tất cả chuyên khoa</option>
        </select>
      </div>
      <button class="btn btn-primary" onclick="filterDoctors()" style="height:42px"><i class="fas fa-search"></i> Tìm</button>
      <button class="btn btn-outline" onclick="resetDoctorSearch()" style="height:42px"><i class="fas fa-undo"></i> Reset</button>
    </div>

    <div class="doctor-grid" id="doctors-grid">
      <div class="skeleton" style="height:280px"></div>
      <div class="skeleton" style="height:280px"></div>
      <div class="skeleton" style="height:280px"></div>
    </div>
  `);

  try {
    const doctors = await ApiClient.getValidDoctors();
    allAvailableDoctors = Array.isArray(doctors) ? doctors : [doctors].filter(Boolean);
    
    // Đổ danh sách chuyên khoa vào select
    const specialties = [...new Set(allAvailableDoctors.map(d => d.specialty).filter(Boolean))];
    const select = document.getElementById('search-specialty');
    if (select) {
      specialties.forEach(spec => {
        const opt = document.createElement('option');
        opt.value = spec;
        opt.textContent = spec;
        select.appendChild(opt);
      });
    }

    displayDoctors(allAvailableDoctors);
  } catch (err) {
    document.getElementById('doctors-grid').innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

function displayDoctors(arr) {
  const grid = document.getElementById('doctors-grid');
  if (!grid) return;
  if (arr.length === 0) {
    grid.innerHTML = `
      <div style="grid-column:1/-1;text-align:center;padding:3rem;color:var(--text-muted)">
        <i class="fas fa-user-md" style="font-size:3rem;margin-bottom:1rem;display:block;opacity:0.3"></i>
        Không tìm thấy bác sĩ phù hợp.
      </div>`;
  } else {
    grid.innerHTML = arr.map(d => doctorCardHtml(d)).join('');
  }
}

async function filterDoctors() {
  const nameInput = document.getElementById('search-name').value.trim();
  const specSelect = document.getElementById('search-specialty').value;
  const grid = document.getElementById('doctors-grid');
  
  if (grid) {
    grid.innerHTML = `
      <div class="skeleton" style="height:280px"></div>
      <div class="skeleton" style="height:280px"></div>
      <div class="skeleton" style="height:280px"></div>`;
  }

  try {
    let result = [];
    if (nameInput) {
      // Tìm theo tên trước từ server
      const doctors = await ApiClient.searchDoctorsByName(nameInput);
      result = Array.isArray(doctors) ? doctors : [doctors].filter(Boolean);
    } else {
      // Nếu không nhập tên, dùng list đầy đủ
      result = allAvailableDoctors;
    }

    // Lọc tiếp theo chuyên khoa ở client nếu có chọn specialty
    if (specSelect) {
      result = result.filter(d => d.specialty === specSelect);
    }

    displayDoctors(result);
  } catch (err) {
    if (grid) grid.innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

function resetDoctorSearch() {
  const nameInput = document.getElementById('search-name');
  const specSelect = document.getElementById('search-specialty');
  if (nameInput) nameInput.value = '';
  if (specSelect) specSelect.value = '';
  displayDoctors(allAvailableDoctors);
}

async function viewDoctorDetail(doctorId) {
  // Show loading modal
  let overlay = document.getElementById('modal-overlay');
  if (!overlay) {
    overlay = document.createElement('div');
    overlay.id = 'modal-overlay';
    overlay.className = 'modal-overlay';
    document.body.appendChild(overlay);
  }
  overlay.innerHTML = `<div class="modal-content glass-card" style="max-width:600px;padding:2.5rem"><div class="skeleton" style="height:300px"></div></div>`;
  overlay.classList.add('active');
  overlay.onclick = (e) => { if (e.target === overlay) overlay.classList.remove('active'); };

  try {
    const doctors = await ApiClient.getValidDoctors();
    const doc = (Array.isArray(doctors) ? doctors : []).find(d => d.doctorId === doctorId);
    if (!doc) { showToast('Không tìm thấy bác sĩ', 'error'); overlay.classList.remove('active'); return; }

    let ratingData = { rating: 0 };
    let reviews = [];
    try { ratingData = await ApiClient.getDoctorRating(doctorId); } catch(e) {}
    try { reviews = await ApiClient.getDoctorReviews(doctorId); } catch(e) {}
    const reviewArr = Array.isArray(reviews) ? reviews : [];
    const avgRating = ratingData.rating || 0;

    overlay.innerHTML = `
      <div class="modal-content glass-card" style="max-width:600px;padding:2.5rem;max-height:85vh;overflow-y:auto">
        <button class="modal-close" onclick="document.getElementById('modal-overlay').classList.remove('active')">&times;</button>
        <div style="display:flex;align-items:center;gap:1.5rem;margin-bottom:1.5rem">
          <img src="assets/images/doctor-default.png" style="width:80px;height:80px;border-radius:50%;object-fit:cover;border:3px solid var(--primary)">
          <div>
            <h2 style="font-size:1.4rem;font-weight:700;margin:0">${doc.name}</h2>
            <p style="color:var(--primary-light);font-weight:600;margin:0.2rem 0">${doc.specialty || 'Đa khoa'}</p>
            <div style="color:var(--accent-warm);font-size:1rem">${renderStars(avgRating)} <span style="color:var(--text-muted);font-size:0.85rem">(${avgRating.toFixed?avgRating.toFixed(1):avgRating} - ${reviewArr.length} đánh giá)</span></div>
          </div>
        </div>
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:1rem;margin-bottom:1.5rem">
          <div class="card" style="padding:1rem"><i class="fas fa-map-marker-alt" style="color:var(--primary-light)"></i> <strong>Địa chỉ:</strong> ${doc.location||'N/A'}</div>
          <div class="card" style="padding:1rem"><i class="fas fa-graduation-cap" style="color:var(--accent)"></i> <strong>Học vấn:</strong> ${doc.education||'N/A'}</div>
          <div class="card" style="padding:1rem"><i class="fas fa-briefcase-medical" style="color:var(--accent-warm)"></i> <strong>Kinh nghiệm:</strong> ${doc.experience||'N/A'}</div>
          <div class="card" style="padding:1rem"><i class="fas fa-clock" style="color:var(--secondary)"></i> <strong>Giờ khám:</strong> ${doc.appointmentFromTime||9}:00 - ${doc.appointmentToTime||17}:00</div>
          <div class="card" style="padding:1rem"><i class="fas fa-money-bill" style="color:var(--accent)"></i> <strong>Phí khám:</strong> ${doc.consultationFee ? doc.consultationFee.toLocaleString()+'đ' : 'N/A'}</div>
          <div class="card" style="padding:1rem"><i class="fas fa-shield-alt" style="color:var(--primary-light)"></i> <strong>Bảo hiểm:</strong> ${doc.insuranceAcceptance?'Chấp nhận':'Không'}</div>
        </div>
        <div style="display:flex;gap:0.75rem;margin-bottom:1.5rem">
          <a href="#/book?doctorId=${doc.doctorId}" class="btn btn-primary" style="flex:1" onclick="document.getElementById('modal-overlay').classList.remove('active')"><i class="fas fa-calendar-plus"></i> Đặt lịch</a>
          <button class="btn btn-outline" style="flex:1" onclick="document.getElementById('modal-overlay').classList.remove('active');startConversation(${doc.doctorId},'${doc.name}')"><i class="fas fa-comment-dots"></i> Nhắn tin</button>
        </div>
        ${reviewArr.length > 0 ? `
          <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1rem"><i class="fas fa-star" style="color:var(--accent-warm)"></i> Đánh giá từ bệnh nhân</h3>
          <div style="display:flex;flex-direction:column;gap:0.75rem">
            ${reviewArr.map(r => `
              <div class="card" style="padding:1rem">
                <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:0.5rem">
                  <span style="font-weight:600">Bệnh nhân #${r.patientId}</span>
                  <span style="color:var(--accent-warm)">${renderStars(r.rating)}</span>
                </div>
                <p style="color:var(--text-secondary);margin:0;font-size:0.9rem">${r.reviewContent||'Không có nhận xét'}</p>
              </div>
            `).join('')}
          </div>
        ` : '<p style="color:var(--text-muted);text-align:center">Chưa có đánh giá nào</p>'}
      </div>
    `;
  } catch (err) {
    overlay.innerHTML = `<div class="modal-content glass-card" style="padding:2rem"><p style="color:#ef4444">${err.message}</p></div>`;
  }
}

function renderStars(rating) {
  let stars = '';
  for (let i = 1; i <= 5; i++) {
    if (i <= Math.floor(rating)) stars += '<i class="fas fa-star"></i>';
    else if (i - 0.5 <= rating) stars += '<i class="fas fa-star-half-alt"></i>';
    else stars += '<i class="far fa-star"></i>';
  }
  return stars;
}

function startConversation(contactId, contactName) {
  navigate(`#/messages?contactId=${contactId}&contactName=${encodeURIComponent(contactName)}`);
}

// ─── Booking Page ────────────────────────────────
async function renderBooking(params) {
  const doctorId = params?.get('doctorId');
  if (!doctorId) { navigate('#/doctors'); return; }

  getApp().innerHTML = dashboardLayout('doctors', `
    <div class="page-header">
      <h1><i class="fas fa-calendar-plus" style="font-size:1.4rem"></i> Đặt lịch khám</h1>
      <p>Chọn khung giờ phù hợp với bạn</p>
    </div>
    <div class="glass-card" id="booking-area" style="max-width:700px">
      <div class="skeleton" style="height:200px"></div>
    </div>
  `);

  try {
    const slots = await ApiClient.getAvailableSlots(doctorId);
    const arr = Array.isArray(slots) ? slots : [];

    if (arr.length === 0) {
      document.getElementById('booking-area').innerHTML = `
        <p style="color:var(--text-muted);text-align:center;padding:2rem">
          <i class="fas fa-calendar-times" style="font-size:2rem;display:block;margin-bottom:1rem;opacity:0.3"></i>
          Không còn khung giờ trống. Vui lòng thử lại sau.
        </p>`;
      return;
    }

    // Group by date
    const grouped = {};
    arr.forEach(s => {
      const [date] = s.split('T');
      if (!grouped[date]) grouped[date] = [];
      grouped[date].push(s);
    });

    let html = '<input type="hidden" id="selected-slot" value="">';
    for (const [date, times] of Object.entries(grouped)) {
      const d = new Date(date);
      const dayName = d.toLocaleDateString('vi-VN', { weekday: 'long', day: 'numeric', month: 'numeric' });
      html += `<h3 style="font-size:1rem;font-weight:600;margin:1.5rem 0 0.75rem;color:var(--text-secondary)">
                 <i class="fas fa-calendar-day" style="color:var(--primary-light)"></i> ${dayName}
               </h3>
               <div class="slots-grid">`;
      times.forEach(slot => {
        const time = slot.split('T')[1].slice(0,5);
        html += `<button class="slot-btn" onclick="selectSlot(this,'${slot}')">${time}</button>`;
      });
      html += '</div>';
    }

    html += `<div class="form-group" style="margin-top:2rem">
               <label><i class="fas fa-notes-medical" style="color:var(--accent-warm)"></i> Triệu chứng hoặc lý do khám</label>
               <textarea class="form-control" id="booking-symptoms" rows="3" placeholder="Ví dụ: Đau đầu, sốt nhẹ, đau bụng..."></textarea>
             </div>`;

    html += `<button class="btn btn-primary btn-lg" id="confirm-book-btn" onclick="confirmBooking(${doctorId})" disabled style="width:100%;margin-top:1.5rem">
               <i class="fas fa-check-circle"></i> Xác nhận đặt lịch
             </button>`;

    document.getElementById('booking-area').innerHTML = html;
  } catch (err) {
    document.getElementById('booking-area').innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

function selectSlot(el, slot) {
  document.querySelectorAll('.slot-btn').forEach(b => b.classList.remove('selected'));
  el.classList.add('selected');
  document.getElementById('selected-slot').value = slot;
  document.getElementById('confirm-book-btn').disabled = false;
}

async function confirmBooking(doctorId) {
  const slot = document.getElementById('selected-slot').value;
  if (!slot) return;

  const symptoms = document.getElementById('booking-symptoms').value;
  const btn = document.getElementById('confirm-book-btn');
  btn.disabled = true;
  btn.innerHTML = '<span class="loader"></span> Đang đặt lịch...';

  try {
    await ApiClient.bookAppointment(doctorId, slot, symptoms);
    showToast('Đặt lịch thành công!', 'success');
    navigate('#/appointments');
  } catch (err) {
    showToast(err.message, 'error');
    btn.disabled = false;
    btn.innerHTML = '<i class="fas fa-check-circle"></i> Xác nhận đặt lịch';
  }
}

// ─── Appointments Page ───────────────────────────
async function renderAppointments() {
  const type = ApiClient.getUserType();

  getApp().innerHTML = dashboardLayout('appointments', `
    <div class="page-header">
      <h1>Lịch hẹn của tôi</h1>
      <p>Quản lý tất cả lịch hẹn khám bệnh</p>
    </div>
    <div id="appointments-list">
      <div class="skeleton" style="height:250px;border-radius:var(--radius-lg)"></div>
    </div>
  `);

  try {
    let appointments;
    if (type === 'doctor') {
      const upcoming = await ApiClient.getDoctorUpcoming().catch(()=>[]);
      const past = await ApiClient.getDoctorPast().catch(()=>[]);
      appointments = [...(Array.isArray(upcoming)?upcoming:[]), ...(Array.isArray(past)?past:[])];
    } else {
      appointments = await ApiClient.getMyAppointments().catch(()=>[]);
    }

    const arr = Array.isArray(appointments) ? appointments : [appointments].filter(Boolean);

    if (arr.length === 0) {
      document.getElementById('appointments-list').innerHTML = `
        <div class="glass-card" style="text-align:center;padding:3rem">
          <i class="fas fa-calendar-alt" style="font-size:3rem;color:var(--text-muted);opacity:0.3;margin-bottom:1rem;display:block"></i>
          <p style="color:var(--text-muted)">Chưa có lịch hẹn nào</p>
          ${type !== 'doctor' ? '<a href="#/doctors" class="btn btn-primary" style="margin-top:1rem"><i class="fas fa-plus"></i> Đặt lịch ngay</a>' : ''}
        </div>`;
      return;
    }

    const statusBadge = (status) => {
      const map = {
        'UPCOMING': '<span class="badge badge-warning"><i class="fas fa-hourglass-half"></i> Sắp tới</span>',
        'COMPLETED': '<span class="badge badge-success"><i class="fas fa-check"></i> Hoàn thành</span>',
        'CANCELLED': '<span class="badge badge-danger"><i class="fas fa-times"></i> Đã huỷ</span>',
        'NO_SHOW': '<span class="badge badge-info"><i class="fas fa-user-slash"></i> Không đến</span>',
      };
      return map[status] || `<span class="badge">${status}</span>`;
    };

    document.getElementById('appointments-list').innerHTML = `
      <div class="table-container">
        <table>
          <thead><tr>
            <th>ID</th>
            <th>${type === 'doctor' ? 'Bệnh nhân' : 'Bác sĩ'} ID</th>
            <th>Ngày giờ</th>
            <th>Trạng thái</th>
            <th>Hành động</th>
          </tr></thead>
          <tbody>
            ${arr.map(a => {
              const dt = new Date(a.appointmentDateAndTime);
              const dateStr = dt.toLocaleDateString('vi-VN', { weekday:'short', day:'numeric', month:'numeric', year:'numeric' });
              const timeStr = dt.toLocaleTimeString('vi-VN', { hour:'2-digit', minute:'2-digit' });
              let actions = '';
              const contactId = type === 'doctor' ? a.patientId : a.doctorId;
              const chatBtn = `<button class="btn btn-outline btn-sm" onclick="startConversation(${contactId},'${type === 'doctor' ? 'Bệnh nhân' : 'Bác sĩ'} #${contactId}')" title="Nhắn tin"><i class="fas fa-comment-dots"></i></button>`;

              if (a.status === 'UPCOMING') {
                if (type === 'doctor') {
                  actions = `
                    <button class="btn btn-accent btn-sm" onclick="updateApptStatus(${a.appointmentId},'COMPLETED')" title="Hoàn thành"><i class="fas fa-check"></i></button>
                    <button class="btn btn-outline btn-sm" onclick="updateApptStatus(${a.appointmentId},'NO_SHOW')" title="Không đến"><i class="fas fa-user-slash"></i></button>
                    <button class="btn btn-danger btn-sm" onclick="doctorCancelAppt(${a.appointmentId})" title="Huỷ"><i class="fas fa-times"></i></button>
                  `;
                } else {
                  actions = `<button class="btn btn-danger btn-sm" onclick="cancelAppt(${a.appointmentId})"><i class="fas fa-times"></i> Huỷ</button>`;
                }
              } else if (a.status === 'COMPLETED' && type !== 'doctor') {
                actions = `<button class="btn btn-accent btn-sm" onclick="openReviewModal(${a.appointmentId},${a.doctorId})"><i class="fas fa-star"></i> Đánh giá</button>`;
              }

              actions = `<div style="display:flex;gap:0.3rem;flex-wrap:wrap">${chatBtn}${actions}</div>`;

              return `<tr>
                <td><strong>#${a.appointmentId}</strong></td>
                <td>${contactId}</td>
                <td><i class="fas fa-clock" style="color:var(--primary-light)"></i> ${dateStr} ${timeStr}</td>
                <td>${statusBadge(a.status)}</td>
                <td>${actions}</td>
              </tr>`;
            }).join('')}
          </tbody>
        </table>
      </div>
    `;
  } catch (err) {
    document.getElementById('appointments-list').innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

async function cancelAppt(id) {
  if (!confirm('Bạn có chắc muốn hủy lịch hẹn này?')) return;
  try {
    await ApiClient.cancelAppointment(id);
    showToast('Đã hủy lịch hẹn', 'success');
    renderAppointments();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function doctorCancelAppt(id) {
  if (!confirm('Bạn có chắc muốn huỷ lịch hẹn này?')) return;
  try {
    await ApiClient.doctorCancelAppointment(id);
    showToast('Đã huỷ lịch hẹn', 'success');
    renderAppointments();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function updateApptStatus(id, status) {
  const label = status === 'COMPLETED' ? 'hoàn thành' : 'không đến';
  if (!confirm(`Xác nhận đánh dấu lịch hẹn là "${label}"?`)) return;
  try {
    await ApiClient.updateAppointmentStatus(id, status);
    showToast(`Đã cập nhật trạng thái: ${label}`, 'success');
    renderAppointments();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// ─── Review Modal ────────────────────────────────
function openReviewModal(appointmentId, doctorId) {
  let overlay = document.getElementById('modal-overlay');
  if (!overlay) {
    overlay = document.createElement('div');
    overlay.id = 'modal-overlay';
    overlay.className = 'modal-overlay';
    document.body.appendChild(overlay);
  }
  overlay.innerHTML = `
    <div class="modal-content glass-card" style="max-width:480px;padding:2.5rem">
      <button class="modal-close" onclick="document.getElementById('modal-overlay').classList.remove('active')">&times;</button>
      <div style="text-align:center;margin-bottom:1.5rem">
        <div style="width:60px;height:60px;border-radius:50%;background:linear-gradient(135deg,var(--accent-warm),#f59e0b);display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;font-size:1.5rem">
          <i class="fas fa-star" style="color:white"></i>
        </div>
        <h2 style="font-size:1.4rem;font-weight:700">Đánh giá bác sĩ</h2>
        <p style="color:var(--text-muted);font-size:0.9rem">Chia sẻ trải nghiệm khám bệnh của bạn</p>
      </div>
      <div class="star-rating-input" style="text-align:center;margin-bottom:1.5rem">
        ${[1,2,3,4,5].map(i => `<i class="far fa-star star-btn" data-rating="${i}" onclick="selectRating(${i})" style="font-size:2rem;cursor:pointer;color:var(--accent-warm);margin:0 0.15rem"></i>`).join('')}
        <input type="hidden" id="review-rating" value="0">
      </div>
      <div class="form-group">
        <label><i class="fas fa-comment"></i> Nhận xét</label>
        <textarea class="form-control" id="review-content" rows="3" placeholder="Nhập nhận xét của bạn..."></textarea>
      </div>
      <button class="btn btn-accent btn-lg" style="width:100%" onclick="submitReview(${appointmentId},${doctorId})">
        <i class="fas fa-paper-plane"></i> Gửi đánh giá
      </button>
    </div>
  `;
  overlay.classList.add('active');
  overlay.onclick = (e) => { if (e.target === overlay) overlay.classList.remove('active'); };
}

function selectRating(rating) {
  document.getElementById('review-rating').value = rating;
  document.querySelectorAll('.star-btn').forEach((star, i) => {
    star.className = (i < rating) ? 'fas fa-star star-btn' : 'far fa-star star-btn';
  });
}

async function submitReview(appointmentId, doctorId) {
  const rating = parseInt(document.getElementById('review-rating').value);
  const content = document.getElementById('review-content').value;
  if (rating === 0) { showToast('Vui lòng chọn số sao', 'error'); return; }
  try {
    await ApiClient.createReview({ appointmentId, doctorId, reviewContent: content, rating });
    showToast('Đã gửi đánh giá!', 'success');
    document.getElementById('modal-overlay').classList.remove('active');
    renderAppointments();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// ─── Profile Page ────────────────────────────────
async function renderProfile() {
  const type = ApiClient.getUserType();

  getApp().innerHTML = dashboardLayout('profile', `
    <div class="page-header"><h1>Hồ sơ cá nhân</h1><p>Quản lý thông tin tài khoản</p></div>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:1.5rem;max-width:800px" id="profile-area">
      <div class="skeleton" style="height:250px;border-radius:var(--radius-lg)"></div>
      <div class="skeleton" style="height:250px;border-radius:var(--radius-lg)"></div>
    </div>
  `);

  try {
    const profile = await ApiClient.getMyProfile();

    if (type === 'doctor') {
      document.getElementById('profile-area').style.gridTemplateColumns = '1fr';
      document.getElementById('profile-area').style.maxWidth = '900px';
      document.getElementById('profile-area').innerHTML = `
        <div style="display:grid;grid-template-columns:1fr 1fr;gap:1.5rem">
          <div class="card" style="padding:2rem">
            <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1.5rem"><i class="fas fa-user-md" style="color:var(--primary-light)"></i> Thông tin bác sĩ</h3>
            <div class="form-group"><label>Họ tên</label><input class="form-control" value="${profile.name||''}" disabled></div>
            <div class="form-group"><label>Số điện thoại</label><input class="form-control" value="${profile.mobileNo||''}" disabled></div>
            <div class="form-group"><label>Chuyên khoa</label><input class="form-control" value="${profile.specialty||''}" disabled></div>
            <div class="form-group"><label>Địa chỉ</label><input class="form-control" value="${profile.location||''}" disabled></div>
            <div class="form-group"><label>Trạng thái</label>
              <span class="badge ${profile.validDoctor ? 'badge-success' : 'badge-warning'}" style="font-size:0.9rem;padding:0.5rem 1rem">
                ${profile.validDoctor ? '<i class="fas fa-check-circle"></i> Đang hoạt động' : '<i class="fas fa-ban"></i> Bị khóa'}
              </span>
            </div>
          </div>
          <div class="card" style="padding:2rem">
            <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1.5rem"><i class="fas fa-lock" style="color:var(--accent-warm)"></i> Đổi mật khẩu</h3>
            <form onsubmit="updateDoctorPassword(event)">
              <div class="form-group"><label>Mật khẩu cũ</label><input type="password" class="form-control" id="dpw-old" required></div>
              <div class="form-group"><label>Mật khẩu mới</label><input type="password" class="form-control" id="dpw-new" required minlength="4"></div>
              <button type="submit" class="btn btn-accent" style="width:100%"><i class="fas fa-key"></i> Đổi mật khẩu</button>
            </form>
          </div>
        </div>
        <div class="card" style="padding:2rem;margin-top:1.5rem">
          <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1rem"><i class="fas fa-calendar-times" style="color:var(--accent-warm)"></i> Quản lý khung giờ khoá</h3>
          <div style="display:flex;gap:0.75rem;align-items:end;flex-wrap:wrap;margin-bottom:1.5rem">
            <div class="form-group" style="margin:0"><label>Ngày giờ</label><input type="datetime-local" class="form-control" id="block-datetime"></div>
            <div class="form-group" style="margin:0"><label>Lý do</label><input class="form-control" id="block-reason" placeholder="VD: Họp, nghỉ..."></div>
            <button class="btn btn-danger" onclick="addBlockedSlot()"><i class="fas fa-ban"></i> Khoá</button>
          </div>
          <div id="blocked-slots-list"><div class="skeleton" style="height:60px"></div></div>
        </div>
      `;
      loadBlockedSlots();
    } else {
      // Patient profile view (editable)
      document.getElementById('profile-area').innerHTML = `
        <div class="card" style="padding:2rem">
          <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1.5rem"><i class="fas fa-user" style="color:var(--primary-light)"></i> Thông tin</h3>
          <form onsubmit="updateProfile(event)">
            <div class="form-group"><label>Họ tên</label><input class="form-control" id="p-name" value="${profile.name||''}"></div>
            <div class="form-group"><label>Số điện thoại</label><input class="form-control" value="${profile.mobileNo||''}" disabled></div>
            <div class="form-group"><label>Email</label><input class="form-control" id="p-email" value="${profile.email||''}"></div>
            <button type="submit" class="btn btn-primary" style="width:100%"><i class="fas fa-save"></i> Cập nhật</button>
          </form>
        </div>
        <div class="card" style="padding:2rem">
          <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1.5rem"><i class="fas fa-lock" style="color:var(--accent-warm)"></i> Đổi mật khẩu</h3>
          <form onsubmit="updatePassword(event)">
            <div class="form-group"><label>Mật khẩu cũ</label><input type="password" class="form-control" id="pw-old" required></div>
            <div class="form-group"><label>Mật khẩu mới</label><input type="password" class="form-control" id="pw-new" required></div>
            <div class="form-group"><label>Xác nhận mật khẩu</label><input type="password" class="form-control" id="pw-confirm" required></div>
            <button type="submit" class="btn btn-accent" style="width:100%"><i class="fas fa-key"></i> Đổi mật khẩu</button>
          </form>
        </div>
      `;
    }
  } catch (err) {
    document.getElementById('profile-area').innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

async function updateProfile(e) {
  e.preventDefault();
  try {
    await ApiClient.updateProfile({ name: document.getElementById('p-name').value, email: document.getElementById('p-email').value });
    const user = ApiClient.getUser();
    user.name = document.getElementById('p-name').value;
    user.email = document.getElementById('p-email').value;
    ApiClient.setUser(user);
    showToast('Cập nhật thành công!', 'success');
  } catch (err) { showToast(err.message, 'error'); }
}

async function updatePassword(e) {
  e.preventDefault();
  try {
    await ApiClient.changePassword({
      oldPassword: document.getElementById('pw-old').value,
      newPassword: document.getElementById('pw-new').value,
      confirmNewPassword: document.getElementById('pw-confirm').value
    });
    showToast('Đổi mật khẩu thành công!', 'success');
    document.getElementById('pw-old').value = '';
    document.getElementById('pw-new').value = '';
    document.getElementById('pw-confirm').value = '';
  } catch (err) { showToast(err.message, 'error'); }
}

// ─── Admin Page ──────────────────────────────────
async function renderAdmin() {
  if (ApiClient.getUserType() !== 'admin') { navigate('#/dashboard'); return; }

  getApp().innerHTML = dashboardLayout('admin', `
    <div class="page-header"><h1><i class="fas fa-shield-alt"></i> Quản trị hệ thống</h1><p>Quản lý bác sĩ và quyền truy cập</p></div>
    <div class="card" style="padding:2rem;margin-bottom:1.5rem">
      <h3 style="font-size:1.1rem;font-weight:700;margin-bottom:1rem"><i class="fas fa-user-md" style="color:var(--accent)"></i> Thêm bác sĩ mới</h3>
      <form onsubmit="addDoctor(event)" style="display:grid;grid-template-columns:1fr 1fr;gap:1rem">
        <div class="form-group"><label>Tên bác sĩ</label><input class="form-control" id="d-name" required></div>
        <div class="form-group"><label>SĐT</label><input class="form-control" id="d-mobile" required></div>
        <div class="form-group"><label>Mật khẩu</label><input type="password" class="form-control" id="d-pass" required></div>
        <div class="form-group"><label>Chuyên khoa</label><input class="form-control" id="d-spec" required></div>
        <div class="form-group"><label>Địa chỉ</label><input class="form-control" id="d-loc"></div>
        <div class="form-group"><label>Học vấn</label><input class="form-control" id="d-edu"></div>
        <div class="form-group"><label>Kinh nghiệm</label><input class="form-control" id="d-exp"></div>
        <div class="form-group"><label>Giờ khám (from-to)</label>
          <div style="display:flex;gap:0.5rem"><input class="form-control" id="d-from" type="number" value="9" min="0" max="23" style="width:80px"><span style="align-self:center;color:var(--text-muted)">→</span><input class="form-control" id="d-to" type="number" value="17" min="0" max="23" style="width:80px"></div>
        </div>
        <div style="grid-column:1/-1"><button type="submit" class="btn btn-accent"><i class="fas fa-plus"></i> Thêm bác sĩ</button></div>
      </form>
    </div>
    <div id="admin-doctors-list"><div class="skeleton" style="height:200px;border-radius:var(--radius-lg)"></div></div>
  `);

  await loadAdminDoctors();
}

async function loadAdminDoctors() {
  try {
    const doctors = await ApiClient.getAllDoctorsAdmin();
    const arr = Array.isArray(doctors) ? doctors : [doctors].filter(Boolean);
    document.getElementById('admin-doctors-list').innerHTML = `
      <div class="table-container"><table><thead><tr><th>ID</th><th>Tên</th><th>SĐT</th><th>Chuyên khoa</th><th>Trạng thái</th><th>Hành động</th></tr></thead>
      <tbody>${arr.map(d => `<tr>
        <td>#${d.doctorId}</td><td><strong>${d.name}</strong></td><td>${d.mobileNo}</td><td>${d.specialty||'N/A'}</td>
        <td>${d.validDoctor ? '<span class="badge badge-success">Hoạt động</span>' : '<span class="badge badge-warning">Bị khóa</span>'}</td>
        <td>${d.validDoctor
          ? `<button class="btn btn-danger btn-sm" onclick="toggleDocPerm(${d.doctorId},false)"><i class="fas fa-ban"></i> Khóa</button>`
          : `<button class="btn btn-accent btn-sm" onclick="toggleDocPerm(${d.doctorId},true)"><i class="fas fa-check"></i> Mở</button>`
        }</td>
      </tr>`).join('')}</tbody></table></div>`;
  } catch (err) {
    document.getElementById('admin-doctors-list').innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

async function addDoctor(e) {
  e.preventDefault();
  try {
    await ApiClient.registerDoctor({
      name: document.getElementById('d-name').value,
      mobileNo: document.getElementById('d-mobile').value,
      password: document.getElementById('d-pass').value,
      specialty: document.getElementById('d-spec').value,
      location: document.getElementById('d-loc').value,
      education: document.getElementById('d-edu').value,
      experience: document.getElementById('d-exp').value,
      appointmentFromTime: parseInt(document.getElementById('d-from').value),
      appointmentToTime: parseInt(document.getElementById('d-to').value),
      insuranceAcceptance: true
    });
    showToast('Thêm bác sĩ thành công!', 'success');
    loadAdminDoctors();
    document.querySelectorAll('#d-name,#d-mobile,#d-pass,#d-spec,#d-loc,#d-edu,#d-exp').forEach(el => el.value = '');
  } catch (err) { showToast(err.message, 'error'); }
}

async function toggleDocPerm(id, grant) {
  try {
    if (grant) await ApiClient.grantPermission(id);
    else await ApiClient.revokePermission(id);
    showToast(grant ? 'Đã mở quyền bác sĩ' : 'Đã khóa bác sĩ', 'success');
    loadAdminDoctors();
  } catch (err) { showToast(err.message, 'error'); }
}

// ─── Doctor Password ─────────────────────────────
async function updateDoctorPassword(e) {
  e.preventDefault();
  try {
    await ApiClient.changeDoctorPassword({
      oldPassword: document.getElementById('dpw-old').value,
      newPassword: document.getElementById('dpw-new').value
    });
    showToast('Đổi mật khẩu thành công!', 'success');
    document.getElementById('dpw-old').value = '';
    document.getElementById('dpw-new').value = '';
  } catch (err) { showToast(err.message, 'error'); }
}

// ─── Blocked Slots ───────────────────────────────
async function loadBlockedSlots() {
  try {
    const slots = await ApiClient.getBlockedSlots();
    const arr = Array.isArray(slots) ? slots : [];
    if (arr.length === 0) {
      document.getElementById('blocked-slots-list').innerHTML = '<p style="color:var(--text-muted)">Chưa có khung giờ nào bị khoá</p>';
      return;
    }
    document.getElementById('blocked-slots-list').innerHTML = `
      <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(280px,1fr));gap:0.75rem">
        ${arr.map(s => {
          const dt = new Date(s.blockedDateTime);
          const dateStr = dt.toLocaleDateString('vi-VN', { weekday:'short', day:'numeric', month:'numeric' });
          const timeStr = dt.toLocaleTimeString('vi-VN', { hour:'2-digit', minute:'2-digit' });
          return `<div class="card" style="padding:1rem;display:flex;justify-content:space-between;align-items:center">
            <div>
              <div style="font-weight:600"><i class="fas fa-clock" style="color:var(--accent-warm)"></i> ${dateStr} ${timeStr}</div>
              ${s.reason ? `<div style="font-size:0.85rem;color:var(--text-muted)">${s.reason}</div>` : ''}
            </div>
            <button class="btn btn-outline btn-sm" onclick="removeBlockedSlot(${s.blockedSlotId})"><i class="fas fa-unlock"></i></button>
          </div>`;
        }).join('')}
      </div>`;
  } catch (err) {
    document.getElementById('blocked-slots-list').innerHTML = `<p style="color:#ef4444">${err.message}</p>`;
  }
}

async function addBlockedSlot() {
  const dt = document.getElementById('block-datetime').value;
  const reason = document.getElementById('block-reason').value;
  if (!dt) { showToast('Vui lòng chọn ngày giờ', 'error'); return; }
  try {
    await ApiClient.blockSlot({ blockedDateTime: dt, reason });
    showToast('Đã khoá khung giờ', 'success');
    document.getElementById('block-datetime').value = '';
    document.getElementById('block-reason').value = '';
    loadBlockedSlots();
  } catch (err) { showToast(err.message, 'error'); }
}

async function removeBlockedSlot(id) {
  try {
    await ApiClient.unblockSlot(id);
    showToast('Đã mở khoá khung giờ', 'success');
    loadBlockedSlots();
  } catch (err) { showToast(err.message, 'error'); }
}

// ─── Messages Page ───────────────────────────────
let msgRefreshTimer = null;

async function renderMessages(params) {
  const type = ApiClient.getUserType();
  const isDoctor = type === 'doctor';

  getApp().innerHTML = dashboardLayout('messages', `
    <div class="page-header"><h1><i class="fas fa-comments"></i> Nhắn tin</h1><p>Trao đổi với ${isDoctor ? 'bệnh nhân' : 'bác sĩ'}</p></div>
    <div class="chat-layout">
      <div class="chat-sidebar" id="chat-contacts">
        <div class="skeleton" style="height:200px"></div>
      </div>
      <div class="chat-main" id="chat-main">
        <div style="display:flex;align-items:center;justify-content:center;height:100%;color:var(--text-muted)">
          <div style="text-align:center">
            <i class="fas fa-comment-dots" style="font-size:3rem;opacity:0.3;margin-bottom:1rem;display:block"></i>
            <p>Chọn một cuộc trò chuyện để bắt đầu</p>
          </div>
        </div>
      </div>
    </div>
  `);

  // Load contacts
  try {
    const contacts = isDoctor ? await ApiClient.getDoctorContacts() : await ApiClient.getPatientContacts();
    const arr = Array.isArray(contacts) ? contacts : [];
    if (arr.length === 0) {
      document.getElementById('chat-contacts').innerHTML = '<p style="padding:1.5rem;color:var(--text-muted);text-align:center">Chưa có cuộc trò chuyện nào</p>';
    } else {
      document.getElementById('chat-contacts').innerHTML = arr.map(c => `
        <div class="chat-contact" onclick="openChat(${c.id},'${c.name.replace(/'/g,"\\'")}')">
          <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,var(--primary),var(--secondary));display:flex;align-items:center;justify-content:center;color:white;font-weight:700;font-size:0.85rem;flex-shrink:0">
            ${(c.name||'?').charAt(0).toUpperCase()}
          </div>
          <div><div style="font-weight:600;font-size:0.9rem">${c.name}</div><div style="font-size:0.75rem;color:var(--text-muted)">${c.type==='doctor'?'Bác sĩ':'Bệnh nhân'}</div></div>
        </div>
      `).join('');
    }
  } catch (err) {
    document.getElementById('chat-contacts').innerHTML = `<p style="padding:1rem;color:#ef4444">${err.message}</p>`;
  }

  // Auto-open if contactId provided
  const contactId = params?.get('contactId');
  const contactName = params?.get('contactName');
  if (contactId) openChat(parseInt(contactId), decodeURIComponent(contactName || 'User'));
}

async function openChat(contactId, contactName) {
  if (msgRefreshTimer) clearInterval(msgRefreshTimer);
  const type = ApiClient.getUserType();
  const isDoctor = type === 'doctor';

  // Highlight active contact
  document.querySelectorAll('.chat-contact').forEach(c => c.classList.remove('active'));
  const contacts = document.querySelectorAll('.chat-contact');
  contacts.forEach(c => { if (c.textContent.includes(contactName)) c.classList.add('active'); });

  const chatMain = document.getElementById('chat-main');
  chatMain.innerHTML = `
    <div class="chat-header">
      <div style="display:flex;align-items:center;gap:0.75rem">
        <div style="width:36px;height:36px;border-radius:50%;background:linear-gradient(135deg,var(--primary),var(--secondary));display:flex;align-items:center;justify-content:center;color:white;font-weight:700">
          ${(contactName||'?').charAt(0).toUpperCase()}
        </div>
        <div><div style="font-weight:700">${contactName}</div><div style="font-size:0.75rem;color:var(--text-muted)">${isDoctor?'Bệnh nhân':'Bác sĩ'}</div></div>
      </div>
    </div>
    <div class="chat-messages" id="chat-messages"><div class="skeleton" style="height:100px"></div></div>
    <div class="chat-input-area">
      <input class="form-control" id="msg-input" placeholder="Nhập tin nhắn..." onkeydown="if(event.key==='Enter')sendMsg(${contactId})">
      <button class="btn btn-primary" onclick="sendMsg(${contactId})"><i class="fas fa-paper-plane"></i></button>
    </div>
  `;

  await loadMessages(contactId, isDoctor);
  msgRefreshTimer = setInterval(() => loadMessages(contactId, isDoctor), 5000);
}

async function loadMessages(contactId, isDoctor) {
  try {
    const messages = isDoctor
      ? await ApiClient.getDoctorConversation(contactId)
      : await ApiClient.getConversation(contactId);
    const arr = Array.isArray(messages) ? messages : [];
    const container = document.getElementById('chat-messages');
    if (!container) return;

    if (arr.length === 0) {
      container.innerHTML = '<p style="text-align:center;color:var(--text-muted);padding:2rem">Chưa có tin nhắn. Hãy bắt đầu cuộc trò chuyện!</p>';
      return;
    }

    container.innerHTML = arr.map(m => {
      const isMine = (isDoctor && m.senderType === 'doctor') || (!isDoctor && m.senderType === 'patient');
      const time = new Date(m.messageTimeAndDate).toLocaleTimeString('vi-VN', { hour:'2-digit', minute:'2-digit' });
      return `<div class="chat-bubble ${isMine ? 'mine' : 'theirs'}">
        <div class="chat-bubble-content">${m.messageContent}</div>
        <div class="chat-bubble-time">${time}</div>
      </div>`;
    }).join('');
    container.scrollTop = container.scrollHeight;
  } catch (err) { /* silent */ }
}

async function sendMsg(contactId) {
  const input = document.getElementById('msg-input');
  const content = input.value.trim();
  if (!content) return;
  input.value = '';
  const isDoctor = ApiClient.getUserType() === 'doctor';
  try {
    if (isDoctor) await ApiClient.sendMessageToPatient(contactId, content);
    else await ApiClient.sendMessageToDoctor(contactId, content);
    await loadMessages(contactId, isDoctor);
  } catch (err) { showToast(err.message, 'error'); }
}
