import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Wallet,
  ArrowUpRight,
  Bell,
  AlertTriangle,
  Send,
  CheckCircle2,
  RefreshCw
} from 'lucide-react';
import {
  accountApi,
  paymentApi,
  notificationApi,
  fraudApi,
  formatINR,
  formatDateTime
} from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function DashboardPage() {
  const { user } = useAuth();

  const [accounts, setAccounts] = useState([]);
  const [payments, setPayments] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [flagged, setFlagged] = useState([]);
  const [loading, setLoading] = useState(true);

  const [quickForm, setQuickForm] = useState({
    senderAccountNumber: '',
    receiverAccountNumber: '',
    amount: '',
    description: 'Quick transfer'
  });
  const [quickStatus, setQuickStatus] = useState(null);
  const [sending, setSending] = useState(false);

  const loadDashboard = async () => {
    setLoading(true);
    try {
      const [accRes, payRes, notifRes, fraudRes] = await Promise.all([
        accountApi.getMyAccounts(),
        paymentApi.getMyPayments(),
        notificationApi.getMyNotifications(),
        fraudApi.getMyFlagged()
      ]);
      setAccounts(accRes.data);
      setPayments(payRes.data);
      setNotifications(notifRes.data);
      setFlagged(fraudRes.data);

      if (accRes.data.length > 0 && !quickForm.senderAccountNumber) {
        setQuickForm((prev) => ({
          ...prev,
          senderAccountNumber: accRes.data[0].accountNumber
        }));
      }
    } catch (err) {
      console.error('Failed to load dashboard data:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const totalBalance = accounts.reduce((sum, acc) => sum + Number(acc.balance || 0), 0);

  const handleQuickTransfer = async (e) => {
    e.preventDefault();
    setQuickStatus(null);
    setSending(true);
    try {
      const idemKey = crypto.randomUUID();
      const { data } = await paymentApi.transfer(
        {
          senderAccountNumber: quickForm.senderAccountNumber,
          receiverAccountNumber: quickForm.receiverAccountNumber,
          amount: Number(quickForm.amount),
          description: quickForm.description,
          idempotencyKey: idemKey
        },
        idemKey
      );
      if (data.status === 'COMPLETED') {
        setQuickStatus({ type: 'success', text: `Transfer ${data.transactionReference} completed.` });
        setQuickForm((prev) => ({ ...prev, receiverAccountNumber: '', amount: '' }));
      } else {
        setQuickStatus({
          type: 'error',
          text: `${data.status}: ${data.failureReason || 'Transfer could not be completed'}`
        });
      }
      await loadDashboard();
    } catch (err) {
      setQuickStatus({
        type: 'error',
        text: err.response?.data?.message || 'Quick transfer failed'
      });
    } finally {
      setSending(false);
    }
  };

  const handleMarkRead = async (id) => {
    try {
      await notificationApi.markAsRead(id);
      setNotifications((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    } catch (err) {
      console.error('Failed to mark read:', err);
    }
  };

  if (loading) {
    return <div className="text-slate-500 py-12 text-center">Loading banking dashboard...</div>;
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Welcome back, {user?.fullName}</h2>
          <p className="text-sm text-slate-500">Overview of your accounts, balances, and recent activity</p>
        </div>
        <button
          onClick={loadDashboard}
          className="flex items-center gap-2 px-3.5 py-2 text-sm font-medium bg-white border border-slate-200 rounded-lg hover:bg-slate-50 text-slate-700"
        >
          <RefreshCw className="w-4 h-4" />
          Refresh
        </button>
      </div>

      {/* Summary Row */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
        <div className="bg-slate-900 text-white rounded-xl p-6 shadow-sm">
          <div className="flex items-center justify-between text-slate-400 text-sm mb-2">
            <span>Total Balance</span>
            <Wallet className="w-5 h-5 text-blue-400" />
          </div>
          <p className="text-3xl font-bold tracking-tight">{formatINR(totalBalance)}</p>
          <p className="text-xs text-slate-400 mt-2">
            Across {accounts.length} active account{accounts.length === 1 ? '' : 's'}
          </p>
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 text-sm mb-2">
            <span>Total Transactions</span>
            <ArrowUpRight className="w-5 h-5 text-emerald-600" />
          </div>
          <p className="text-3xl font-bold text-slate-900">{payments.length}</p>
          <Link to="/transactions" className="text-xs text-blue-600 font-medium hover:underline mt-2 inline-block">
            View transaction history →
          </Link>
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <div className="flex items-center justify-between text-slate-500 text-sm mb-2">
            <span>Security & Alerts</span>
            <AlertTriangle className="w-5 h-5 text-amber-500" />
          </div>
          <p className="text-3xl font-bold text-slate-900">{flagged.length}</p>
          <p className="text-xs text-slate-500 mt-2">
            {notifications.filter((n) => !n.read).length} unread notification(s)
          </p>
        </div>
      </div>

      {/* Accounts + Quick Transfer */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-semibold text-slate-900">Your Accounts</h3>
            <Link to="/accounts" className="text-sm text-blue-600 font-medium hover:underline">
              Manage Accounts
            </Link>
          </div>
          {accounts.length === 0 ? (
            <div className="text-center py-8 bg-slate-50 rounded-lg border border-dashed border-slate-300">
              <p className="text-sm text-slate-600 mb-3">You do not have a bank account yet.</p>
              <Link
                to="/accounts"
                className="inline-block px-4 py-2 bg-blue-600 text-white text-sm font-medium rounded-lg hover:bg-blue-700"
              >
                Open Savings Account
              </Link>
            </div>
          ) : (
            <div className="space-y-3">
              {accounts.map((acc) => (
                <div
                  key={acc.accountNumber}
                  className="flex items-center justify-between p-4 rounded-lg border border-slate-100 bg-slate-50"
                >
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-mono text-sm font-semibold text-slate-900">
                        {acc.accountNumber}
                      </span>
                      <span
                        className={`text-[11px] font-semibold px-2 py-0.5 rounded-full ${
                          acc.status === 'ACTIVE'
                            ? 'bg-emerald-100 text-emerald-700'
                            : 'bg-slate-200 text-slate-600'
                        }`}
                      >
                        {acc.status}
                      </span>
                    </div>
                    <p className="text-xs text-slate-500 mt-0.5">{acc.accountType} Account</p>
                  </div>
                  <p className="text-lg font-bold text-slate-900">{formatINR(acc.balance)}</p>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Quick Transfer Widget */}
        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <div className="flex items-center gap-2 mb-4">
            <Send className="w-4 h-4 text-blue-600" />
            <h3 className="text-base font-semibold text-slate-900">Quick Transfer</h3>
          </div>

          {quickStatus && (
            <div
              className={`mb-3 p-2.5 rounded-lg text-xs ${
                quickStatus.type === 'success'
                  ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                  : 'bg-red-50 text-red-700 border border-red-200'
              }`}
            >
              {quickStatus.text}
            </div>
          )}

          <form onSubmit={handleQuickTransfer} className="space-y-3">
            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">From Account</label>
              <select
                required
                value={quickForm.senderAccountNumber}
                onChange={(e) =>
                  setQuickForm((prev) => ({ ...prev, senderAccountNumber: e.target.value }))
                }
                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm bg-white"
              >
                {accounts.map((a) => (
                  <option key={a.accountNumber} value={a.accountNumber}>
                    {a.accountNumber} ({formatINR(a.balance)})
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">To Account Number</label>
              <input
                required
                value={quickForm.receiverAccountNumber}
                onChange={(e) =>
                  setQuickForm((prev) => ({ ...prev, receiverAccountNumber: e.target.value }))
                }
                placeholder="FIN1000000002"
                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm"
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-600 mb-1">Amount (INR)</label>
              <input
                type="number"
                step="0.01"
                min="1"
                required
                value={quickForm.amount}
                onChange={(e) => setQuickForm((prev) => ({ ...prev, amount: e.target.value }))}
                placeholder="5000"
                className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm"
              />
            </div>

            <button
              type="submit"
              disabled={sending || accounts.length === 0}
              className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-slate-300 text-white text-sm font-medium py-2.5 rounded-lg transition-colors"
            >
              {sending ? 'Processing...' : 'Send Money'}
            </button>
          </form>
        </div>
      </div>

      {/* Recent Transactions & Notifications */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-semibold text-slate-900">Recent Transactions</h3>
            <Link to="/transactions" className="text-xs text-blue-600 font-medium hover:underline">
              View All
            </Link>
          </div>
          {payments.length === 0 ? (
            <p className="text-sm text-slate-500 py-6 text-center">No transactions recorded yet.</p>
          ) : (
            <div className="divide-y divide-slate-100">
              {payments.slice(0, 5).map((tx) => {
                const isDebit = tx.senderUserId === user?.userId;
                return (
                  <div key={tx.transactionReference} className="py-3 flex items-center justify-between">
                    <div>
                      <p className="text-sm font-medium text-slate-900">
                        {isDebit ? `To ${tx.receiverAccountNumber}` : `From ${tx.senderAccountNumber}`}
                      </p>
                      <p className="text-xs text-slate-500">
                        {tx.transactionReference} • {formatDateTime(tx.createdAt)}
                      </p>
                    </div>
                    <div className="text-right">
                      <p className={`text-sm font-semibold ${isDebit ? 'text-slate-900' : 'text-emerald-600'}`}>
                        {isDebit ? '-' : '+'}
                        {formatINR(tx.amount)}
                      </p>
                      <span
                        className={`text-[11px] font-medium px-2 py-0.5 rounded-full ${
                          tx.status === 'COMPLETED'
                            ? 'bg-emerald-50 text-emerald-700'
                            : tx.status === 'FLAGGED_REVIEW'
                            ? 'bg-amber-50 text-amber-700'
                            : 'bg-red-50 text-red-700'
                        }`}
                      >
                        {tx.status}
                      </span>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
          <div className="flex items-center gap-2 mb-4">
            <Bell className="w-4 h-4 text-blue-600" />
            <h3 className="text-base font-semibold text-slate-900">Notifications</h3>
          </div>
          {notifications.length === 0 ? (
            <p className="text-sm text-slate-500 py-6 text-center">No notifications yet.</p>
          ) : (
            <div className="space-y-3 max-h-72 overflow-y-auto pr-1">
              {notifications.slice(0, 8).map((n) => (
                <div
                  key={n.id}
                  className={`p-3 rounded-lg border text-sm ${
                    n.read ? 'bg-white border-slate-100' : 'bg-blue-50/50 border-blue-200'
                  }`}
                >
                  <div className="flex items-start justify-between gap-2">
                    <p className="font-medium text-slate-900">{n.title}</p>
                    {!n.read && (
                      <button
                        onClick={() => handleMarkRead(n.id)}
                        className="text-xs text-blue-600 hover:underline flex items-center gap-1 shrink-0"
                      >
                        <CheckCircle2 className="w-3.5 h-3.5" /> Read
                      </button>
                    )}
                  </div>
                  <p className="text-xs text-slate-600 mt-1">{n.message}</p>
                  <p className="text-[11px] text-slate-400 mt-1">{formatDateTime(n.createdAt)}</p>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Flagged Transactions Section */}
      {flagged.length > 0 && (
        <div className="bg-amber-50 border border-amber-200 rounded-xl p-5">
          <div className="flex items-center gap-2 mb-3">
            <AlertTriangle className="w-5 h-5 text-amber-600" />
            <h3 className="text-sm font-semibold text-amber-900">Flagged Transactions (Fraud Detection)</h3>
          </div>
          <div className="space-y-2">
            {flagged.map((item) => (
              <div
                key={item.id}
                className="bg-white rounded-lg p-3 border border-amber-200 flex items-center justify-between text-sm"
              >
                <div>
                  <span className="font-mono font-semibold text-slate-900">{item.paymentReference}</span>
                  <span className="mx-2 text-slate-400">•</span>
                  <span className="text-slate-700">{item.reason}</span>
                </div>
                <div className="flex items-center gap-3">
                  <span className="font-semibold text-slate-900">{formatINR(item.amount)}</span>
                  <span className="px-2 py-0.5 rounded text-xs font-semibold bg-amber-100 text-amber-800">
                    {item.decision}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}