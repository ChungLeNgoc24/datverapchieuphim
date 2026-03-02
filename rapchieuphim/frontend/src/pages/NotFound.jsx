import React from "react";
import { Link } from "react-router-dom";
import { Home, ShieldAlert } from "lucide-react";

const NotFound = () => {
  return (
    <div className="h-screen bg-[#020202] flex flex-col items-center justify-center text-white relative overflow-hidden font-sans">
      
      {/* 1. Hiệu ứng Nhiễu (Glitch Background) */}
      <div className="absolute inset-0 z-0 pointer-events-none opacity-40">
        {/* FIX: h-[1px] -> h-px */}
        <div className="absolute top-1/4 left-10 w-32 h-px bg-blue-500 shadow-[0_0_15px_blue] animate-pulse"></div>
        <div className="absolute top-2/3 right-20 w-48 h-px bg-purple-500 shadow-[0_0_15px_purple] animate-pulse delay-700"></div>
        <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-full h-full bg-[radial-gradient(circle,rgba(37,99,235,0.05)_0%,transparent_70%)]"></div>
      </div>

      {/* 2. Hiệu ứng quét dòng (Scanlines) */}
      {/* FIX: bg-[length:...] -> bg-size-[...] */}
      <div className="absolute inset-0 z-10 pointer-events-none bg-[linear-gradient(rgba(18,16,16,0)_50%,rgba(0,0,0,0.1)_50%),linear-gradient(90deg,rgba(255,0,0,0.03),rgba(0,255,0,0.01),rgba(0,0,255,0.03))] bg-size-[100%_3px,3px_100%]" />

      <div className="relative z-20 flex flex-col items-center">
        {/* Main 404 Section */}
        <div className="relative group">
          <div className="absolute inset-0 blur-[50px] bg-blue-600/20 group-hover:bg-blue-600/40 transition-all duration-500"></div>
          
          {/* FIX: bg-gradient-to-b -> bg-linear-to-b */}
          <h1 className="text-[140px] md:text-[200px] font-black tracking-tighter leading-none italic select-none 
                         text-transparent bg-clip-text bg-linear-to-b from-white via-blue-200 to-zinc-800
                         animate-pulse">
            404
          </h1>
          
          <span className="absolute top-0 left-0 w-full h-full text-[140px] md:text-[200px] font-black tracking-tighter leading-none italic text-blue-500/30 -translate-x-1 mix-blend-screen animate-pulse delay-75">404</span>
          <span className="absolute top-0 left-0 w-full h-full text-[140px] md:text-[200px] font-black tracking-tighter leading-none italic text-red-500/20 translate-x-1 mix-blend-screen animate-pulse">404</span>
        </div>

        {/* Text Information */}
        <div className="mt-2 text-center">
          <h2 className="text-xl md:text-2xl font-bold uppercase tracking-[0.5em] text-zinc-300 drop-shadow-lg">
            Tính năng đang phát triển
          </h2>
          <div className="flex items-center justify-center gap-4 mt-4">
             {/* FIX: h-[2px] -> h-0.5 | bg-gradient-to-r -> bg-linear-to-r */}
             <div className="h-0.5 w-12 bg-linear-to-r from-transparent to-blue-600"></div>
             <div className="w-2 h-2 bg-blue-600 rotate-45 shadow-[0_0_10px_#2563eb]"></div>
             {/* FIX: h-[2px] -> h-0.5 | bg-gradient-to-l -> bg-linear-to-l */}
             <div className="h-0.5 w-12 bg-linear-to-l from-transparent to-blue-600"></div>
          </div>
        </div>

        {/* Center Icon */}
        <div className="my-12">
            <div className="p-4 rounded-2xl border border-blue-500/20 bg-blue-500/5 backdrop-blur-sm shadow-inner shadow-blue-500/10">
                <ShieldAlert size={40} className="text-blue-500 animate-pulse" />
            </div>
        </div>

        {/* Buttons Section */}
        <div className="flex flex-col sm:flex-row items-center gap-6">
          <Link
            to="/"
            className="px-10 py-3.5 bg-blue-600 hover:bg-blue-500 text-white rounded-full font-black tracking-widest transition-all hover:scale-105 active:scale-95 shadow-[0_0_25px_rgba(37,99,235,0.4)] flex items-center gap-2"
          >
            <Home size={18} />
            QUAY LẠI TRANG CHỦ
          </Link>
          
          <button
            onClick={() => window.history.back()}
            className="px-10 py-3.5 bg-transparent border border-zinc-700 hover:border-zinc-400 text-zinc-400 hover:text-white rounded-full font-black tracking-widest transition-all backdrop-blur-md"
          >
            LIÊN HỆ KỸ THUẬT
          </button>
        </div>
      </div>

      {/* Bottom bar decor */}
      <div className="absolute bottom-6 left-6 right-6 flex justify-between items-end opacity-30 font-mono text-[10px] tracking-widest text-zinc-500 uppercase">
        <div>System: ICA_ADMIN_CORE_V1</div>
        <div>Error_Code: 0x404_NOT_FOUND</div>
      </div>
    </div>
  );
};

export default NotFound;