import React, { useEffect, useState } from 'react';
import { Users, Landmark, Activity, AlertTriangle, RefreshCw } from 'lucide-react';
import {
  userApi,
  accountApi,
  paymentApi,
  fraudApi,
  formatINR,
  formatDateTime
} from '../api/client';

export default function AdminDashboardPage() {
  const [customers, setCustomers] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [payments, setPayments] = useState([]);
  const [flagged, setFlagged] = useState([]);
  const [stats, setStats] = useState(null);
  const [activeTab, setActiveTab] = useState('customers');
  const [loading, setLoading] = useState(true);

  const loadAdminData = async () => {
    setLoading(true);
    try {
      const [custRes, accRes, payRes, statsRes, fraudRes] = await Promise.all([
        userApi.getAllCustomers(),
        accountApi.getAllAccounts(),
        paymentApi.getAllPayments(),
        paymentApi.getStats(),
        fraudApi.getAllFlagged()
      ]);
      setCustomers(custRes.data);
      setAccounts(accRes.data);
      setPayments(payRes.data);
      setStats(statsRes.data);
      setFlagged(fraudRes.data);
    } catch (err) {
      console.error('Failed to load admin metrics:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAdminData();
  }, []);

  if (loading) {
    return <div className="py-12 text-center text-slate-500">Loading admin portal...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Admin Operations Dashboard</h2>
          <p className="text-sm text-slate-500">Monitor customers, accounts, transactions, and fraud alerts</p>
        </div>
        <button
          onClick={loadAdminData}
          className="flex items-center gap-2 px-3.5 py-2 text-sm font-medium bg-white border border-slate-200 rounded-lg hover:bg-slate-50"
        >
          <RefreshCw className="w-4 h-4" /> Refresh
        </button>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 text-xs uppercase font-semibold">
            <span>Customers</span>
            <Users className="w-4 h-4 text-blue-600" />
          </div>
          <p className="text-2xl font-bold text-slate-900 mt-2">{customers.length}</p>
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 text-xs uppercase font-semibold">
            <span>Bank Accounts</span>
            <Landmark className="w-4 h-4 text-emerald-600" />
          </div>
          <p className="text-2xl font-bold text-slate-900 mt-2">{accounts.length}</p>
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 text-xs uppercase font-semibold">
            <span>Completed Volume</span>
            <Activity className="w-4 h-4 text-indigo-600" />
          </div>
          <p className="text-2xl font-bold text-slate-900 mt-2">
            {formatINR(stats?.totalCompletedVolume || 0)}
          </p>
          <p className="text-xs text-slate-500 mt-1">
            {stats?.completedTransactions || 0} completed / {stats?.failedTransactions || 0} failed
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-5 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 text-xs uppercase font-semibold">
            <span>Flagged Fraud</span>
            <AlertTriangle className="w-4 h-4 text-amber-500" />
          </div>
          <p className="text-2xl font-bold text-slate-900 mt-2">{flagged.length}</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="border-b border-slate-200 flex gap-6 text-sm font-medium">
        {[
          { id: 'customers', label: `Customers (${customers.length})` },
          { id: 'accounts', label: `Accounts (${accounts.length})` },
          { id: 'payments', label: `Payments (${payments.length})` },
          { id: 'fraud', label: `Flagged Alerts (${flagged.length})` }
        ].map((tab) => (
          <button
            key={tab.id}
            onClick={() => setActiveTab(tab.id)}
            className={`pb-3 border-b-2 transition-colors ${
              activeTab === tab.id
                ? 'border-blue-600 text-blue-600'
                : 'border-transparent text-slate-500 hover:text-slate-800'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Tab Content */}
      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-x-auto">
        {activeTab === 'customers' && (
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-5 py-3">User ID</th>
                <th className="px-5 py-3">Full Name</th>
                <th className="px-5 py-3">Email</th>
                <th className="px-5 py-3">Phone</th>
                <th className="px-5 py-3">KYC</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {customers.map((c) => (
                <tr key={c.userId}>
                  <td className="px-5 py-3 font-mono">{c.userId}</td>
                  <td className="px-5 py-3 font-medium text-slate-900">{c.fullName}</td>
                  <td className="px-5 py-3 text-slate-600">{c.email}</td>
                  <td className="px-5 py-3 text-slate-600">{c.phone || '-'}</td>
                  <td className="px-5 py-3">
                    <span className="px-2 py-0.5 text-xs font-semibold rounded bg-emerald-100 text-emerald-700">
                      {c.kycStatus}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {activeTab === 'accounts' && (
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-5 py-3">Account Number</th>
                <th className="px-5 py-3">Owner User ID</th>
                <th className="px-5 py-3">Type</th>
                <th className="px-5 py-3">Balance</th>
                <th className="px-5 py-3">Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {accounts.map((a) => (
                <tr key={a.accountNumber}>
                  <td className="px-5 py-3 font-mono font-medium">{a.accountNumber}</td>
                  <td className="px-5 py-3 font-mono">{a.userId}</td>
                  <td className="px-5 py-3">{a.accountType}</td>
                  <td className="px-5 py-3 font-semibold">{formatINR(a.balance)}</td>
                  <td className="px-5 py-3">{a.status}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {activeTab === 'payments' && (
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-5 py-3">Reference</th>
                <th className="px-5 py-3">From</th>
                <th className="px-5 py-3">To</th>
                <th className="px-5 py-3">Amount</th>
                <th className="px-5 py-3">Status</th>
                <th className="px-5 py-3">Timestamp</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {payments.map((p) => (
                <tr key={p.transactionReference}>
                  <td className="px-5 py-3 font-mono font-medium">{p.transactionReference}</td>
                  <td className="px-5 py-3 font-mono">{p.senderAccountNumber}</td>
                  <td className="px-5 py-3 font-mono">{p.receiverAccountNumber}</td>
                  <td className="px-5 py-3 font-semibold">{formatINR(p.amount)}</td>
                  <td className="px-5 py-3">{p.status}</td>
                  <td className="px-5 py-3 text-slate-500">{formatDateTime(p.createdAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        {activeTab === 'fraud' && (
          <table className="w-full text-left text-sm">
            <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500">
              <tr>
                <th className="px-5 py-3">Reference</th>
                <th className="px-5 py-3">Sender Account</th>
                <th className="px-5 py-3">Amount</th>
                <th className="px-5 py-3">Decision</th>
                <th className="px-5 py-3">Risk Score</th>
                <th className="px-5 py-3">Reason</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {flagged.map((f) => (
                <tr key={f.id}>
                  <td className="px-5 py-3 font-mono font-medium">{f.paymentReference}</td>
                  <td className="px-5 py-3 font-mono">{f.senderAccountNumber}</td>
                  <td className="px-5 py-3 font-semibold">{formatINR(f.amount)}</td>
                  <td className="px-5 py-3 font-semibold text-amber-700">{f.decision}</td>
                  <td className="px-5 py-3">{f.riskScore}</td>
                  <td className="px-5 py-3 text-slate-600">{f.reason}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}