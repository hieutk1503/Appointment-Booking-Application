/* =====================================================
   API Layer — Talks to Quarkus microservices
   ===================================================== */

const API = {
  PATIENT: 'http://localhost:8081',
  DOCTOR:  'http://localhost:8082',
  APPOINTMENT: 'http://localhost:8083',
  MESSAGE: 'http://localhost:8084',
};

class ApiClient {
  static getToken()  { return localStorage.getItem('jwt_token'); }
  static setToken(t) { localStorage.setItem('jwt_token', t); }
  static getUser()   { return JSON.parse(localStorage.getItem('user') || 'null'); }
  static setUser(u)  { localStorage.setItem('user', JSON.stringify(u)); }
  static getUserType(){ return localStorage.getItem('user_type'); }
  static setUserType(t){ localStorage.setItem('user_type', t); }
  static isLoggedIn(){ return !!this.getToken(); }
  static normalizeMobileNo(mobileNo) {
    return String(mobileNo || '').replace(/\D/g, '');
  }

  static logout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user');
    localStorage.removeItem('user_type');
    window.location.hash = '#/';
  }

  static parseJwt(token) {
    try {
      const base64Url = token.split('.')[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(decodeURIComponent(atob(base64).split('').map(c =>
        '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2)
      ).join('')));
    } catch (e) { return null; }
  }

  static async request(baseUrl, path, options = {}) {
    const url = `${baseUrl}${path}`;
    const headers = { 'Content-Type': 'application/json', ...options.headers };
    const token = this.getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    try {
      const res = await fetch(url, { ...options, headers });
      const text = await res.text();
      let data;
      try { data = JSON.parse(text); } catch { data = text; }

      if (!res.ok) {
        let errMsg = `Error ${res.status}`;
        if (Array.isArray(data)) {
          // Xử lý lỗi validate từ Quarkus (VD: ConstraintViolation)
          errMsg = data.map(d => d.message || JSON.stringify(d)).join('; ');
        } else if (data?.error) {
          errMsg = data.error;
        } else if (data?.message) {
          errMsg = data.message;
        } else if (typeof data === 'string') {
          errMsg = data;
        } else {
          try { errMsg = JSON.stringify(data); } catch { errMsg = String(data); }
        }
        throw new Error(errMsg);
      }
      return data;
    } catch (err) {
      if (err.message.includes('Failed to fetch')) {
        throw new Error('Không thể kết nối đến server. Hãy đảm bảo service đang chạy.');
      }
      throw err;
    }
  }

  // ─── Patient Auth ──────────────────────────────
  static async patientRegister(data) {
    const payload = { ...data, mobileNo: this.normalizeMobileNo(data?.mobileNo) };
    return this.request(API.PATIENT, '/patients/register', {
      method: 'POST', body: JSON.stringify(payload)
    });
  }

  static async patientLogin(mobileNo, password) {
    const res = await this.request(API.PATIENT, '/auth/login', {
      method: 'POST', body: JSON.stringify({ mobileNo: this.normalizeMobileNo(mobileNo), password })
    });
    this.setToken(res.token);
    this.setUserType(res.type);
    const claims = this.parseJwt(res.token);
    this.setUser({ id: claims.userId, name: claims.name, email: claims.email, type: res.type });
    return res;
  }

  static async getMyProfile() {
    if (this.getUserType() === 'doctor') {
      return this.request(API.DOCTOR, '/doctors/me');
    }
    return this.request(API.PATIENT, '/patients/me');
  }

  static async updateProfile(data) {
    return this.request(API.PATIENT, '/patients/me', {
      method: 'PUT', body: JSON.stringify(data)
    });
  }

  static async changePassword(data) {
    return this.request(API.PATIENT, '/patients/me/password', {
      method: 'PUT', body: JSON.stringify(data)
    });
  }

  // ─── Doctor Auth ───────────────────────────────
  static async doctorLogin(mobileNo, password) {
    const res = await this.request(API.DOCTOR, '/auth/login', {
      method: 'POST', body: JSON.stringify({ mobileNo: this.normalizeMobileNo(mobileNo), password })
    });
    this.setToken(res.token);
    this.setUserType('doctor');
    const claims = this.parseJwt(res.token);
    this.setUser({ id: claims.userId, name: claims.name, type: 'doctor' });
    return res;
  }

  static async changeDoctorPassword(data) {
    return this.request(API.DOCTOR, '/doctors/me/password', {
      method: 'PUT', body: JSON.stringify(data)
    });
  }

  static async updateDoctorProfile(data) {
    return this.request(API.DOCTOR, '/doctors/me', {
      method: 'PUT', body: JSON.stringify(data)
    });
  }

  // ─── Admin ─────────────────────────────────────
  static async registerDoctor(data) {
    const payload = { ...data, mobileNo: this.normalizeMobileNo(data?.mobileNo) };
    return this.request(API.DOCTOR, '/admin/doctors', {
      method: 'POST', body: JSON.stringify(payload)
    });
  }

  static async getAllDoctorsAdmin() {
    return this.request(API.DOCTOR, '/admin/doctors');
  }

  static async grantPermission(id) {
    return this.request(API.DOCTOR, `/admin/doctors/${id}/permission`, { method: 'POST' });
  }

  static async revokePermission(id) {
    return this.request(API.DOCTOR, `/admin/doctors/${id}/permission`, { method: 'DELETE' });
  }

  // ─── Appointments ──────────────────────────────
  static async getValidDoctors() {
    return this.request(API.APPOINTMENT, '/appointments/doctors');
  }

  static async getAvailableSlots(doctorId) {
    return this.request(API.APPOINTMENT, `/appointments/available/${doctorId}`);
  }

  static async searchDoctorsByName(name) {
    return this.request(API.APPOINTMENT, `/appointments/doctors/search?name=${encodeURIComponent(name)}`);
  }

  static async bookAppointment(doctorId, dateTime, symptoms) {
    return this.request(API.APPOINTMENT, '/appointments', {
      method: 'POST',
      body: JSON.stringify({ doctorId, appointmentDateAndTime: dateTime, symptoms })
    });
  }

  static async getMyAppointments() {
    return this.request(API.APPOINTMENT, '/appointments/patient');
  }

  static async getDoctorUpcoming() {
    return this.request(API.APPOINTMENT, '/appointments/doctor/upcoming');
  }

  static async getDoctorPast() {
    return this.request(API.APPOINTMENT, '/appointments/doctor/past');
  }

  static async cancelAppointment(id) {
    return this.request(API.APPOINTMENT, `/appointments/${id}`, { method: 'DELETE' });
  }

  static async doctorCancelAppointment(id) {
    return this.request(API.APPOINTMENT, `/appointments/doctor/${id}`, { method: 'DELETE' });
  }

  static async updateAppointmentStatus(id, status) {
    return this.request(API.APPOINTMENT, `/appointments/${id}/status`, {
      method: 'PUT', body: JSON.stringify({ status })
    });
  }

  // ─── Reviews ───────────────────────────────────
  static async createReview(data) {
    return this.request(API.APPOINTMENT, '/reviews', {
      method: 'POST', body: JSON.stringify(data)
    });
  }

  static async getDoctorReviews(doctorId) {
    return this.request(API.APPOINTMENT, `/reviews/doctor/${doctorId}`);
  }

  static async getDoctorRating(doctorId) {
    return this.request(API.APPOINTMENT, `/reviews/doctor/${doctorId}/rating`);
  }

  static async getReviewByAppointment(appointmentId) {
    return this.request(API.APPOINTMENT, `/reviews/appointment/${appointmentId}`);
  }

  // ─── Messages ──────────────────────────────────
  static async sendMessageToDoctor(doctorId, content) {
    return this.request(API.MESSAGE, '/messages/patient-to-doctor', {
      method: 'POST',
      body: JSON.stringify({ doctorId, messageContent: content })
    });
  }

  static async sendMessageToPatient(patientId, content) {
    return this.request(API.MESSAGE, '/messages/doctor-to-patient', {
      method: 'POST',
      body: JSON.stringify({ patientId, messageContent: content })
    });
  }

  static async getConversation(doctorId) {
    return this.request(API.MESSAGE, `/messages/conversation/${doctorId}`);
  }

  static async getDoctorConversation(patientId) {
    return this.request(API.MESSAGE, `/messages/conversation/patient/${patientId}`);
  }

  static async getDoctorContacts() {
    return this.request(API.MESSAGE, '/messages/doctor/contacts');
  }

  static async getPatientContacts() {
    return this.request(API.MESSAGE, '/messages/patient/contacts');
  }

  // ─── Blocked Slots ────────────────────────────
  static async getBlockedSlots() {
    return this.request(API.DOCTOR, '/doctors/me/blocked-slots');
  }

  static async blockSlot(data) {
    return this.request(API.DOCTOR, '/doctors/me/blocked-slots', {
      method: 'POST', body: JSON.stringify(data)
    });
  }

  static async unblockSlot(id) {
    return this.request(API.DOCTOR, `/doctors/me/blocked-slots/${id}`, { method: 'DELETE' });
  }
}
