import React from "react";
import { Routes, Route, Navigate, useLocation, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

// Layouts
import AdminLayout from "../pages/admin/AdminLayout";
import UserLayout from "../components/Layout/UserLayout";

// Pages Client
import Home from "../pages/HomePage";
import LoginPage from "../pages/LoginPage";
import ForgotPasswordPage from "../pages/ForgotPasswordPage"; 
import RegisterPage from "../pages/RegisterPage"; 
import MovieDetail from "../pages/MovieDetail";
import BookingPage from "../pages/BookingPage";
import PaymentPage from "../pages/PaymentPage";
import PaymentReturn from "../pages/PaymentReturn"; // Đảm bảo bạn đã tạo file này

// Pages Admin
import MovieManagement from "../pages/admin/MovieManagement";
import CinemaManagement from "../pages/admin/CinemaManagement";
import RoomManagement from "../pages/admin/RoomManagement";
import ShowtimeManagement from "../pages/admin/ShowtimeManagement";
import TicketManagement from "../pages/admin/TicketManagement";
import CustomerManagement from "../pages/admin/CustomerManagement";
import StaffManagement from "../pages/admin/StaffManagement";
import PromotionManagement from "../pages/admin/PromotionManagement";
import NotFound from "../pages/NotFound"; 

/** Dashboard Admin */
const Dashboard = () => (
  <div className="p-8">
    <h1 className="text-3xl font-black text-white mb-6 uppercase italic tracking-tighter">Báo cáo hệ thống</h1>
    <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
      <div className="p-8 bg-zinc-900/50 border border-zinc-800 rounded-3xl backdrop-blur-md">
        <p className="text-zinc-500 text-[10px] uppercase font-black tracking-widest mb-2">Doanh thu tháng</p>
        <h2 className="text-3xl font-black text-blue-500">150.000.000đ</h2>
      </div>
      <div className="p-8 bg-zinc-900/50 border border-zinc-800 rounded-3xl backdrop-blur-md">
        <p className="text-zinc-500 text-[10px] uppercase font-black tracking-widest mb-2">Vé đã bán</p>
        <h2 className="text-3xl font-black text-purple-500">1,240 vé</h2>
      </div>
      <div className="p-8 bg-zinc-900/50 border border-zinc-800 rounded-3xl backdrop-blur-md">
        <p className="text-zinc-500 text-[10px] uppercase font-black tracking-widest mb-2">Phim đang chiếu</p>
        <h2 className="text-3xl font-black text-emerald-500">12 phim</h2>
      </div>
    </div>
  </div>
);

/** Bảo vệ Route Admin */
const AdminProtectedRoute = () => {
  const { loading } = useAuth();
  const location = useLocation();
  const storageUser = JSON.parse(localStorage.getItem("user") || "null");

  if (loading) return <div className="h-screen bg-[#050505]" />;
  if (storageUser?.role !== "ROLE_ADMIN") {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return (
    <AdminLayout>
      <Outlet />
    </AdminLayout>
  );
};

const AppRoutes = () => {
  return (
    <Routes>
      {/* --- CLIENT ROUTES --- */}
      <Route path="/" element={<UserLayout><Home /></UserLayout>} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/movie/:id" element={<UserLayout><MovieDetail /></UserLayout>} />
      
      {/* 1. Chọn ghế */}
      <Route path="/booking/:showtimeId" element={<UserLayout><BookingPage /></UserLayout>} />
      
      {/* 2. CHỌN THANH TOÁN (Đây là trang PaymentPage) */}
      <Route path="/payment" element={<UserLayout><PaymentPage /></UserLayout>} />
      
      {/* 3. KẾT QUẢ THANH TOÁN (Đón VNPAY trả về) */}
      <Route path="/payment-return" element={<UserLayout><PaymentReturn /></UserLayout>} />

      {/* --- ADMIN ROUTES --- */}
      <Route path="/admin" element={<AdminProtectedRoute />}>
        <Route index element={<Navigate to="dashboard" replace />} />
        <Route path="dashboard" element={<Dashboard />} />
        <Route path="movies" element={<MovieManagement />} />
        <Route path="cinemas" element={<CinemaManagement />} />
        <Route path="rooms" element={<RoomManagement />} />
        <Route path="showtimes" element={<ShowtimeManagement />} />
        <Route path="tickets" element={<TicketManagement />} />
        <Route path="customers" element={<CustomerManagement />} />
        <Route path="staff" element={<StaffManagement />} />
        <Route path="promotions" element={<PromotionManagement />} />
        <Route path="*" element={<div className="p-20 text-center opacity-20 font-black uppercase tracking-[0.5em]">404 Not Found</div>} />
      </Route>

      <Route path="*" element={<NotFound />} />
    </Routes>
  );
};

export default AppRoutes;