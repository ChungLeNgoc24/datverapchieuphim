import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
// Nếu bạn có lucide-react thì dùng icon X cho đẹp, nếu không có thể dùng chữ "✕"
import { X } from "lucide-react"; 

const RegisterPage = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  
  const [formData, setFormData] = useState({
    username: "",
    password: "",
    confirmPassword: "",
    fullName: "",
    email: "",
    birthday: "",
    cardId: "",
    phoneNumber: "",
    address: "",
    gender: true,
  });

  const handleChange = (e) => {
    const { name, value } = e.target;
    const finalValue = name === "gender" ? value === "true" : value;
    setFormData((prev) => ({ ...prev, [name]: finalValue }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (formData.password !== formData.confirmPassword) {
      alert("Mật khẩu nhập lại không khớp!");
      return;
    }

    setLoading(true);
    try {
      const response = await fetch("http://localhost:8080/api/customers/public/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(formData),
      });

      if (response.ok) {
        alert("Đăng ký tài khoản thành công!");
        navigate("/login");
      } else {
        const errorMsg = await response.text();
        alert("Lỗi đăng ký: " + errorMsg);
      }
    } catch (error) {
      // FIX: Sử dụng biến error để thỏa mãn quy tắc no-unused-vars của ESLint
      console.error("Connection Error:", error);
      alert("Không thể kết nối đến máy chủ!");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#050505] flex items-center justify-center py-10 px-4 relative">
      
      {/* Phiếu đăng ký */}
      <div className="max-w-xl w-full bg-white rounded-2xl shadow-[0_20px_60px_-15px_rgba(255,255,255,0.05),0_15px_40px_-10px_rgba(0,0,0,0.8)] p-8 border border-white/5 relative">
        
        {/* NÚT X THOÁT - Nằm ở góc trên bên phải của phiếu trắng */}
        <Link 
          to="/" 
          className="absolute top-4 right-4 p-2 text-zinc-400 hover:text-red-500 hover:bg-zinc-100 rounded-full transition-all group"
          title="Thoát"
        >
          {/* Nếu không dùng lucide-react, hãy thay <X size={24}/> bằng <span className="text-xl font-light">✕</span> */}
          <X size={24} strokeWidth={2.5} />
        </Link>
        
        <h2 className="text-3xl font-black text-center text-zinc-900 mb-2 uppercase italic tracking-tighter pt-2">
          Đăng ký tài khoản
        </h2>
        
        <div className="text-center mb-8">
          <span className="text-zinc-500">Đã có tài khoản? </span>
          <Link to="/login" className="text-blue-600 font-bold hover:underline">Đăng nhập</Link>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5">
          {/* Tên đăng nhập */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Tên đăng nhập *</label>
            <input name="username" type="text" placeholder="username123" required minLength={5} className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition-all text-zinc-900" onChange={handleChange} />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Họ tên *</label>
              <input name="fullName" type="text" placeholder="Nguyễn Văn A" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition-all text-zinc-900" onChange={handleChange} />
            </div>
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Email *</label>
              <input name="email" type="email" placeholder="example@gmail.com" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2.5 focus:ring-2 focus:ring-blue-500 outline-none transition-all text-zinc-900" onChange={handleChange} />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Ngày sinh *</label>
              <input name="birthday" type="date" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2 text-zinc-900 outline-none" onChange={handleChange} />
            </div>
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">CMND/CCCD *</label>
              <input name="cardId" type="text" placeholder="Số định danh" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-zinc-900" onChange={handleChange} />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Số điện thoại *</label>
              <input name="phoneNumber" type="tel" placeholder="090..." required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-zinc-900" onChange={handleChange} />
            </div>
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Giới tính *</label>
              <div className="flex gap-6 mt-2">
                <label className="flex items-center gap-2 cursor-pointer">
                  <input type="radio" name="gender" value="true" checked={formData.gender === true} onChange={handleChange} className="w-4 h-4 accent-blue-600" /> 
                  <span className="text-sm text-zinc-700 font-medium">Nam</span>
                </label>
                <label className="flex items-center gap-2 cursor-pointer">
                  <input type="radio" name="gender" value="false" checked={formData.gender === false} onChange={handleChange} className="w-4 h-4 accent-blue-600" /> 
                  <span className="text-sm text-zinc-700 font-medium">Nữ</span>
                </label>
              </div>
            </div>
          </div>

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Địa chỉ *</label>
            <input name="address" type="text" placeholder="Địa chỉ thường trú" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-zinc-900" onChange={handleChange} />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Mật khẩu *</label>
              <input name="password" type="password" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-zinc-900" onChange={handleChange} />
            </div>
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-zinc-400 mb-1">Nhập lại mật khẩu *</label>
              <input name="confirmPassword" type="password" required className="w-full bg-zinc-50 border border-zinc-200 rounded-lg px-4 py-2 focus:ring-2 focus:ring-blue-500 outline-none text-zinc-900" onChange={handleChange} />
            </div>
          </div>

          <button 
            type="submit" 
            disabled={loading}
            className={`w-full py-3.5 rounded-xl font-black text-sm uppercase tracking-widest text-white transition-all transform active:scale-[0.97] mt-4 ${
              loading ? "bg-zinc-400 cursor-not-allowed" : "bg-blue-600 hover:bg-blue-700 shadow-xl shadow-blue-500/20"
            }`}
          >
            {loading ? "ĐANG XỬ LÝ..." : "XÁC NHẬN ĐĂNG KÝ"}
          </button>
        </form>
      </div>
    </div>
  );
};

export default RegisterPage;