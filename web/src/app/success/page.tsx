import React from "react";
import Link from "next/link";

interface SuccessPageProps {
  searchParams: {
    email?: string;
    amount?: string;
  };
}

export default function SuccessPage({ searchParams }: SuccessPageProps) {
  const email = searchParams.email || "your registered email";
  const amount = searchParams.amount ? `₵ ${searchParams.amount} GHS` : "your contribution";

  return (
    <div className="min-h-screen bg-[#FBF8FD] text-[#1C1B1F] flex flex-col items-center justify-center p-6 font-sans">
      <div className="max-w-md w-full bg-[#F3F0F5] border border-[#E7E0EC] rounded-[28px] p-8 text-center space-y-6 shadow-sm relative overflow-hidden">
        <div className="absolute top-0 left-0 w-full h-[3px] bg-gradient-to-r from-[#6750A4] to-[#8F00FF]"></div>

        <div className="mx-auto w-16 h-16 bg-[#6750A4]/10 border border-[#6750A4]/20 text-[#6750A4] flex items-center justify-center rounded-full text-3xl">
          ✓
        </div>

        <div className="space-y-2">
          <h1 className="text-3xl font-black text-[#001D36] tracking-tight">Payment Succeeded!</h1>
          <p className="text-[#6750A4] font-bold text-xs uppercase tracking-wider">
            Lifetime Account Active
          </p>
        </div>

        <p className="text-[#49454F] leading-relaxed text-sm font-medium">
          Thank you for joining the team. Your transaction of <strong className="text-[#6750A4]">{amount}</strong> linked to <strong className="text-neutral-700">{email}</strong> has been authorized. User record status is officially updated from <strong className="text-neutral-700">pending</strong> to <strong className="text-[#6750A4]">active</strong> in our database.
        </p>

        <div className="pt-4 border-t border-[#E7E0EC]">
          <Link
            href="/login"
            className="block w-full bg-[#6750A4] hover:bg-[#4F378B] text-white font-bold py-3.5 rounded-full text-sm transition-all text-center"
          >
            Sign In to Portal
          </Link>
          
          <Link
            href="/"
            className="block text-[#49454F] hover:text-[#6750A4] text-xs mt-4 hover:underline font-semibold text-center"
          >
            ← Back to Home
          </Link>
        </div>
      </div>
    </div>
  );
}
