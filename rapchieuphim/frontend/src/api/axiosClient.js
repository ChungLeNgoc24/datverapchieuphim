import axios from 'axios';

const axiosClient = axios.create({
  // baseURL đã có /api, nên ở các Component gọi API chỉ cần bắt đầu từ /bookings hoặc /movies...
  baseURL: 'http://localhost:8080/api', 
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor gắn Token vào Header trước khi gửi request
axiosClient.interceptors.request.use(
  (config) => {
    const userData = localStorage.getItem('user');
    if (userData) {
      try {
        const parsedUser = JSON.parse(userData);
        // Kiểm tra xem token có tồn tại trong object user không
        if (parsedUser && parsedUser.token) {
          config.headers.Authorization = `Bearer ${parsedUser.token}`;
        }
      } catch (e) {
        console.error("Lỗi parse dữ liệu User từ LocalStorage:", e);
      }
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Interceptor xử lý dữ liệu trả về và các mã lỗi HTTP
axiosClient.interceptors.response.use(
  (response) => {
    // Axios trả về object bọc ngoài, ta lấy trực tiếp phần data từ Backend (Booking, Tickets, v.v.)
    return response.data;
  },
  (error) => {
    const { response } = error;

    // CHỈ xóa session khi lỗi 401 (Hết hạn Token / Chưa đăng nhập)
    if (response && response.status === 401) {
      console.warn("Phiên làm việc hết hạn, vui lòng đăng nhập lại.");
      localStorage.removeItem('user');
      // Tùy chọn: window.location.href = '/login';
    }

    // Nếu lỗi 403 (Forbidden), không xóa user để tránh mất Token khi đang debug phân quyền Backend
    if (response && response.status === 403) {
      console.error("Bạn không có quyền truy cập vào tài nguyên này (403 Forbidden).");
    }

    // Trả về error object đầy đủ để các Component (như PaymentReturn) có thể lấy được message lỗi cụ thể
    return Promise.reject(error);
  }
);

export default axiosClient;