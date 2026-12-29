import { IconInbox } from "./Icons";

export default function EmptyState({ title, description }) {
  return (
    <div className="empty-box">
      <div className="empty-icon">
        <IconInbox size={22} />
      </div>
      <div className="empty-title">{title}</div>
      {description && <div className="empty-desc">{description}</div>}
    </div>
  );
}