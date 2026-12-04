import React, { useEffect, useState } from 'react';
import { Plus, Power, Landmark } from 'lucide-react';
import { accountApi, formatINR, formatDateTime } from '../api/client';

export default function AccountsPage() {
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [creating, setCreating] = useState(false);
  const [accountType, setAccountType] = useState('SAVINGS');
  const [initialDeposit, setInitialDeposit] = useState('10000');
  const [feedback, setFeedback] = useState(null);

  const loadAccounts = async () => {
    setLoading(true);
    try {
      const { data } = await accountApi.getMyAccounts();
      setAccounts(data);
    } catch (err) {
      setFeedback({ type: 'error', text: 'Failed to load accounts' });
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAccounts();
  }, []);

  const handleCreateAccount = async (e) => {
    e.preventDefault();
    setCreating(true);
    setFeedback(null);
    try {
      const { data } = await accountApi.createAccount({
        accountType,
        initialDeposit: Number(initialDeposit || 0)
      });
      setFeedback({
        type: 'success',
        text: `Created ${data.accountType} account ${data.accountNumber} with opening balance ${formatINR(data.balance)}`
      });
      setInitialDeposit('10000');
      await loadAccounts();
    } catch (err) {
      setFeedback({
        type: 'error',
        text: err.response?.data?.message || 'Could not create account'
      });
    } finally {
      setCreating(false);
    }
  };

  const toggleStatus = async (acc) => {
    const nextStatus = acc.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
    try {
      await accountApi.updateStatus(acc.accountNumber, nextStatus);
      await loadAccounts();
    } catch (err) {
      setFeedback({
        type: 'error',
        text: err.response?.data?.message || 'Failed to update account status'
      });
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Bank Accounts</h2>
        <p className="text-sm text-slate-500">Open new accounts, inspect balances, and manage account status</p>
      </div>

      {feedback && (
        <div
          className={`p-3.5 rounded-lg text-sm border ${
            feedback.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-red-50 border-red-200 text-red-700'
          }`}
        >
          {feedback.text}
        </div>
      )}

      {/* Open New Account Card */}
      <form
        onSubmit={handleCreateAccount}
        className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm flex flex-wrap items-end gap-4"
      >
        <div className="flex-1 min-w-[180px]">
          <label className="block text-xs font-medium text-slate-600 mb-1">Account Type</label>
          <select
            value={accountType}
            onChange={(e) => setAccountType(e.target.value)}
            className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm bg-white"
          >
            <option value="SAVINGS">SAVINGS</option>
            <option value="CURRENT">CURRENT</option>
          </select>
        </div>

        <div className="flex-1 min-w-[180px]">
          <label className="block text-xs font-medium text-slate-600 mb-1">Initial Deposit (INR)</label>
          <input
            type="number"
            min="0"
            step="0.01"
            value={initialDeposit}
            onChange={(e) => setInitialDeposit(e.target.value)}
            className="w-full px-3 py-2 border border-slate-300 rounded-lg text-sm"
          />
        </div>

        <button
          type="submit"
          disabled={creating}
          className="px-5 py-2 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white text-sm font-medium rounded-lg flex items-center gap-2"
        >
          <Plus className="w-4 h-4" />
          {creating ? 'Opening...' : 'Open Account'}
        </button>
      </form>

      {/* Account List */}
      {loading ? (
        <div className="text-slate-500 text-center py-10">Loading accounts...</div>
      ) : accounts.length === 0 ? (
        <div className="bg-white border border-slate-200 rounded-xl p-10 text-center text-slate-500">
          No bank accounts found. Use the form above to open your first account.
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
          {accounts.map((acc) => (
            <div key={acc.accountNumber} className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
              <div className="flex items-start justify-between mb-4">
                <div className="flex items-center gap-3">
                  <div className="w-10 h-10 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center">
                    <Landmark className="w-5 h-5" />
                  </div>
                  <div>
                    <p className="font-mono font-bold text-slate-900">{acc.accountNumber}</p>
                    <p className="text-xs text-slate-500">{acc.accountType} Account • {acc.currency}</p>
                  </div>
                </div>
                <span
                  className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                    acc.status === 'ACTIVE'
                      ? 'bg-emerald-100 text-emerald-700'
                      : 'bg-slate-200 text-slate-700'
                  }`}
                >
                  {acc.status}
                </span>
              </div>

              <div className="mb-5">
                <p className="text-xs text-slate-500">Available Balance</p>
                <p className="text-2xl font-bold text-slate-900 mt-0.5">{formatINR(acc.balance)}</p>
              </div>

              <div className="pt-4 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
                <span>Opened {formatDateTime(acc.createdAt)}</span>
                <button
                  onClick={() => toggleStatus(acc)}
                  className="flex items-center gap-1.5 font-medium text-slate-700 hover:text-blue-600"
                >
                  <Power className="w-3.5 h-3.5" />
                  {acc.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}