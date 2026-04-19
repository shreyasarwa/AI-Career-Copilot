import { useState, useEffect } from 'react';
import { api } from '../utils/api';
import FeedbackCard from '../components/FeedbackCard';

const STAGES = ['APPLIED', 'INTERVIEWING', 'REJECTED', 'OFFER'];
const STAGE_LABELS = {
  APPLIED: 'Applied',
  INTERVIEWING: 'Interviewing',
  REJECTED: 'Rejected',
  OFFER: 'Offer',
};

function daysSince(dateStr) {
  if (!dateStr) return '—';
  const d = new Date(dateStr);
  const now = new Date();
  const days = Math.floor((now - d) / (1000 * 60 * 60 * 24));
  if (days === 0) return 'Today';
  if (days === 1) return '1 day ago';
  return `${days} days ago`;
}

export default function TrackerPage() {
  const [trackers, setTrackers] = useState([]);
  const [jobs, setJobs] = useState({});
  const [loading, setLoading] = useState(true);
  const [selectedTracker, setSelectedTracker] = useState(null);
  const [feedbackModal, setFeedbackModal] = useState(null);
  const [feedbackNotes, setFeedbackNotes] = useState('');
  const [feedbackResult, setFeedbackResult] = useState(null);
  const [feedbackLoading, setFeedbackLoading] = useState(false);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [trackerData, jobData] = await Promise.all([
        api.getTrackerList(),
        api.getJobs(),
      ]);
      setTrackers(trackerData);
      // Index jobs by ID for easy lookup
      const jobMap = {};
      jobData.forEach((j) => (jobMap[j.id] = j));
      setJobs(jobMap);
    } catch (err) {
      console.error('Failed to load tracker data:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleStageUpdate = async (trackerId, newStage) => {
    try {
      const updated = await api.updateStage(trackerId, newStage);
      setTrackers((prev) =>
        prev.map((t) => (t.id === trackerId ? { ...t, ...updated } : t))
      );
    } catch (err) {
      console.error('Failed to update stage:', err);
    }
  };

  const handleFeedbackRequest = async () => {
    if (!feedbackModal) return;
    setFeedbackLoading(true);
    try {
      const result = await api.getFeedback(feedbackModal.id, feedbackNotes);
      setFeedbackResult(result);
    } catch (err) {
      console.error('Failed to get feedback:', err);
    } finally {
      setFeedbackLoading(false);
    }
  };

  const closeFeedbackModal = () => {
    setFeedbackModal(null);
    setFeedbackNotes('');
    setFeedbackResult(null);
  };

  if (loading) {
    return (
      <div className="loading-pulse">
        <div className="loading-dots"><span></span><span></span><span></span></div>
        <p className="loading-text">Loading applications…</p>
      </div>
    );
  }

  if (trackers.length === 0) {
    return (
      <div className="empty-state fade-in">
        <div className="empty-icon">▦</div>
        <h3>No applications tracked yet</h3>
        <p>Once you scan a job and mark it as applied, it'll appear here so you can track your progress.</p>
      </div>
    );
  }

  // Group trackers by stage
  const grouped = {};
  STAGES.forEach((s) => (grouped[s] = []));
  trackers.forEach((t) => {
    const stage = STAGES.includes(t.currentStage) ? t.currentStage : 'APPLIED';
    grouped[stage].push(t);
  });

  return (
    <div className="fade-in">
      <div className="page-header">
        <h1>Application Tracker</h1>
        <p>{trackers.length} application{trackers.length !== 1 ? 's' : ''} in your pipeline</p>
      </div>

      <div className="pipeline">
        {STAGES.map((stage) => (
          <div key={stage} className="pipeline-column">
            <div className="pipeline-header">
              <h4>{STAGE_LABELS[stage]}</h4>
              <span className="pipeline-count">{grouped[stage].length}</span>
            </div>
            <div className="pipeline-cards">
              {grouped[stage].map((tracker) => {
                const job = jobs[tracker.jobTargetId];
                return (
                  <div
                    key={tracker.id}
                    className="card tracker-card"
                    onClick={() => setSelectedTracker(selectedTracker === tracker.id ? null : tracker.id)}
                  >
                    <h4>{job?.title || 'Unknown Role'}</h4>
                    <p className="company">{job?.companyName || 'Unknown'}</p>
                    <p className="days">{daysSince(tracker.appliedDate)}</p>

                    {/* Expanded actions */}
                    {selectedTracker === tracker.id && (
                      <div className="slide-up" style={{ marginTop: 'var(--space-3)', paddingTop: 'var(--space-3)', borderTop: '1px solid var(--border)' }}>
                        <div className="flex gap-2" style={{ flexWrap: 'wrap' }}>
                          {stage !== 'INTERVIEWING' && stage !== 'OFFER' && (
                            <button
                              className="btn btn-sm btn-secondary"
                              onClick={(e) => { e.stopPropagation(); handleStageUpdate(tracker.id, 'INTERVIEWING'); }}
                            >
                              Interviewing
                            </button>
                          )}
                          {stage !== 'OFFER' && (
                            <button
                              className="btn btn-sm btn-secondary"
                              onClick={(e) => { e.stopPropagation(); handleStageUpdate(tracker.id, 'OFFER'); }}
                            >
                              Got Offer 🎉
                            </button>
                          )}
                          {stage !== 'REJECTED' && (
                            <button
                              className="btn btn-sm btn-danger"
                              onClick={(e) => {
                                e.stopPropagation();
                                handleStageUpdate(tracker.id, 'REJECTED');
                                setFeedbackModal(tracker);
                              }}
                            >
                              Rejected
                            </button>
                          )}
                          {stage === 'REJECTED' && (
                            <button
                              className="btn btn-sm btn-secondary"
                              onClick={(e) => { e.stopPropagation(); setFeedbackModal(tracker); }}
                            >
                              What went wrong?
                            </button>
                          )}
                        </div>

                        {tracker.systemInsight && (
                          <div style={{ marginTop: 'var(--space-3)' }}>
                            <FeedbackCard
                              insight={tracker.systemInsight.split('\n\n')[0]}
                              nextSteps={tracker.systemInsight.split('\n\n')[1] || ''}
                            />
                          </div>
                        )}
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        ))}
      </div>

      {/* Feedback Modal */}
      {feedbackModal && (
        <div className="modal-overlay" onClick={closeFeedbackModal}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <h3>What happened?</h3>
            <p className="text-sm text-muted mb-4">
              Tell us what you know about this rejection. The more context, the better our feedback.
            </p>

            {!feedbackResult ? (
              <>
                <textarea
                  value={feedbackNotes}
                  onChange={(e) => setFeedbackNotes(e.target.value)}
                  placeholder="e.g., No specific feedback given. / They said they went with someone more senior. / Failed the system design round."
                  style={{ minHeight: '100px' }}
                />
                <div className="modal-actions">
                  <button className="btn btn-ghost" onClick={closeFeedbackModal}>Skip</button>
                  <button
                    className="btn btn-primary"
                    onClick={handleFeedbackRequest}
                    disabled={feedbackLoading}
                  >
                    {feedbackLoading ? 'Thinking…' : 'Get Honest Feedback'}
                  </button>
                </div>
              </>
            ) : (
              <>
                <FeedbackCard
                  insight={feedbackResult.blunt_insight}
                  nextSteps={feedbackResult.next_steps}
                />
                <div className="modal-actions">
                  <button className="btn btn-primary" onClick={closeFeedbackModal}>Got it</button>
                </div>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
