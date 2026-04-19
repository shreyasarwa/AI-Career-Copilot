export default function ResumePreview({ resume }) {
  if (!resume) return null;

  let highlights = [];
  try {
    highlights = typeof resume.highlights === 'string'
      ? JSON.parse(resume.highlights)
      : (resume.highlights || []);
  } catch (e) { /* ignore */ }

  // Simple markdown-to-html for the resume content
  const renderMarkdown = (md) => {
    if (!md) return '';
    return md
      .replace(/^### (.+)$/gm, '<h3>$1</h3>')
      .replace(/^## (.+)$/gm, '<h2>$1</h2>')
      .replace(/^# (.+)$/gm, '<h1>$1</h1>')
      .replace(/^\*\*(.+)\*\*$/gm, '<p><strong>$1</strong></p>')
      .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
      .replace(/\*(.+?)\*/g, '<em>$1</em>')
      .replace(/^- (.+)$/gm, '<li>$1</li>')
      .replace(/(<li>.*<\/li>)/s, '<ul>$1</ul>')
      .replace(/\n\n/g, '</p><p>')
      .replace(/\n/g, '<br>');
  };

  return (
    <div className="fade-in">
      <div className="flex items-center justify-between mb-4">
        <div>
          <h2 style={{ fontSize: 'var(--font-size-xl)' }}>Tailored Resume</h2>
          <p className="text-sm text-muted">Optimized for this specific role</p>
        </div>
        {resume.isAtsOptimized && (
          <span className="badge badge-success">ATS Optimized</span>
        )}
      </div>

      {/* Resume Content */}
      <div
        className="resume-preview"
        dangerouslySetInnerHTML={{ __html: renderMarkdown(resume.content) }}
      />

      {/* What was changed */}
      {highlights.length > 0 && (
        <div className="resume-highlights">
          <h4>What we changed and why</h4>
          <ul>
            {highlights.map((h, i) => (
              <li key={i}>{h}</li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
