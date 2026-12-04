import React, { useEffect, useState } from 'react';
import { ArrowLeftRight, CheckCircle2, AlertCircle, RefreshCw } from 'lucide-react';
import { accountApi, paymentApi, formatINR, formatDateTime } from '../api/client';

export default function TransferPage() {
  const [accounts, setAccounts] = useState([]);
  const [senderAccountNumber, setSenderAccountNumber] = useState('');
  const [receiverAccountNumber, setReceiverAccountNumber] = useState('');
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('');
  const [idempotencyKey, setIdempotencyKey] = useState(() => crypto.randomUUID());

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [receipt, setReceipt] = useState(null);

  const loadAccounts = async () => {
    try {
      const { data } = await accountApi.getMyAccounts();
      setAccounts(data);
      if (data.length > 0 && !senderAccountNumber) {
        setSenderAccountNumber(data[0].accountNumber);
      }
    } catch (err) {
      console.error('Failed to fetch accounts:', err);
    }
  };

  useEffect(() => {
    loadAccounts();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      const { data } = await paymentApi.transfer(
        {
          senderAccountNumber,
          receiverAccountNumber: receiverAccountNumber.trim(),
          amount: Number(amount),
          description: description.trim() || 'Fund transfer',
          idempotencyKey
        },
        idempotencyKey
      );
      setReceipt(data);
      await loadAccounts();
    } catch (err) {
      setError(err.response?.data?.message || 'Transfer request failed');
    } finally {
      setSubmitting(false);
    }
  };

  const startNewTransfer = () => {
    setReceipt(null);
    setError('');
    setReceiverAccountNumber('');
    setAmount('');
    setDescription('');
    setIdempotencyKey(crypto.randomUUID());
  };

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Money Transfer</h2>
        <p className="text-sm text-slate-500">
          Instant account-to-account transfer with fraud checks, double-entry ledger, and idempotency protection
        </p>
      </div>

      {error && (
        <div className="p-4 rounded-xl bg-red-50 border border-red-200 text-sm text-red-700 flex items-center gap-2">
          <AlertCircle className="w-4 h-4 shrink-0" />
          {error}
        </div>
      )}

      <div className="bg-white border border-slate-200 rounded-xl p-6 shadow-sm">
        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Sender Account</label>
            <select
              required
              value={senderAccountNumber}
              onChange={(e) => setSenderAccountNumber(e.target.value)}
              className="w-full px-3.5 py-2.5 border border-slate-300 rounded-lg text-sm bg-white"
            >
              {accounts.map((acc) => (
                <option key={acc.accountNumber} value={acc.accountNumber}>
                  {acc.accountNumber} — {acc.accountType} ({formatINR(acc.balance)}) [{acc.status}]
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">
              Receiver Account Number
            </label>
            <input
              required
              value={receiverAccountNumber}
              onChange={(e) => setReceiverAccountNumber(e.target.value)}
              placeholder="e.g., FIN1000000002"
              className="w-full px-3.5 py-2.5 border border-slate-300 rounded-lg text-sm font-mono"
            />
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Amount (INR)</label>
            <input
              type="number"
              step="0.01"
              min="1"
              required
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              placeholder="5000.00"
              className="w-full px-3.5 py-2.5 border border-slate-300 rounded-lg text-sm"
            />
            <p className="text-xs text-slate-400 mt-1">
              Fraud rules: ≥ ₹50,000 triggers REVIEW; &gt; ₹1,00,000 is REJECTED.
            </p>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Description</label>
            <input
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Invoice #402 / Rent / Dinner split"
              className="w-full px-3.5 py-2.5 border border-slate-300 rounded-lg text-sm"
            />
          </div>

          <div className="bg-slate-50 p-3 rounded-lg border border-slate-200 flex items-center justify-between">
            <div>
              <p className="text-[11px] font-semibold uppercase text-slate-500">Idempotency Key</p>
              <p className="text-xs font-mono text-slate-700">{idempotencyKey}</p>
            </div>
            <button
              type="button"
              onClick={() => setIdempotencyKey(crypto.randomUUID())}
              className="text-xs text-blue-600 hover:underline flex items-center gap-1"
            >
              <RefreshCw className="w-3.5 h-3.5" /> New Key
            </button>
          </div>

          <button
            type="submit"
            disabled={submitting || accounts.length === 0}
            className="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-slate-300 text-white font-medium py-3 rounded-lg text-sm flex items-center justify-center gap-2"
          >
            <ArrowLeftRight className="w-4 h-4" />
            {submitting ? 'Processing Transfer...' : 'Confirm & Transfer'}
          </button>
        </form>
      </div>

      {/* Transfer Confirmation Receipt */}
      {receipt && (
        <div
          className={`rounded-xl p-6 border shadow-sm ${
            receipt.status === 'COMPLETED'
              ? 'bg-emerald-50 border-emerald-200'
              : receipt.status === 'FLAGGED_REVIEW'
              ? 'bg-amber-50 border-amber-200'
              : 'bg-red-50 border-red-200'
          }`}
        >
          <div className="flex items-center justify-between mb-4">
            <div className="flex items-center gap-2">
              {receipt.status === 'COMPLETED' ? (
                <CheckCircle2 className="w-5 h-5 text-emerald-600" />
              ) : (
                <AlertCircle className="w-5 h-5 text-amber-600" />
              )}
              <h3 className="font-semibold text-slate-900">
                Transfer {receipt.status}
                {receipt.duplicateRequest && ' (Duplicate Request Ignored)'}
              </h3>
            </div>
            <button
              onClick={startNewTransfer}
              className="text-xs font-medium text-blue-700 hover:underline"
            >
              Start New Transfer
            </button>
          </div>

          <dl className="grid grid-cols-2 gap-y-2 text-sm">
            <dt className="text-slate-500">Transaction Reference</dt>
            <dd className="font-mono font-semibold text-slate-900">{receipt.transactionReference}</dd>

            <dt className="text-slate-500">From Account</dt>
            <dd className="font-mono text-slate-900">{receipt.senderAccountNumber}</dd>

            <dt className="text-slate-500">To Account</dt>
            <dd className="font-mono text-slate-900">{receipt.receiverAccountNumber}</dd>

            <dt className="text-slate-500">Amount</dt>
            <dd className="font-bold text-slate-900">{formatINR(receipt.amount)}</dd>

            <dt className="text-slate-500">Fraud Check</dt>
            <dd className="font-medium text-slate-900">{receipt.fraudDecision || 'N/A'}</dd>

            <dt className="text-slate-500">Timestamp</dt>
            <dd className="text-slate-700">{formatDateTime(receipt.createdAt)}</dd>

            {receipt.failureReason && (
              <>
                <dt className="text-slate-500">Reason</dt>
                <dd className="text-red-700 font-medium">{receipt.failureReason}</dd>
              </>
            )}
          </dl>
        </div>
      )}
    </div>
  );
}