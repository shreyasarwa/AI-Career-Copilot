const API_BASE = 'http://localhost:8080/api';

async function request(path, options = {}) {
  const url = `${API_BASE}${path}`;
  const config = {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  };

  const response = await fetch(url, config);

  if (!response.ok) {
    const text = await response.text();
    throw new Error(`API Error ${response.status}: ${text}`);
  }

  return response.json();
}

export const api = {
  // Jobs
  submitJob: (rawDescription, sourceUrl) =>
    request('/jobs', {
      method: 'POST',
      body: JSON.stringify({ rawDescription, sourceUrl }),
    }),

  getJobs: () => request('/jobs'),

  getJob: (jobId) => request(`/jobs/${jobId}`),

  getAnalysis: (jobId) => request(`/jobs/${jobId}/analysis`),

  // Resume
  tailorResume: (jobId) =>
    request(`/jobs/${jobId}/resume/tailor`, { method: 'POST' }),

  getResume: (jobId) => request(`/jobs/${jobId}/resume`),

  // Tracking
  markApplied: (jobId) =>
    request(`/jobs/${jobId}/apply`, { method: 'POST' }),

  getTrackerList: () => request('/tracker'),

  updateStage: (trackerId, stage, notes) =>
    request(`/tracker/${trackerId}`, {
      method: 'PUT',
      body: JSON.stringify({ stage, notes }),
    }),

  getFeedback: (trackerId, notes) =>
    request(`/tracker/${trackerId}/feedback`, {
      method: 'POST',
      body: JSON.stringify({ notes }),
    }),

  // User
  getProfile: () => request('/user'),

  updateProfile: (data) =>
    request('/user', {
      method: 'PUT',
      body: JSON.stringify(data),
    }),
};
