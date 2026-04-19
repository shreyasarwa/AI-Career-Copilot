export default function FeedbackCard({ insight, nextSteps }) {
  if (!insight) return null;

  return (
    <div className="card feedback-card card-flat">
      <p className="insight">{insight}</p>
      {nextSteps && (
        <div className="next-steps">
          <strong>What to do next</strong>
          {nextSteps}
        </div>
      )}
    </div>
  );
}
