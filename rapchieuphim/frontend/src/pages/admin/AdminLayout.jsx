import React from 'react';
import { Navigate, Outlet, Link, useLocation } from 'react-router-dom';

const AdminLayout = () => {
  const location = useLocation();

  // FIX LỖI Ở ĐÂY: Lấy từ object "user" thay vì "role" riêng lẻ
  const storageUser = JSON.parse(localStorage.getItem('user') || 'null');
  const role = storageUser?.role; 

  // Kiểm tra quyền Admin
  if (role !== 'ROLE_ADMIN') {
    console.warn("Access denied: Not an Admin");
    return <Navigate to="/login" replace />;
  }

  const menuItems = [
    { path: '/admin/dashboard', label: 'Dashboard', icon: '📊' },
    { path: '/admin/cinemas', label: 'Quản lý Rạp', icon: '🏢' },
    { path: '/admin/movies', label: 'Quản lý Phim', icon: '🎬' },
    { path: '/admin/rooms', label: 'Quản lý Phòng', icon: '🏛️' },
    { path: '/admin/showtimes', label: 'Lịch Chiếu', icon: '📅' },
    { path: '/admin/tickets', label: 'Quản lý Vé', icon: '🎫' },
    { path: '/admin/customers', label: 'Người Dùng', icon: '👥' },
    { path: '/admin/staff', label: 'Nhân Viên', icon: '👮' },
    { path: '/admin/promotions', label: 'Khuyến Mãi', icon: '🎁' },
    { path: '/admin/revenue', label: 'Doanh Thu', icon: '💰' },
  ];

  const handleLogout = () => {
    localStorage.clear();
    window.location.href = '/login';
  };

  return (
    <div className="flex min-h-screen bg-[#09090b] text-zinc-100 font-sans">
      
      {/* SIDEBAR */}
      <aside className="w-60 bg-zinc-900/50 border-r border-zinc-800 flex flex-col sticky top-0 h-screen overflow-y-auto">
        <div className="p-5 mb-2"> 
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center shadow-lg shadow-blue-500/20 font-black text-xs text-white">ICA</div>
            <h2 className="text-lg font-black tracking-tighter uppercase">Admin</h2>
          </div>
        </div>

        <nav className="flex-1 px-2 space-y-1">
          {menuItems.map((item) => {
            // Fix logic isActive để bao gồm cả các sub-path
            const isActive = location.pathname.startsWith(item.path);
            return (
              <Link
                key={item.path}
                to={item.path}
                className={`flex items-center gap-3 px-3 py-3 rounded-xl font-bold text-sm transition-all ${
                  isActive 
                  ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/30' 
                  : 'text-zinc-500 hover:bg-zinc-800/50 hover:text-zinc-200'
                }`}
              >
                <span className="text-lg w-6 flex justify-center">{item.icon}</span>
                <span className="truncate">{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="p-4 border-t border-zinc-800">
          <button 
            onClick={handleLogout}
            className="w-full flex items-center gap-3 px-3 py-2 text-zinc-500 font-bold text-xs hover:text-red-500 transition-colors"
          >
            <span className="w-6">🚪</span> Đăng xuất
          </button>
        </div>
      </aside>

      {/* NỘI DUNG CHÍNH */}
      <main className="flex-1 flex flex-col min-w-0 bg-[#09090b]">
        <header className="px-6 py-4 bg-zinc-950/50 backdrop-blur-md border-b border-zinc-800 flex justify-between items-center sticky top-0 z-40">
          <div>
            <h1 className="text-lg font-bold">
               {menuItems.find(i => location.pathname.startsWith(i.path))?.label || "Hệ thống"}
            </h1>
          </div>
          
          <div className="flex items-center gap-4">
            <div className="text-right hidden sm:block">
              <p className="text-xs font-bold">{storageUser?.name || 'Admin'}</p>
              <p className="text-[9px] text-blue-500 font-black uppercase tracking-widest">Online</p>
            </div>
            <div className="w-9 h-9 bg-zinc-800 rounded-full border border-zinc-700 flex items-center justify-center font-bold text-blue-500 text-sm">
              {storageUser?.name?.charAt(0) || 'A'}
            </div>
          </div>
        </header>

        <div className="p-6">
          {/* Outlet này sẽ render MovieManagement khi path là /admin/movies */}
          <Outlet />
        </div>
      </main>
    </div>
  );
};

export default AdminLayout;