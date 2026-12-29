import { IconAlert, IconCheck, IconX } from "./Icons";

export default function ToastContainer({ toasts, onDismiss }) {
  if (!toasts || toasts.length === 0) return null;

  return (
    <div className="toast-stack" aria-live="polite">
      {toasts.map((t) => (
        <div key={t.id} className={`toast ${t.type}`} role="status">
          <span
            style={{
              color:
                t.type === "error"
                  ? "var(--danger)"
                  : t.type === "warning"
                  ? "var(--warning)"
                  : "var(--emerald)",
              marginTop: 1,
            }}
          >
            {t.type === "success" ? <IconCheck size={17} /> : <IconAlert size={17} />}
          </span>
          <span className="toast-text">{t.text}</span>
          <button
            type="button"
            className="toast-close"
            onClick={() => onDismiss(t.id)}
            aria-label="Tutup notifikasi"
          >
            <IconX size={15} />
          </button>
        </div>
      ))}
    </div>
  );
}