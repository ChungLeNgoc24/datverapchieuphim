import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Mail, ArrowLeft, Loader2, CheckCircle2, AlertCircle, KeyRound, Lock } from 'lucide-react';
import axiosClient from '../api/axiosClient';

const ForgotPasswordPage = () => {
  const [email, setEmail] = useState('');
  const [otp, setOtp] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [step, setStep] = useState(1); // Bước 1: Nhập Email, Bước 2: Nhập OTP & Pass mới
  const [error, setError] = useState('');
  const navigate = useNavigate();

  // Gửi OTP
  const handleSendOtp = async (e) => {
    e.preventDefault();
    if (!email) return;
    setLoading(true);
    setError('');
    try {
      await axiosClient.post('/accounts/public/forgot-password', { email: email.trim() });
      setStep(2);
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data || "Email không tồn tại!");
    } finally {
      setLoading(false);
    }
  };

  // Reset Mật khẩu
  const handleResetPassword = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      await axiosClient.post('/accounts/public/reset-password', {
        email: email.trim(),
        otp: otp.trim(),
        newPassword: newPassword
      });
      setStep(3); // Bước 3: Thành công
    } catch (err) {
      setError(err.response?.data?.message || err.response?.data || "Mã OTP không đúng!");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#0a0c10] text-white flex items-center justify-center p-4 relative overflow-hidden">
      <div className="absolute top-[-10%] left-[-10%] w-[60%] h-[60%] bg-blue-600/10 rounded-full blur-[120px]" />
      
      <div className="bg-zinc-900/95 backdrop-blur-md p-8 rounded-2xl border-2 border-white w-full max-w-md relative z-10 shadow-[0_0_60px_rgba(0,0,0,0.8)]">
        
        <button 
          onClick={() => step === 1 ? navigate('/login') : setStep(1)}
          className="group mb-6 flex items-center gap-2 text-zinc-400 hover:text-white transition-colors text-sm font-semibold"
        >
          <ArrowLeft size={18} className="group-hover:-translate-x-1 transition-transform" />
          {step === 1 ? "QUAY LẠI ĐĂNG NHẬP" : "QUAY LẠI NHẬP EMAIL"}
        </button>

        {step < 3 ? (
          <>
            <div className="mb-8">
              <h2 className="text-2xl font-black text-white italic tracking-tighter uppercase">
                {step === 1 ? "Quên mật khẩu?" : "Xác thực mã OTP"}
              </h2>
              <p className="text-zinc-400 text-sm mt-2 leading-relaxed">
                {step === 1 
                  ? "Nhập email của bạn, chúng tôi sẽ gửi mã OTP khôi phục." 
                  : `Mã xác thực đã được gửi đến ${email}. Vui lòng kiểm tra hộp thư.`}
              </p>
            </div>

            {error && (
              /* ĐÃ FIX: Xóa bớt một class 'italic' bị thừa ở đây */
              <div className="mb-6 flex items-center gap-2 bg-red-500/10 border border-red-500/50 text-red-500 p-3 rounded-lg text-sm italic">
                <AlertCircle size={16} /> <span>{error}</span>
              </div>
            )}

            <form onSubmit={step === 1 ? handleSendOtp : handleResetPassword} className="space-y-5">
              {step === 1 ? (
                <div className="space-y-1.5">
                  <label className="text-xs font-bold text-zinc-400 uppercase ml-1">Địa chỉ Email</label>
                  <div className="flex items-center bg-zinc-800/80 rounded-xl border border-zinc-700">
                    <Mail className="ml-4 text-zinc-500" size={18} />
                    <input type="email" className="bg-transparent p-3.5 w-full outline-none text-sm" placeholder="example@gmail.com" value={email} onChange={e => setEmail(e.target.value)} required />
                  </div>
                </div>
              ) : (
                <>
                  <div className="space-y-1.5">
                    <label className="text-xs font-bold text-zinc-400 uppercase ml-1">Mã OTP</label>
                    <div className="flex items-center bg-zinc-800/80 rounded-xl border border-zinc-700">
                      <KeyRound className="ml-4 text-zinc-500" size={18} />
                      <input type="text" className="bg-transparent p-3.5 w-full outline-none text-sm" placeholder="Nhập 6 ký tự..." value={otp} onChange={e => setOtp(e.target.value)} required />
                    </div>
                  </div>
                  <div className="space-y-1.5">
                    <label className="text-xs font-bold text-zinc-400 uppercase ml-1">Mật khẩu mới</label>
                    <div className="flex items-center bg-zinc-800/80 rounded-xl border border-zinc-700">
                      <Lock className="ml-4 text-zinc-500" size={18} />
                      <input type="password" name="new-password" placeholder="••••••••" className="bg-transparent p-3.5 w-full outline-none text-sm text-white" value={newPassword} onChange={e => setNewPassword(e.target.value)} required />
                    </div>
                  </div>
                </>
              )}

              <button type="submit" disabled={loading} className="w-full bg-blue-600 hover:bg-blue-500 disabled:bg-zinc-800 py-3.5 rounded-xl font-bold transition-all flex items-center justify-center gap-2 uppercase tracking-widest text-sm shadow-[0_5px_15px_rgba(37,99,235,0.4)]">
                {loading ? <Loader2 className="animate-spin" size={20} /> : (step === 1 ? "Tiếp tục" : "Đổi mật khẩu")}
              </button>
            </form>
          </>
        ) : (
          <div className="text-center py-4">
            <CheckCircle2 size={60} className="text-green-500 mx-auto mb-6" />
            <h2 className="text-2xl font-black text-white italic uppercase mb-2">Thành công!</h2>
            <p className="text-zinc-400 text-sm mb-8">Mật khẩu của bạn đã được cập nhật. Bạn có thể đăng nhập ngay bây giờ.</p>
            <button onClick={() => navigate('/login')} className="w-full bg-blue-600 hover:bg-blue-500 py-3.5 rounded-xl font-bold uppercase tracking-widest text-sm">Đăng nhập ngay</button>
          </div>
        )}
      </div>
    </div>
  );
};

export default ForgotPasswordPage;