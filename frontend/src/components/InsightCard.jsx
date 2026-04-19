export default function InsightCard({ job, analysis }) {
  if (!analysis) return null;

  let requiredSkills = [];
  let optionalSkills = [];

  try {
    requiredSkills = typeof analysis.requiredSkills === 'string'
      ? JSON.parse(analysis.requiredSkills)
      : (analysis.requiredSkills || []);
  } catch (e) { /* ignore */ }

  try {
    optionalSkills = typeof analysis.optionalSkills === 'string'
      ? JSON.parse(analysis.optionalSkills)
      : (analysis.optionalSkills || []);
  } catch (e) { /* ignore */ }

  return (
    <div className="fade-in">
      <div className="insight-header">
        <div className="company-badge">
          <span>◆</span>
          {job.companyName || 'Unknown Company'}
        </div>
        <h1>{job.title || 'Untitled Role'}</h1>
      </div>

      {/* What this job actually needs */}
      <div className="card" style={{ marginBottom: 'var(--space-4)' }}>
        <div className="insight-section" style={{ marginBottom: 0 }}>
          <h3>What this job actually needs</h3>
          <p style={{ fontSize: 'var(--font-size-base)', lineHeight: 1.8 }}>
            {analysis.intentSummary}
          </p>
        </div>
      </div>

      {/* Skills breakdown */}
      <div className="card" style={{ marginBottom: 'var(--space-4)' }}>
        <div className="insight-section" style={{ marginBottom: 'var(--space-4)' }}>
          <h3>Required</h3>
          <div className="skill-list">
            {requiredSkills.map((skill, i) => (
              <span key={i} className="badge badge-accent">{skill}</span>
            ))}
          </div>
        </div>
        {optionalSkills.length > 0 && (
          <div className="insight-section" style={{ marginBottom: 0 }}>
            <h3>Nice to have</h3>
            <div className="skill-list">
              {optionalSkills.map((skill, i) => (
                <span key={i} className="badge badge-neutral">{skill}</span>
              ))}
            </div>
          </div>
        )}
      </div>

      {/* Hidden expectations */}
      {analysis.hiddenExpectations && (
        <div className="card" style={{ borderLeft: '3px solid var(--warning)' }}>
          <div className="insight-section" style={{ marginBottom: 0 }}>
            <h3>Between the lines</h3>
            <p style={{ fontStyle: 'italic', lineHeight: 1.8 }}>
              {analysis.hiddenExpectations}
            </p>
          </div>
        </div>
      )}
    </div>
  );
}
