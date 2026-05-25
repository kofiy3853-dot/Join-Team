"use client";

import React, { useState } from "react";

export default function LandingPage() {
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [momoNetwork, setMomoNetwork] = useState("MTN");
  const [momoNumber, setMomoNumber] = useState("");
  const [momoAmountNext, setMomoAmountNext] = useState("100.00");
  const [selectedGateway, setSelectedGateway] = useState("Paystack");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Simulated Mobile Dialog popup state
  const [showPrompt, setShowPrompt] = useState(false);
  const [momoPin, setMomoPin] = useState("");
  const [authorizing, setAuthorizing] = useState(false);
  const [paymentError, setPaymentError] = useState<string | null>(null);
  const [registeredData, setRegisteredData] = useState<any>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    if (!fullName || !email || !password || !momoNetwork || !momoNumber || !momoAmountNext) {
      setError("Please fill in all registration and payment fields.");
      setLoading(false);
      return;
    }

    if (momoNumber.length !== 10 || !momoNumber.startsWith("0")) {
      setError("Please enter a valid 10-digit Ghana mobile number starting with 0.");
      setLoading(false);
      return;
    }

    const valueAmount = parseFloat(momoAmountNext);
    if (isNaN(valueAmount) || valueAmount < 50.0 || valueAmount > 500.0) {
      setError("Payment amount must be between GHS 50 and GHS 500.");
      setLoading(false);
      return;
    }

    try {
      // 1. Submit Registration & request Mobile Prompt Trigger
      const response = await fetch("/api/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          fullName,
          email,
          password,
          momoNetwork,
          momoNumber,
          momoAmountNext,
        }),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || "An unexpected error occurred during account registration.");
      }

      // 2. Open Simulated USSD STK Push popup
      setRegisteredData(data);
      setShowPrompt(true);
      setLoading(false);
    } catch (err: any) {
      setError(err.message || "Something went wrong.");
      setLoading(false);
    }
  };

  React.useEffect(() => {
    if (showPrompt && registeredData && !authorizing) {
      // Automatically initiate simulation of out-of-band user approval
      const timer = setTimeout(async () => {
        setAuthorizing(true);
        setPaymentError(null);
        try {
          const response = await fetch("/api/payment/confirm", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              userId: registeredData.userId,
              pin: "1234", // Simulated pin authorized out-of-band on physical device
              momoNetwork: registeredData.momoNetwork,
              momoNumber: registeredData.momoNumber,
              momoAmount: registeredData.momoAmount,
              selectedGateway: selectedGateway,
            }),
          });

          const data = await response.json();
          if (!response.ok) {
            throw new Error(data.error || "Authentication failed.");
          }

          window.location.href = `/success?email=${encodeURIComponent(registeredData.email)}&amount=${encodeURIComponent(registeredData.momoAmount)}`;
        } catch (err: any) {
          setPaymentError(err.message || "An error occurred during wireless wallet authorization.");
          setAuthorizing(false);
        }
      }, 4000); // 4 seconds delay representing out-of-band user entering PIN on physical phone

      return () => clearTimeout(timer);
    }
  }, [showPrompt, registeredData]);

  const handleCancelPayment = () => {
    setShowPrompt(false);
    setMomoPin("");
    setPaymentError(null);
    setError("Mobile Money authorization prompt was cancelled. Please try again.");
  };

  return (
    <div className="min-h-screen bg-[#FBF8FD] text-[#1C1B1F] flex flex-col justify-between font-sans relative">
      {/* Navbar header */}
      <header className="border-b border-[#E7E0EC] bg-[#FBF8FD]/85 backdrop-blur sticky top-0 z-40">
        <div className="max-w-6xl mx-auto px-6 h-16 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <span className="text-xl font-black text-[#6750A4] tracking-tight hover:scale-105 transition-all">
              JOIN THE TEAM
            </span>
          </div>
          <div>
            <a
              href="#register"
              className="bg-[#6750A4] hover:bg-[#4F378B] text-white font-semibold px-5 py-2.5 rounded-full text-sm transition-all shadow-sm"
            >
              Get Started
            </a>
          </div>
        </div>
      </header>

      {/* Main hero segment */}
      <main className="max-w-6xl mx-auto px-6 py-12 md:py-16 grid md:grid-cols-12 gap-12 items-center flex-1">
        {/* Hero visual info column */}
        <div className="md:col-span-7 space-y-6">
          <div className="inline-block bg-[#6750A4]/10 border border-[#6750A4]/20 text-[#6750A4] px-4 py-1.5 rounded-full text-xs font-bold uppercase tracking-wider">
            Lifetime Access Membership
          </div>
          <h1 className="text-4xl md:text-6xl font-black tracking-tight leading-tight text-[#001D36]">
            Unlock Elite{" "}
            <span className="text-[#6750A4]">
              Developer Access
            </span>
          </h1>
          <p className="text-[#49454F] text-lg md:text-xl leading-relaxed">
            Gain full permission, high-trust developer credentials, and lifetime entry. Register your billing account, initiate a secure mobile money contribution (GHS 50 - 500), and join our global hub.
          </p>
          
          <div className="grid grid-cols-2 gap-4 pt-6 border-t border-[#E7E0EC]">
            <div className="flex items-center gap-3">
              <span className="text-2xl text-[#6750A4] font-black">100%</span>
              <span className="text-[#49454F] text-sm font-semibold">Instant MoMo IPN Delivery</span>
            </div>
            <div className="flex items-center gap-3">
              <span className="text-2xl text-[#6750A4] font-black">Direct</span>
              <span className="text-[#49454F] text-sm font-semibold">Account Settlement</span>
            </div>
          </div>
        </div>

        {/* Form panel column */}
        <div id="register" className="md:col-span-5 bg-[#F3F0F5] border border-[#E7E0EC] p-8 rounded-[28px] shadow-sm space-y-6 relative overflow-hidden">
          <div className="absolute top-0 left-0 w-full h-[3px] bg-gradient-to-r from-[#6750A4] to-[#8F00FF]"></div>
          
          <div className="space-y-1">
            <h2 className="text-2xl font-extrabold text-[#1C1B1F]">Register Account</h2>
            <p className="text-[#49454F] text-sm">Fill details and secure authorization wallet to join</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider mb-1.5" htmlFor="fullName">
                Full Name
              </label>
              <input
                id="fullName"
                type="text"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="John Doe"
                required
                className="w-full bg-[#E7E0EC]/60 border-b border-[#49454F] rounded-t-lg px-4 py-2.5 placeholder-[#938F99] text-[#1C1B1F] focus:outline-none focus:border-[#6750A4] focus:ring-0 transition-all font-medium text-sm"
              />
            </div>

            <div>
              <label className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider mb-1.5" htmlFor="email">
                Email Address
              </label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="john@example.com"
                required
                className="w-full bg-[#E7E0EC]/60 border-b border-[#49454F] rounded-t-lg px-4 py-2.5 placeholder-[#938F99] text-[#1C1B1F] focus:outline-none focus:border-[#6750A4] focus:ring-0 transition-all font-medium text-sm"
              />
            </div>

            <div>
              <label className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider mb-1.5" htmlFor="password">
                Password
              </label>
              <input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="At least 6 characters"
                required
                className="w-full bg-[#E7E0EC]/60 border-b border-[#49454F] rounded-t-lg px-4 py-2.5 placeholder-[#938F99] text-[#1C1B1F] focus:outline-none focus:border-[#6750A4] focus:ring-0 transition-all font-medium text-sm"
              />
            </div>

            {/* Mobile Money Selection Row */}
            <div className="pt-2">
              <span className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider mb-2">Select Mobile Network</span>
              <div className="grid grid-cols-2 gap-3">
                <button
                  type="button"
                  onClick={() => setMomoNetwork("MTN")}
                  className={`py-2 px-3 rounded-xl font-bold text-sm transition-all border text-center ${
                    momoNetwork === "MTN"
                      ? "bg-[#FFFFD600] border-[#6750A4] text-black shadow-sm ring-2 ring-[#6750A4]/10"
                      : "bg-[#E7E0EC]/40 border-transparent text-[#49454F]"
                  }`}
                >
                  MTN MoMo
                </button>
                <button
                  type="button"
                  onClick={() => setMomoNetwork("VODAFONE")}
                  className={`py-2 px-3 rounded-xl font-bold text-sm transition-all border text-center ${
                    momoNetwork === "VODAFONE"
                      ? "bg-[#E60000] border-[#6750A4] text-white shadow-sm ring-2 ring-[#6750A4]/10"
                      : "bg-[#E7E0EC]/40 border-transparent text-[#49454F]"
                  }`}
                >
                  Vodafone Cash
                </button>
              </div>
            </div>

            {/* Select Gateway Routing */}
            <div className="space-y-1.5 pt-1">
              <label className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider">
                Select Gateway API Routing
              </label>
              <div className="grid grid-cols-2 gap-2">
                {["Paystack", "Hubtel", "Flutterwave", "ExpressPay"].map((gp) => (
                  <button
                    key={gp}
                    type="button"
                    onClick={() => setSelectedGateway(gp)}
                    className={`py-1.5 px-2 rounded-lg font-bold text-xs transition-all border text-center ${
                      selectedGateway === gp
                        ? "bg-[#6750A4] border-transparent text-white shadow-sm"
                        : "bg-[#E7E0EC]/40 border-transparent text-[#49454F] hover:bg-[#E7E0EC]/60"
                    }`}
                  >
                    {gp}
                  </button>
                ))}
                <button
                  type="button"
                  onClick={() => setSelectedGateway("DIRECT_API")}
                  className={`col-span-2 py-1.5 px-2 rounded-lg font-bold text-xs transition-all border text-center ${
                    selectedGateway === "DIRECT_API"
                      ? "bg-[#6750A4] border-transparent text-white shadow-sm"
                      : "bg-[#E7E0EC]/40 border-transparent text-[#49454F] hover:bg-[#E7E0EC]/60"
                  }`}
                >
                  Direct Operator MoMo API
                </button>
              </div>
              <p className="text-[10px] text-[#6750A4]/90 font-bold mt-0.5">
                {selectedGateway === "Paystack" && "Routes via Paystack: POST https://api.paystack.co/charge"}
                {selectedGateway === "Hubtel" && "Routes via Hubtel: POST https://api.hubtel.com/v1/receive"}
                {selectedGateway === "Flutterwave" && "Routes via Flutterwave: POST https://api.flutterwave.com/v3/charges"}
                {selectedGateway === "ExpressPay" && "Routes via ExpressPay: POST https://api.expresspaygh.com/v1/web/payment"}
                {selectedGateway === "DIRECT_API" && (momoNetwork === "MTN" ? "Direct MTN MoMo Protocol: POST sandbox.momodeveloper.mtn.com/collection/v1_0/requesttopay" : "Direct Vodafone Cash API: POST api.telecel.com.gh/v1/payments/requesttopay")}
              </p>
            </div>

            {/* Wallet input & Amount range */}
            <div className="grid grid-cols-12 gap-3 pt-1">
              <div className="col-span-12">
                <label className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider mb-1" htmlFor="momoNumber">
                  Wallet Number
                </label>
                <input
                  id="momoNumber"
                  type="text"
                  value={momoNumber}
                  onChange={(e) => setMomoNumber(e.target.value.replace(/\D/g, "").slice(0, 10))}
                  placeholder="e.g. 0241234567"
                  required
                  className="w-full bg-[#E7E0EC]/60 border-b border-[#49454F] rounded-t-lg px-4 py-2.5 placeholder-[#938F99] text-[#1C1B1F] focus:outline-none focus:border-[#6750A4] focus:ring-0 transition-all font-medium text-sm"
                />
              </div>

              <div className="col-span-12">
                <label className="block text-[#6750A4] text-xs font-bold uppercase tracking-wider mb-1" htmlFor="momoAmount">
                  Payment Amount (GHS 50 - 500)
                </label>
                <div className="relative">
                  <span className="absolute left-4 top-2.5 text-sm font-bold text-[#6750A4]">₵</span>
                  <input
                    id="momoAmount"
                    type="number"
                    min="50"
                    max="500"
                    step="0.01"
                    value={momoAmountNext}
                    onChange={(e) => setMomoAmountNext(e.target.value)}
                    required
                    className="w-full bg-[#E7E0EC]/60 border-b border-[#49454F] rounded-t-lg pl-8 pr-4 py-2.5 placeholder-[#938F99] text-[#1C1B1F] focus:outline-none focus:border-[#6750A4] focus:ring-0 transition-all font-bold text-sm"
                  />
                </div>
              </div>
            </div>

            {error && (
              <div className="p-3 bg-red-50 border border-red-200 text-red-700 text-xs rounded-xl flex items-center gap-2 font-medium">
                ⚠️ {error}
              </div>
            )}

            <button
              type="submit"
              disabled={loading}
              className="w-full bg-[#6750A4] hover:bg-[#4F378B] text-white font-bold text-base py-3.5 rounded-full transition-all disabled:opacity-50 disabled:pointer-events-none shadow-sm flex items-center justify-center gap-2 mt-4"
            >
              {loading ? (
                <span className="flex items-center justify-center gap-2">
                  <svg className="animate-spin h-5 w-5 text-white" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                  Processing wallet route...
                </span>
              ) : (
                <>Register & Pay GHS {momoAmountNext}</>
              )}
            </button>
          </form>

          <p className="text-[10px] text-[#938F99] uppercase tracking-[0.08em] font-bold text-center">
            Secured and Direct settled via Ghana MoMo Gateways
          </p>
        </div>
      </main>

      {/* Simulated Over the Air STK Push Modal Dialogue popup with styling */}
      {showPrompt && registeredData && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4 animate-fade-in">
          <div className="bg-[#1e1e24] text-white w-full max-w-sm rounded-[32px] overflow-hidden shadow-2xl border border-neutral-700 animate-scale-up">
            {/* Operator Theme Stripe Indicator */}
            <div
              className={`h-2.5 w-full ${
                registeredData.momoNetwork === "MTN" ? "bg-amber-400" : "bg-red-600"
              }`}
            ></div>

            {/* Simulated Phone display segment */}
            <div className="p-6 space-y-5">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span
                    className={`inline-block w-3 h-3 rounded-full ${
                      registeredData.momoNetwork === "MTN" ? "bg-amber-400" : "bg-red-600"
                    }`}
                  ></span>
                  <span className="font-extrabold text-[#F3F0F5] tracking-tight uppercase text-sm">
                    {registeredData.momoNetwork === "MTN" ? "MTN Mobile Money" : "Telecel / Vodafone Cash"}
                  </span>
                </div>
                <span className="text-[10px] text-zinc-400 bg-zinc-800 px-2 py-0.5 rounded-full font-bold">
                  STK Push Prompt
                </span>
              </div>

              <div className="space-y-3 bg-zinc-900/50 p-4 rounded-2xl border border-zinc-800">
                <p className="text-zinc-300 text-xs leading-relaxed">
                  Authentication request received on mobile number <strong className="text-white">{registeredData.momoNumber}</strong>.
                </p>
                <div className="h-[1px] bg-zinc-800"></div>
                <p className="text-zinc-300 text-xs font-semibold">
                  Authorize payment of <span className="text-white font-black text-sm">₵ {registeredData.momoAmount} GHS</span> to <span className="text-[#6750A4] font-black">Join the Team Inc.</span>?
                </p>
              </div>

              <div className="flex flex-col items-center justify-center py-4 space-y-4 text-center">
                {/* Visual pulse signal */}
                <div className="relative flex items-center justify-center">
                  <span className={`animate-ping absolute inline-flex h-12 w-12 rounded-full opacity-35 ${
                    registeredData.momoNetwork === "MTN" ? "bg-amber-400" : "bg-red-600"
                  }`}></span>
                  <div className={`relative rounded-full p-3 ${
                    registeredData.momoNetwork === "MTN" ? "bg-amber-400 text-black" : "bg-red-600 text-white"
                  }`}>
                    <svg className="h-6 w-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2.5" d="M12 18h.01M8 21h8a2 2 0 002-2V5a2 2 0 00-2-2H8a2 2 0 00-2 2v14a2 2 0 002 2z"></path>
                    </svg>
                  </div>
                </div>

                <div className="space-y-1">
                  <h4 className="text-sm font-extrabold text-[#F3F0F5]">Awaiting Handset PIN Approval</h4>
                  <p className="text-[11px] text-zinc-400 max-w-[240px]">
                    To complete registration, please unlock your physical handset, enter your Mobile Money PIN on the USSD overlay prompt, and click send.
                  </p>
                </div>

                <div className="w-full text-center space-y-1">
                  <p className="text-[10px] text-purple-400/90 font-semibold uppercase tracking-wider">
                    Listening for Direct Settlement Callback...
                  </p>
                  <div className="flex justify-center items-center gap-1.5">
                    <svg className="animate-spin h-3.5 w-3.5 text-[#6750A4]" fill="none" viewBox="0 0 24 24">
                      <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="3"></circle>
                      <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                    </svg>
                    <span className="text-[11px] font-bold text-zinc-400">Verifying live carrier status</span>
                  </div>
                </div>

                <p className="text-[10px] text-zinc-500 max-w-[200px] leading-tight pt-1">
                  If the prompt fails to show, please dial <strong className="text-zinc-400 font-bold">*170#</strong> or <strong className="text-zinc-400 font-bold">*110#</strong> to approve immediately.
                </p>
              </div>

              {paymentError && (
                <div className="p-2.5 bg-red-950/50 border border-red-900/40 text-red-200 text-xs rounded-xl font-medium">
                  ⚠️ {paymentError}
                </div>
              )}

              <div className="pt-2">
                <button
                  onClick={handleCancelPayment}
                  className="w-full bg-zinc-800 hover:bg-zinc-700 text-zinc-300 font-bold py-2.5 px-4 rounded-xl text-xs transition-all border border-zinc-700"
                >
                  Cancel Transaction
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Footer copyright */}
      <footer className="border-t border-[#E7E0EC] bg-[#FBF8FD] text-[#938F99] text-xs py-8 z-10">
        <div className="max-w-6xl mx-auto px-6 flex flex-col md:flex-row justify-between items-center gap-4">
          <p>© 2026 Join the Team Inc. All Rights Reserved. Managed globally under direct carrier settlement.</p>
          <div className="flex gap-6 font-medium">
            <a href="#" className="hover:text-[#6750A4]">Privacy Policy</a>
            <a href="#" className="hover:text-[#6750A4]">Billing Terms</a>
          </div>
        </div>
      </footer>
    </div>
  );
}
