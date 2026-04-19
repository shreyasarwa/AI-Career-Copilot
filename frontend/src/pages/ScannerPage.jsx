import { useState } from 'react';
import { api } from '../utils/api';
import InsightCard from '../components/InsightCard';
import MatchGap from '../components/MatchGap';
import ResumePreview from '../components/ResumePreview';

const LOADING_MESSAGES = [
  'Reading the job listing…',
  'Stripping away the buzzwords…',
  'Evaluating your fit…',
  'Almost there…',
];

export default function ScannerPage() {
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [loadingMsg, setLoadingMsg] = useState('');
  const [job, setJob] = useState(null);
  const [analysis, setAnalysis] = useState(null);
  const [resume, setResume] = useState(null);
  const [step, setStep] = useState('input'); // input | loading | insight | resume
  const [error, setError] = useState(null);

  const handleScan = async () => {
    if (!input.trim()) return;
    setError(null);
    setStep('loading');
    setLoading(true);

    // Cycle through loading messages
    let msgIndex = 0;
    setLoadingMsg(LOADING_MESSAGES[0]);
    const interval = setInterval(() => {
      msgIndex = Math.min(msgIndex + 1, LOADING_MESSAGES.length - 1);
      setLoadingMsg(LOADING_MESSAGES[msgIndex]);
    }, 1800);

    try {
      const jobResult = await api.submitJob(input.trim());
      setJob(jobResult);

      // Fetch analysis
      if (jobResult.analysis) {
        setAnalysis(jobResult.analysis);
      } else {
        const analysisResult = await api.getAnalysis(jobResult.id);
        setAnalysis(analysisResult);
      }

      setStep('insight');
    } catch (err) {
      setError('Could not analyze this job. Make sure the backend is running on port 8080.');
      setStep('input');
    } finally {
      clearInterval(interval);
      setLoading(false);
    }
  };

  const handleTailorResume = async () => {
    if (!job) return;
    setLoading(true);
    try {
      const result = await api.tailorResume(job.id);
      setResume(result);
      setStep('resume');
    } catch (err) {
      setError('Failed to generate tailored resume.');
    } finally {
      setLoading(false);
    }
  };

  const handleApply = async () => {
    if (!job) return;
    try {
      await api.markApplied(job.id);
      // Reset to scanner
      setStep('input');
      setInput('');
      setJob(null);
      setAnalysis(null);
      setResume(null);
    } catch (err) {
      setError('Failed to mark as applied.');
    }
  };

  const handleReset = () => {
    setStep('input');
    setInput('');
    setJob(null);
    setAnalysis(null);
    setResume(null);
    setError(null);
  };

  // ── Input Step ──
  if (step === 'input') {
    return (
      <div className="scanner-container fade-in">
        <div className="scanner-header">
          <h1>Scan a Job</h1>
          <p>Paste a job description or link. We'll break it down and tell you if it's worth your time.</p>
        </div>

        {error && (
          <div className="card" style={{ borderLeft: '3px solid var(--danger)', marginBottom: 'var(--space-4)' }}>
            <p style={{ color: 'var(--danger)', fontSize: 'var(--font-size-sm)' }}>{error}</p>
          </div>
        )}

        <div className="scanner-input-area">
          <textarea
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Paste the full job description here…&#10;&#10;Tip: The more detail, the better the analysis."
            autoFocus
          />
          <div className="scanner-actions">
            <button
              className="btn btn-primary btn-lg"
              onClick={handleScan}
              disabled={!input.trim()}
            >
              Scan This Job →
            </button>
          </div>
        </div>
      </div>
    );
  }

  // ── Loading Step ──
  if (step === 'loading') {
    return (
      <div className="loading-pulse fade-in">
        <div className="loading-dots">
          <span></span>
          <span></span>
          <span></span>
        </div>
        <p className="loading-text">{loadingMsg}</p>
      </div>
    );
  }

  // ── Insight Step ──
  if (step === 'insight') {
    return (
      <div className="insight-container slide-up">
        <button className="btn btn-ghost mb-4" onClick={handleReset}>
          ← Scan another job
        </button>

        {job && analysis && (
          <>
            <InsightCard job={job} analysis={analysis} />
            <div style={{ marginTop: 'var(--space-6)' }}>
              <MatchGap analysis={analysis} />
            </div>
          </>
        )}

        <div className="action-float">
          <button className="btn btn-primary" onClick={handleTailorResume} disabled={loading}>
            {loading ? 'Generating…' : '✦ Tailor Resume for This Job'}
          </button>
        </div>
      </div>
    );
  }

  // ── Resume Step ──
  if (step === 'resume') {
    return (
      <div className="insight-container slide-up">
        <button className="btn btn-ghost mb-4" onClick={() => setStep('insight')}>
          ← Back to analysis
        </button>

        {resume && <ResumePreview resume={resume} />}

        <div className="action-float">
          <button className="btn btn-primary" onClick={handleApply}>
            ✓ Mark as Applied
          </button>
        </div>
      </div>
    );
  }

  return null;
}
