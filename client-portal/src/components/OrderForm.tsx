"use client";

import { useState } from "react";
import { Send, MapPin, Package, User, Mail, Truck, AlertCircle, CheckCircle2 } from "lucide-react";

interface OrderFormProps {
  onOrderSubmitted: (orderId: string) => void;
}

const inputBase =
  "w-full bg-slate-50 border border-slate-200 rounded-lg px-3.5 py-2.5 text-slate-800 text-sm font-medium " +
  "focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 focus:bg-white transition-all shadow-sm " +
  "placeholder-slate-400 font-sans";

const labelBase = "block text-[11px] font-bold uppercase tracking-wider text-slate-600 mb-2";

export default function OrderForm({ onOrderSubmitted }: OrderFormProps) {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [formData, setFormData] = useState({
    clientName: "John Doe",
    clientEmail: "john@techcity.com",
    deliveryAddress: "123 Main St, Tech City",
    packageCount: 2,
    totalWeightKg: 15.5,
    availableVehicles: "VH-001, VH-002",
  });

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    setError("");
    setSuccess("");
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    setSuccess("");

    const orderId = `ORD-${Math.floor(Math.random() * 90000 + 10000)}`;

    const payload = {
      orderId,
      clientName: formData.clientName,
      clientEmail: formData.clientEmail,
      deliveryAddress: formData.deliveryAddress,
      packageCount: Number(formData.packageCount),
      totalWeightKg: Number(formData.totalWeightKg),
      availableVehicles: formData.availableVehicles.split(",").map((v) => v.trim()),
    };

    try {
      const response = await fetch("/api/orders", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!response.ok) throw new Error(`Server error ${response.status}`);

      setSuccess(orderId);
      onOrderSubmitted(orderId);
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Failed to submit order.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">

      {/* Form Header */}
      <div className="px-6 py-5 border-b border-slate-100 flex items-center justify-between bg-slate-50/50">
        <div>
          <h2 className="text-base font-extrabold text-slate-900 tracking-tight flex items-center gap-2">
            Create Order
          </h2>
          <p className="text-xs text-slate-500 font-medium mt-1">Enter shipment details below</p>
        </div>
        {success && (
          <span className="inline-flex items-center gap-1.5 text-xs font-bold bg-emerald-50 text-emerald-700 px-3 py-1 rounded-full border border-emerald-200">
            <CheckCircle2 size={14} /> Created
          </span>
        )}
      </div>

      <form onSubmit={handleSubmit} className="p-6 space-y-5">

        {/* Error Alert */}
        {error && (
          <div className="flex items-start gap-2 bg-red-50 border border-red-200 rounded-xl px-4 py-3">
            <AlertCircle size={16} className="text-red-600 mt-0.5" />
            <p className="text-sm text-red-800 font-medium leading-snug">{error}</p>
          </div>
        )}

        {/* Row 1 */}
        <div className="space-y-4">
          <div>
            <label className={labelBase}>
              <span className="flex items-center gap-2"><User size={14} className="text-slate-400" />Client Name</span>
            </label>
            <input required type="text" name="clientName" value={formData.clientName}
              onChange={handleChange} className={inputBase} />
          </div>
          <div>
            <label className={labelBase}>
              <span className="flex items-center gap-2"><Mail size={14} className="text-slate-400" />Email Address</span>
            </label>
            <input required type="email" name="clientEmail" value={formData.clientEmail}
              onChange={handleChange} className={inputBase} />
          </div>
        </div>

        {/* Row 2 */}
        <div>
          <label className={labelBase}>
            <span className="flex items-center gap-2"><MapPin size={14} className="text-slate-400" />Destination</span>
          </label>
          <input required type="text" name="deliveryAddress" value={formData.deliveryAddress}
            onChange={handleChange} className={inputBase} />
        </div>

        {/* Row 3 */}
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className={labelBase}>
              <span className="flex items-center gap-2"><Package size={14} className="text-slate-400" />Total Packages</span>
            </label>
            <input required type="number" name="packageCount" min="1" value={formData.packageCount}
              onChange={handleChange} className={inputBase} />
          </div>
          <div>
            <label className={labelBase}>
              <span className="flex items-center gap-2"><span className="font-bold text-slate-400 text-[10px] bg-slate-100 rounded px-1 py-0.5 border border-slate-200">KG</span>Weight</span>
            </label>
            <input required type="number" name="totalWeightKg" step="0.1" min="0.1" value={formData.totalWeightKg}
              onChange={handleChange} className={inputBase} />
          </div>
        </div>

        {/* Row 4 */}
        <div>
          <label className={labelBase}>
            <span className="flex items-center gap-2"><Truck size={14} className="text-slate-400" />Preferred Vehicles</span>
          </label>
          <input required type="text" name="availableVehicles" value={formData.availableVehicles}
            onChange={handleChange} className={inputBase} />
        </div>

        {/* Submit */}
        <button
          type="submit"
          disabled={loading}
          className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-slate-200 disabled:text-slate-400 disabled:shadow-none
            text-white font-bold py-3.5 px-4 rounded-xl transition-all shadow-md mt-4
            flex items-center justify-center gap-2 cursor-pointer disabled:cursor-not-allowed"
        >
          {loading ? (
            <span className="flex items-center gap-2">
              <svg className="animate-spin w-5 h-5" viewBox="0 0 24 24" fill="none">
                <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
                <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v4l3-3-3-3v4a8 8 0 00-8 8z" />
              </svg>
              Processing...
            </span>
          ) : (
            <span className="flex items-center gap-2">
              <Send size={18} />
              Submit Order
            </span>
          )}
        </button>
      </form>
    </div>
  );
}
