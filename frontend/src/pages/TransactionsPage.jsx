import React, { useEffect, useState } from 'react';
import { Eye, X, BookOpen } from 'lucide-react';
import { paymentApi, ledgerApi, formatINR, formatDateTime } from '../api/client';

export default function TransactionsPage() {
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedTx, setSelectedTx] = useState(null);
  const [ledgerData, setLedgerData] = useState(null);

  useEffect(() => {
    const load = async () => {
      try {
        const { data } = await paymentApi.getMyPayments();
        setPayments(data);
      } catch (err) {
        console.error('Failed to load payments:', err);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, []);

  const openDetails = async (tx) => {
    setSelectedTx(tx);
    setLedgerData(null);
    if (tx.status === 'COMPLETED') {
      try {
        const { data } = await ledgerApi.getByReference(tx.transactionReference);
        setLedgerData(data);
      } catch (err) {
        console.error('Could not load ledger details:', err);
      }
    }
  };

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-slate-900">Transaction History</h2>
        <p className="text-sm text-slate-500">Inspect payment status, fraud decisions, and double-entry ledger records</p>
      </div>

      <div className="bg-white border border-slate-200 rounded-xl shadow-sm overflow-hidden">
        {loading ? (
          <div className="py-12 text-center text-slate-500">Loading transactions...</div>
        ) : payments.length === 0 ? (
          <div className="py-12 text-center text-slate-500">No transactions found.</div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50 border-b border-slate-200 text-xs uppercase text-slate-500">
                <tr>
                  <th className="px-5 py-3.5">Transaction ID</th>
                  <th className="px-5 py-3.5">Sender</th>
                  <th className="px-5 py-3.5">Receiver</th>
                  <th className="px-5 py-3.5">Amount</th>
                  <th className="px-5 py-3.5">Date</th>
                  <th className="px-5 py-3.5">Status</th>
                  <th className="px-5 py-3.5 text-right">Details</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {payments.map((tx) => (
                  <tr key={tx.transactionReference} className="hover:bg-slate-50">
                    <td className="px-5 py-3.5 font-mono font-medium text-slate-900">
                      {tx.transactionReference}
                    </td>
                    <td className="px-5 py-3.5 font-mono text-slate-700">{tx.senderAccountNumber}</td>
                    <td className="px-5 py-3.5 font-mono text-slate-700">{tx.receiverAccountNumber}</td>
                    <td className="px-5 py-3.5 font-semibold text-slate-900">{formatINR(tx.amount)}</td>
                    <td className="px-5 py-3.5 text-slate-500">{formatDateTime(tx.createdAt)}</td>
                    <td className="px-5 py-3.5">
                      <span
                        className={`px-2.5 py-0.5 rounded-full text-xs font-semibold ${
                          tx.status === 'COMPLETED'
                            ? 'bg-emerald-100 text-emerald-700'
                            : tx.status === 'FLAGGED_REVIEW'
                            ? 'bg-amber-100 text-amber-800'
                            : 'bg-red-100 text-red-700'
                        }`}
                      >
                        {tx.status}
                      </span>
                    </td>
                    <td className="px-5 py-3.5 text-right">
                      <button
                        onClick={() => openDetails(tx)}
                        className="inline-flex items-center gap-1 text-blue-600 hover:text-blue-800 font-medium text-xs"
                      >
                        <Eye className="w-3.5 h-3.5" /> View
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Payment & Ledger Details Modal */}
      {selectedTx && (
        <div className="fixed inset-0 bg-slate-900/50 flex items-center justify-center p-4 z-50">
          <div className="bg-white rounded-2xl max-w-xl w-full p-6 shadow-2xl space-y-5">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div>
                <h3 className="text-lg font-bold text-slate-900">Payment Details</h3>
                <p className="text-xs font-mono text-slate-500">{selectedTx.transactionReference}</p>
              </div>
              <button
                onClick={() => setSelectedTx(null)}
                className="p-1.5 rounded-lg hover:bg-slate-100 text-slate-500"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <dl className="grid grid-cols-2 gap-3 text-sm">
              <div>
                <dt className="text-xs text-slate-500">Sender Account</dt>
                <dd className="font-mono font-medium text-slate-900">{selectedTx.senderAccountNumber}</dd>
              </div>
              <div>
                <dt className="text-xs text-slate-500">Receiver Account</dt>
                <dd className="font-mono font-medium text-slate-900">{selectedTx.receiverAccountNumber}</dd>
              </div>
              <div>
                <dt className="text-xs text-slate-500">Amount</dt>
                <dd className="font-bold text-slate-900">{formatINR(selectedTx.amount)}</dd>
              </div>
              <div>
                <dt className="text-xs text-slate-500">Status / Fraud Decision</dt>
                <dd className="font-medium text-slate-900">
                  {selectedTx.status} ({selectedTx.fraudDecision || 'N/A'})
                </dd>
              </div>
              <div>
                <dt className="text-xs text-slate-500">Description</dt>
                <dd className="text-slate-700">{selectedTx.description || '-'}</dd>
              </div>
              <div>
                <dt className="text-xs text-slate-500">Idempotency Key</dt>
                <dd className="font-mono text-xs text-slate-600 break-all">{selectedTx.idempotencyKey}</dd>
              </div>
              {selectedTx.failureReason && (
                <div className="col-span-2">
                  <dt className="text-xs text-slate-500">Failure / Flag Reason</dt>
                  <dd className="text-red-700 text-sm">{selectedTx.failureReason}</dd>
                </div>
              )}
            </dl>

            {ledgerData && ledgerData.entries && ledgerData.entries.length > 0 && (
              <div className="pt-4 border-t border-slate-100">
                <div className="flex items-center justify-between mb-2">
                  <div className="flex items-center gap-1.5 text-xs font-semibold uppercase text-slate-600">
                    <BookOpen className="w-4 h-4 text-blue-600" />
                    Double-Entry Ledger
                  </div>
                  <span className="text-xs font-semibold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded">
                    {ledgerData.balanced ? 'Balanced' : 'Unbalanced'}
                  </span>
                </div>
                <table className="w-full text-xs border border-slate-200 rounded-lg overflow-hidden">
                  <thead className="bg-slate-50 text-slate-500">
                    <tr>
                      <th className="px-3 py-2 text-left">Account</th>
                      <th className="px-3 py-2 text-left">Type</th>
                      <th className="px-3 py-2 text-right">Amount</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-100">
                    {ledgerData.entries.map((entry) => (
                      <tr key={entry.id}>
                        <td className="px-3 py-2 font-mono">{entry.accountNumber}</td>
                        <td className="px-3 py-2 font-semibold">{entry.entryType}</td>
                        <td className="px-3 py-2 text-right font-medium">{formatINR(entry.amount)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}