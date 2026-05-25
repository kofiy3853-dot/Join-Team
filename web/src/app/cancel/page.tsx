import React from "react";
import Link from "next/link";

export default function CancelPage() {
  return (
    <div className="min-h-screen bg-[#FBF8FD] text-[#1C1B1F] flex flex-col items-center justify-center p-6 font-sans">
      <div className="max-w-md w-full bg-[#F3F0F5] border border-[#E7E0EC] rounded-[28px] p-8 text-center space-y-6 shadow-sm relative overflow-hidden">
        <div className="absolute top-0 left-0 w-full h-[3px] bg-gradient-to-r from-red-500 to-rose-500"></div>

        <div className="mx-auto w-16 h-16 bg-red-100 border border-red-200 text-red-600 flex items-center justify-center rounded-full text-3xl">
          ✕
        </div>

        <div className="space-y-2">
          <h1 className="text-3xl font-black text-[#001D36] tracking-tight">Payment Cancelled</h1>
          <p className="text-red-600 font-bold text-xs uppercase tracking-wider">
            Checkout Transaction Aborted
          </p>
        </div>

        <p className="text-[#49454F] leading-relaxed text-sm font-medium">
          No charges were applied, and the payment process has been suspended. Your user membership remains in a <strong className="text-[#1C1B1F]">pending</strong> status. Feel free to restart checkout when you are ready.
        </p>

        <div className="pt-4 border-t border-[#E7E0EC]">
          <Link
            href="/"
            className="block w-full bg-[#6750A4] hover:bg-[#4F378B] text-white font-bold py-3.5 rounded-full text-sm transition-all"
          >
            Return Home & Try Again
          </Link>
        </div>
      </div>
    </div>
  );
}
