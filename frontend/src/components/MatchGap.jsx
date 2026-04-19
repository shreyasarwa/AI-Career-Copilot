export default function MatchGap({ analysis }) {
  if (!analysis) return null;

  const score = analysis.matchScore || 0;
  const reasoning = analysis.matchReasoning || '';
  const gaps = analysis.skillGaps || [];

  // Score ring
  const radius = 36;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference - (score / 100) * circumference;
  const scoreColor = score >= 70 ? 'var(--success)' : score >= 40 ? 'var(--warning)' : 'var(--danger)';

  const satisfied = gaps.filter((g) => g.status === 'SATISFIED');
  const partial = gaps.filter((g) => g.status === 'PARTIAL');
  const missing = gaps.filter((g) => g.status === 'MISSING');

  return (
    <div className="card fade-in">
      <div className="insight-section" style={{ marginBottom: 0 }}>
        <h3>Your Fit</h3>

        <div className="match-display">
          {/* Score Ring */}
          <div className="score-ring">
            <svg width="88" height="88">
              <circle cx="44" cy="44" r={radius} fill="none" stroke="var(--border-light)" strokeWidth="6" />
              <circle
                cx="44" cy="44" r={radius}
                fill="none"
                stroke={scoreColor}
                strokeWidth="6"
                strokeLinecap="round"
                strokeDasharray={circumference}
                strokeDashoffset={offset}
                style={{ transition: 'stroke-dashoffset 0.8s ease' }}
              />
            </svg>
            <span className="score-value">{score}<span className="score-unit">%</span></span>
          </div>

          {/* Reasoning */}
          <div className="match-reasoning">
            <p>{reasoning}</p>
          </div>
        </div>

        {/* Skill breakdown */}
        {gaps.length > 0 && (
          <div style={{ marginTop: 'var(--space-6)' }}>
            {satisfied.length > 0 && (
              <div style={{ marginBottom: 'var(--space-3)' }}>
                <p className="text-xs text-muted" style={{ marginBottom: 'var(--space-2)', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  ✓ What you have
                </p>
                <div className="skill-list">
                  {satisfied.map((g, i) => (
                    <span key={i} className="skill-pill satisfied">
                      <span className="dot"></span>
                      {g.skillName}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {partial.length > 0 && (
              <div style={{ marginBottom: 'var(--space-3)' }}>
                <p className="text-xs text-muted" style={{ marginBottom: 'var(--space-2)', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  ◐ Partial match
                </p>
                <div className="skill-list">
                  {partial.map((g, i) => (
                    <span key={i} className="skill-pill partial">
                      <span className="dot"></span>
                      {g.skillName}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {missing.length > 0 && (
              <div>
                <p className="text-xs text-muted" style={{ marginBottom: 'var(--space-2)', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  ✗ What's missing
                </p>
                <div className="skill-list">
                  {missing.map((g, i) => (
                    <span key={i} className="skill-pill missing">
                      <span className="dot"></span>
                      {g.skillName}
                    </span>
                  ))}
                </div>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
