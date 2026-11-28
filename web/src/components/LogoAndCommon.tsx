import React from 'react';

export const TypeNovaLogo: React.FC<{ compact?: boolean; showTagline?: boolean }> = ({
  compact = false,
  showTagline = false
}) => (
  <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
    <svg width={compact ? 30 : 38} height={compact ? 30 : 38} viewBox="0 0 64 64" fill="none" aria-hidden="true">
      <defs>
        <linearGradient id="tnLogoGrad" x1="8" y1="8" x2="56" y2="56" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#00F0FF" />
          <stop offset="55%" stopColor="#3B82F6" />
          <stop offset="100%" stopColor="#A855F7" />
        </linearGradient>
      </defs>
      <rect x="4" y="4" width="56" height="56" rx="14" fill="#070B18" stroke="url(#tnLogoGrad)" strokeWidth="3" />
      <rect x="13" y="17" width="38" height="30" rx="6" fill="#0D1428" stroke="#24335A" strokeWidth="2" />
      <path d="M22 26H34M28 26V40" stroke="#00F0FF" strokeWidth="3.5" strokeLinecap="round" />
      <rect x="38" y="25" width="4" height="15" rx="2" fill="#A855F7" />
    </svg>
    <div>
      <div
        className="tn-display"
        style={{
          fontSize: compact ? '1.1rem' : '1.35rem',
          fontWeight: 700,
          letterSpacing: '-0.02em',
          lineHeight: 1.1
        }}
      >
        <span>Type</span>
        <span style={{ color: 'var(--neon-cyan)' }}>Nova</span>
      </div>
      {showTagline && (
        <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)' }}>
          Master Your Speed. Level Up Your Skills.
        </div>
      )}
    </div>
  </div>
);

export const MetricPill: React.FC<{
  label: string;
  value: string | number;
  accent?: string;
}> = ({ label, value, accent = 'var(--neon-cyan)' }) => (
  <div className="tn-metric-pill">
    <div className="tn-metric-value" style={{ color: accent }}>
      {value}
    </div>
    <div className="tn-metric-label">{label}</div>
  </div>
);
