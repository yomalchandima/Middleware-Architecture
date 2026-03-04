"use client";

import { useState } from "react";
import { Send, MapPin, Package, User, Mail, Truck } from "lucide-react";

interface OrderFormProps {
  onOrderSubmitted: (orderId: string) => void;
}

export default function OrderForm({ onOrderSubmitted }: OrderFormProps) {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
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
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    // Generate random order ID
    const orderId = `ORD-${Math.floor(Math.random() * 10000)}`;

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

      if (!response.ok) {
        throw new Error("Failed to submit order.");
      }

      onOrderSubmitted(orderId);

    } catch (err: any) {
      setError(err.message || "An error occurred.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="bg-slate-900/50 backdrop-blur-md rounded-2xl border border-slate-700/50 p-6 shadow-2xl relative overflow-hidden group">
      <div className="absolute inset-0 bg-gradient-to-br from-indigo-500/10 to-purple-500/10 opacity-0 group-hover:opacity-100 transition-opacity duration-500 pointer-events-none" />

      <h2 className="text-2xl font-semibold mb-6 text-slate-100 flex items-center gap-2">
        <Package className="text-indigo-400" />
        New Delivery Order
      </h2>

      {error && (
        <div className="bg-red-500/10 border border-red-500/50 text-red-200 p-3 rounded-lg mb-4 text-sm">
          {error}
        </div>
      )}

      <form onSubmit={handleSubmit} className="space-y-4 relative z-10">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="space-y-1">
            <label className="text-sm text-slate-400 flex items-center gap-1">
              <User size={14} /> Client Name
            </label>
            <input
              required
              type="text"
              name="clientName"
              value={formData.clientName}
              onChange={handleChange}
              className="w-full bg-slate-800/50 border border-slate-700 rounded-lg px-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all placeholder-slate-500"
              placeholder="e.g. Jane Smith"
            />
          </div>

          <div className="space-y-1">
            <label className="text-sm text-slate-400 flex items-center gap-1">
              <Mail size={14} /> Email
            </label>
            <input
              required
              type="email"
              name="clientEmail"
              value={formData.clientEmail}
              onChange={handleChange}
              className="w-full bg-slate-800/50 border border-slate-700 rounded-lg px-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all placeholder-slate-500"
              placeholder="jane@example.com"
            />
          </div>
        </div>

        <div className="space-y-1">
          <label className="text-sm text-slate-400 flex items-center gap-1">
            <MapPin size={14} /> Delivery Address
          </label>
          <input
            required
            type="text"
            name="deliveryAddress"
            value={formData.deliveryAddress}
            onChange={handleChange}
            className="w-full bg-slate-800/50 border border-slate-700 rounded-lg px-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all placeholder-slate-500"
            placeholder="Full delivery address"
          />
        </div>

        <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
          <div className="space-y-1">
            <label className="text-sm text-slate-400 flex items-center gap-1">
              <Package size={14} /> Packages
            </label>
            <input
              required
              type="number"
              min="1"
              name="packageCount"
              value={formData.packageCount}
              onChange={handleChange}
              className="w-full bg-slate-800/50 border border-slate-700 rounded-lg px-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all"
            />
          </div>

          <div className="space-y-1">
            <label className="text-sm text-slate-400 flex items-center gap-1">
              <span className="text-xs font-bold text-slate-400 border border-slate-400 rounded-sm px-1">kg</span> Weight
            </label>
            <input
              required
              type="number"
              step="0.1"
              min="0.1"
              name="totalWeightKg"
              value={formData.totalWeightKg}
              onChange={handleChange}
              className="w-full bg-slate-800/50 border border-slate-700 rounded-lg px-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all"
            />
          </div>

          <div className="space-y-1 md:col-span-1 col-span-2">
            <label className="text-sm text-slate-400 flex items-center gap-1">
              <Truck size={14} /> Preferred Vehicles
            </label>
            <input
              required
              type="text"
              name="availableVehicles"
              value={formData.availableVehicles}
              onChange={handleChange}
              className="w-full bg-slate-800/50 border border-slate-700 rounded-lg px-4 py-2 text-slate-200 focus:outline-none focus:ring-2 focus:ring-indigo-500 transition-all"
              placeholder="VH-001, VH-002"
            />
          </div>
        </div>

        <button
          type="submit"
          disabled={loading}
          className="w-full mt-6 bg-indigo-600 hover:bg-indigo-500 text-white font-medium py-3 px-4 rounded-xl transition-all shadow-[0_0_20px_rgba(79,70,229,0.3)] hover:shadow-[0_0_30px_rgba(79,70,229,0.5)] flex items-center justify-center gap-2 group cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {loading ? (
            <span className="animate-pulse">Processing via ESB...</span>
          ) : (
            <>
              Submit Order <Send size={18} className="group-hover:translate-x-1 transition-transform" />
            </>
          )}
        </button>
      </form>
    </div>
  );
}
