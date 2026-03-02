import React, { useState, useEffect } from 'react';
import { useNavigate, Link, useLocation } from 'react-router-dom';
import axiosClient from '../api/axiosClient'; 
import { User, Lock, AlertCircle, Loader2, Eye, EyeOff, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const LoginPage = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [loadingLocal, setLoadingLocal] = useState(false);
  
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();

  useEffect(() => {
    if (error) setError('');
  }, [username, password]); 

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (loadingLocal) return;

    setError('');
    setLoadingLocal(true);

    try {
      // Gọi API login đã được fix để trả về trường 'id' khách hàng
      const data = await axiosClient.post('/public/login', { 
        username: username.trim(), 
        password: password.trim() 
      });

      const token = data.token || data.accessToken || (data.data && data.data.token);
      
      if (token) {
        // Xử lý Role tương tự như cũ
        let rawRole = data.role || (data.roles && data.roles[0]) || "USER";
        if (typeof rawRole === 'object') {
          rawRole = rawRole.authority || rawRole.roleName || "USER";
        }
        
        const roleName = rawRole.toUpperCase().startsWith('ROLE_') 
          ? rawRole.toUpperCase() 
          : `ROLE_${rawRole.toUpperCase()}`;

        /**
         * FIX TẠI ĐÂY: Lưu thêm trường 'id' vào userData
         * 'data.id' chính là mã UUID (664c54aa-7) mà AuthController vừa trả về
         */
        const userData = {
          id: data.id, // <--- THÊM DÒNG NÀY ĐỂ LẤY ID KHÁCH HÀNG
          name: data.fullName || data.name || data.username || username, 
          role: roleName,
          token: token
        };

        // Lưu vào localStorage để các trang sau (PaymentPage) có thể truy xuất
        localStorage.setItem("user", JSON.stringify(userData));
        
        // Cập nhật Context Auth
        await login(userData);

        // Chuyển hướng theo vai trò
        if (roleName === 'ROLE_ADMIN') {
          window.location.assign('/admin/movies');
        } else {
          const origin = location.state?.from?.pathname || "/";
          navigate(origin, { replace: true });
        }
      } else {
        setError("Không nhận được mã xác thực từ máy chủ!");
      }
    } catch (err) {
      console.error("Login Error:", err);
      const errorMsg = err.response?.data?.message || err.message || "Tài khoản hoặc mật khẩu không chính xác!";
      setError(errorMsg);
    } finally {
      setLoadingLocal(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#0a0c10] text-white flex items-center justify-center p-4 relative overflow-hidden">
      <div className="absolute top-[-10%] left-[-10%] w-[60%] h-[60%] bg-blue-600/10 rounded-full blur-[120px]" />
      <div className="absolute bottom-[-10%] right-[-10%] w-[60%] h-[60%] bg-indigo-600/10 rounded-full blur-[120px]" />

      <form 
        onSubmit={handleSubmit} 
        className="bg-zinc-900/95 backdrop-blur-md p-8 rounded-2xl border-2 border-white w-full max-w-md relative z-10 shadow-[0_0_60px_rgba(0,0,0,0.8)]"
      >
        <button 
          type="button" 
          onClick={() => navigate('/')} 
          className="absolute top-5 right-5 text-zinc-500 hover:text-white transition-colors p-1"
          aria-label="Close"
        >
          <X size={24}/>
        </button>
        
        <div className="mb-8 text-center">
          <h1 className="text-3xl font-black text-blue-500 italic tracking-tighter drop-shadow-[0_0_8px_rgba(59,130,246,0.5)]">
            ICA CINEMA
          </h1>
          <p className="text-zinc-400 text-sm font-medium mt-1 uppercase tracking-widest">Xác thực tài khoản</p>
        </div>

        {error && (
          <div className="mb-6 flex items-center gap-2 bg-red-500/10 border border-red-500/50 text-red-500 p-3 rounded-lg text-sm italic">
            <AlertCircle size={16} /> <span>{error}</span>
          </div>
        )}

        <div className="space-y-5">
          <div className="space-y-1.5">
            <label htmlFor="login-username" className="text-xs font-bold text-zinc-400 uppercase ml-1">
              Tài khoản
            </label>
            <div className="flex items-center bg-zinc-800/80 rounded-xl border border-zinc-700 focus-within:border-blue-500 transition-all">
              <User className="ml-4 text-zinc-500" size={18} />
              <input 
                id="login-username"
                type="text" 
                className="bg-transparent p-3.5 w-full outline-none text-sm text-white placeholder:text-zinc-600" 
                placeholder="Nhập tên đăng nhập" 
                value={username} 
                onChange={e => setUsername(e.target.value)} 
                required 
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <label htmlFor="login-password" className="text-xs font-bold text-zinc-400 uppercase ml-1">
              Mật khẩu
            </label>
            <div className="flex items-center bg-zinc-800/80 rounded-xl border border-zinc-700 focus-within:border-blue-500 transition-all relative">
              <Lock className="ml-4 text-zinc-500" size={18} />
              <input 
                id="login-password"
                type={showPassword ? "text" : "password"} 
                className="bg-transparent p-3.5 w-full outline-none text-sm pr-12 text-white placeholder:text-zinc-600" 
                placeholder="••••••••" 
                value={password} 
                onChange={e => setPassword(e.target.value)} 
                required 
              />
              <button 
                type="button" 
                onClick={() => setShowPassword(!showPassword)} 
                className="absolute right-4 text-zinc-500 hover:text-white"
              >
                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>
          </div>
        </div>

        <button 
          type="submit" 
          disabled={loadingLocal} 
          className="w-full mt-8 bg-blue-600 hover:bg-blue-500 disabled:bg-zinc-800 py-3.5 rounded-xl font-bold transition-all flex items-center justify-center gap-2 uppercase tracking-widest text-sm active:scale-[0.98] shadow-[0_5px_15px_rgba(37,99,235,0.4)]"
        >
          {loadingLocal ? (
            <>
              <Loader2 className="animate-spin" size={20} />
              <span>Đang xác thực...</span>
            </>
          ) : "Đăng nhập"}
        </button>

        <div className="mt-8 text-center text-sm text-zinc-500 italic">
          Chưa có tài khoản? <Link to="/register" className="text-blue-500 font-black not-italic hover:underline ml-1">ĐĂNG KÝ NGAY</Link>
        </div>
      </form>
    </div>
  );
};

export default LoginPage;