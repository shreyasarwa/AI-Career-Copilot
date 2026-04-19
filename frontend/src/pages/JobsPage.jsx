import { useState, useEffect } from 'react';
import { api } from '../utils/api';

function SkillPill({ skill, status }) {
  const cls = (status || '').toLowerCase();
  return (
    <span className={`skill-pill ${cls}`}>
      <span className="dot"></span>
      {skill}
    </span>
  );
}

function ScoreRing({ score }) {
  const radius = 36;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference - (score / 100) * circumference;
  const color = score >= 70 ? 'var(--success)' : score >= 40 ? 'var(--warning)' : 'var(--danger)';

  return (
    <div className="score-ring">
      <svg width="88" height="88">
        <circle cx="44" cy="44" r={radius} fill="none" stroke="var(--border-light)" strokeWidth="6" />
        <circle
          cx="44" cy="44" r={radius}
          fill="none"
          stroke={color}
          strokeWidth="6"
          strokeLinecap="round"
          strokeDasharray={circumference}
          strokeDashoffset={offset}
          style={{ transition: 'stroke-dashoffset 0.8s ease' }}
        />
      </svg>
      <span className="score-value">{score}<span className="score-unit">%</span></span>
    </div>
  );
}

function StatusBadge({ status }) {
  const map = {
    ANALYZING: { cls: 'badge-neutral', label: 'Analyzing' },
    EVALUATED: { cls: 'badge-accent', label: 'Evaluated' },
    APPLIED: { cls: 'badge-success', label: 'Applied' },
    REJECTED: { cls: 'badge-danger', label: 'Rejected' },
    OFFER: { cls: 'badge-success', label: 'Offer!' },
  };
  const { cls, label } = map[status] || { cls: 'badge-neutral', label: status };
  return <span className={`badge ${cls}`}>{label}</span>;
}

export default function JobsPage() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [expanded, setExpanded] = useState(null);

  useEffect(() => {
    loadJobs();
  }, []);

  const loadJobs = async () => {
    try {
      const data = await api.getJobs();
      setJobs(data);
    } catch (err) {
      console.error('Failed to load jobs:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="loading-pulse">
        <div className="loading-dots"><span></span><span></span><span></span></div>
        <p className="loading-text">Loading your jobs…</p>
      </div>
    );
  }

  if (jobs.length === 0) {
    return (
      <div className="empty-state fade-in">
        <div className="empty-icon">◎</div>
        <h3>No jobs scanned yet</h3>
        <p>Head to the Scanner to paste your first job description. We'll analyze it instantly.</p>
      </div>
    );
  }

  return (
    <div className="fade-in">
      <div className="page-header">
        <h1>Your Jobs</h1>
        <p>{jobs.length} job{jobs.length !== 1 ? 's' : ''} scanned</p>
      </div>

      <div className="flex flex-col gap-3">
        {jobs.map((job) => (
          <div
            key={job.id}
            className="card"
            style={{ cursor: 'pointer' }}
            onClick={() => setExpanded(expanded === job.id ? null : job.id)}
          >
            <div className="flex items-center justify-between">
              <div style={{ flex: 1 }}>
                <div className="flex items-center gap-3" style={{ marginBottom: 'var(--space-1)' }}>
                  <h4 style={{ fontSize: 'var(--font-size-base)' }}>{job.title || 'Untitled'}</h4>
                  <StatusBadge status={job.status} />
                </div>
                <p className="text-sm text-muted">{job.companyName || 'Unknown Company'}</p>
              </div>
              {job.analysis && (
                <ScoreRing score={job.analysis.matchScore || 0} />
              )}
            </div>

            {/* Expanded detail */}
            {expanded === job.id && job.analysis && (
              <div className="slide-up" style={{ marginTop: 'var(--space-4)', paddingTop: 'var(--space-4)', borderTop: '1px solid var(--border)' }}>
                <div style={{ marginBottom: 'var(--space-4)' }}>
                  <h4 className="text-sm text-muted" style={{ marginBottom: 'var(--space-2)', textTransform: 'uppercase', letterSpacing: '0.04em', fontWeight: 600 }}>
                    What this job actually needs
                  </h4>
                  <p>{job.analysis.intentSummary}</p>
                </div>

                {job.analysis.matchReasoning && (
                  <div style={{ marginBottom: 'var(--space-4)' }}>
                    <h4 className="text-sm text-muted" style={{ marginBottom: 'var(--space-2)', textTransform: 'uppercase', letterSpacing: '0.04em', fontWeight: 600 }}>
                      Match reasoning
                    </h4>
                    <p>{job.analysis.matchReasoning}</p>
                  </div>
                )}

                {job.analysis.skillGaps && job.analysis.skillGaps.length > 0 && (
                  <div>
                    <h4 className="text-sm text-muted" style={{ marginBottom: 'var(--space-2)', textTransform: 'uppercase', letterSpacing: '0.04em', fontWeight: 600 }}>
                      Skills
                    </h4>
                    <div className="skill-list">
                      {job.analysis.skillGaps.map((gap, i) => (
                        <SkillPill key={i} skill={gap.skillName} status={gap.status} />
                      ))}
                    </div>
                  </div>
                )}

                {job.analysis.hiddenExpectations && (
                  <div style={{ marginTop: 'var(--space-4)' }}>
                    <h4 className="text-sm text-muted" style={{ marginBottom: 'var(--space-2)', textTransform: 'uppercase', letterSpacing: '0.04em', fontWeight: 600 }}>
                      Hidden expectations
                    </h4>
                    <p style={{ fontStyle: 'italic' }}>{job.analysis.hiddenExpectations}</p>
                  </div>
                )}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
