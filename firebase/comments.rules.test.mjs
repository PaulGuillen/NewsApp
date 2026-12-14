import assert from 'node:assert/strict';
import { beforeEach, test } from 'node:test';

const projectId = 'demo-infoperu';
const emulatorHost = process.env.FIRESTORE_EMULATOR_HOST || '127.0.0.1:8088';
assert.match(emulatorHost, /^(127\.0\.0\.1|localhost):\d+$/);
const origin = `http://${emulatorHost}`;
const database = `projects/${projectId}/databases/(default)`;
const documentsUrl = `${origin}/v1/${database}/documents`;
const dayIndex = () => Math.floor((Date.now() - 18000000) / 86400000);

function token(userId) {
  const header = Buffer.from(JSON.stringify({ alg: 'none', typ: 'JWT' })).toString('base64url');
  const issuedAt = Math.floor(Date.now() / 1000);
  const payload = Buffer.from(JSON.stringify({
    iss: `https://securetoken.google.com/${projectId}`,
    aud: projectId,
    sub: userId,
    user_id: userId,
    iat: issuedAt,
    exp: issuedAt + 3600,
    firebase: { sign_in_provider: 'custom', identities: {} }
  })).toString('base64url');
  return `${header}.${payload}.`;
}

function headers(userId) {
  return {
    'Content-Type': 'application/json',
    ...(userId ? { Authorization: `Bearer ${token(userId)}` } : {})
  };
}

async function submit(userId, options = {}) {
  const documentId = options.documentId || `${userId}_${dayIndex()}`;
  const fields = {
    commentId: { stringValue: documentId },
    userId: { stringValue: options.author || userId || 'anonymous' },
    name: { stringValue: 'Usuario' },
    lastname: { stringValue: 'Prueba' },
    image: { stringValue: '' },
    comment: { stringValue: options.comment ?? 'Me gustaría mejorar el directorio.' },
    likes: { integerValue: '0' }
  };
  if (options.timestamp) fields.createdAt = { timestampValue: options.timestamp };
  const write = {
    update: { name: `${database}/documents/comments/${documentId}`, fields },
    updateTransforms: options.timestamp ? [] : [{ fieldPath: 'createdAt', setToServerValue: 'REQUEST_TIME' }],
    ...(options.overwrite ? {} : { currentDocument: { exists: false } })
  };
  return fetch(`${documentsUrl}:commit`, {
    method: 'POST', headers: headers(userId), body: JSON.stringify({ writes: [write] })
  });
}

beforeEach(async () => {
  const response = await fetch(`${origin}/emulator/v1/${database}/documents`, { method: 'DELETE' });
  assert.equal(response.status, 200);
});

test('allows one valid authenticated participation with server timestamp', async () => {
  assert.equal((await submit('user-1')).status, 200);
});

test('prevents a second participation and overwriting the first', async () => {
  assert.equal((await submit('user-1')).status, 200);
  assert.notEqual((await submit('user-1')).status, 200);
  assert.equal((await submit('user-1', { overwrite: true })).status, 403);
});

test('concurrent requests can only publish once', async () => {
  const responses = await Promise.all([submit('user-1'), submit('user-1')]);
  assert.equal(responses.filter(response => response.status === 200).length, 1);
});

test('different accounts have independent limits', async () => {
  assert.equal((await submit('user-1')).status, 200);
  assert.equal((await submit('user-2')).status, 200);
});

test('rejects unauthenticated comments and impersonation', async () => {
  assert.equal((await submit(null)).status, 403);
  assert.equal((await submit('user-1', { author: 'user-2' })).status, 403);
});

test('rejects arbitrary document ids and changing the client day', async () => {
  assert.equal((await submit('user-1', { documentId: 'random-id' })).status, 403);
  assert.equal((await submit('user-1', { documentId: `user-1_${dayIndex() - 1}` })).status, 403);
  assert.equal((await submit('user-1', { documentId: `user-1_${dayIndex() + 1}` })).status, 403);
});

test('rejects empty, whitespace-only and oversized messages', async () => {
  for (const comment of ['', '   \n\t', 'a'.repeat(1001)]) {
    assert.equal((await submit('user-1', { comment })).status, 403);
  }
  assert.equal((await submit('user-1', { comment: 'Una idea\nen dos líneas' })).status, 200);
});

test('cannot delete a comment to reset the daily limit', async () => {
  assert.equal((await submit('user-1')).status, 200);
  const response = await fetch(`${documentsUrl}/comments/user-1_${dayIndex()}`, {
    method: 'DELETE', headers: headers('user-1')
  });
  assert.equal(response.status, 403);
});

test('accepts the maximum message length', async () => {
  assert.equal((await submit('user-1', { comment: 'a'.repeat(1000) })).status, 200);
});

test('rejects a client supplied publication timestamp', async () => {
  assert.equal((await submit('user-1', { timestamp: '2026-01-01T00:00:00Z' })).status, 403);
});

async function submitFeedback(userId, options = {}) {
  const fields = {
    userId: { stringValue: options.author ?? userId ?? 'anonymous' },
    rating: options.ratingField ?? { integerValue: String(options.rating ?? 5) },
    comment: { stringValue: options.comment ?? '' },
    ...(options.extra ? { extra: { stringValue: 'unexpected' } } : {}),
    ...(options.timestamp ? { updatedAt: { timestampValue: options.timestamp } } : {})
  };
  return fetch(`${documentsUrl}:commit`, {
    method: 'POST', headers: headers(userId), body: JSON.stringify({ writes: [{
      update: { name: `${database}/documents/user_feedback/${options.documentId ?? userId ?? 'anonymous'}`, fields },
      updateTransforms: options.timestamp ? [] : [{ fieldPath: 'updatedAt', setToServerValue: 'REQUEST_TIME' }]
    }] })
  });
}

test('feedback permits creating and updating the account rating', async () => {
  assert.equal((await submitFeedback('user-1')).status, 200);
  assert.equal((await submitFeedback('user-1', { rating: 3, comment: 'Nueva opini?n' })).status, 200);
});

test('feedback rejects anonymous users and impersonation', async () => {
  assert.equal((await submitFeedback(null)).status, 403);
  assert.equal((await submitFeedback('user-1', { documentId: 'user-2' })).status, 403);
  assert.equal((await submitFeedback('user-1', { author: 'user-2' })).status, 403);
});

test('feedback validates integer star ratings and comment length', async () => {
  for (const rating of [0, 6, -1]) assert.equal((await submitFeedback('user-1', { rating })).status, 403);
  assert.equal((await submitFeedback('user-1', { ratingField: { doubleValue: 2.5 } })).status, 403);
  assert.equal((await submitFeedback('user-1', { comment: 'a'.repeat(1001) })).status, 403);
  assert.equal((await submitFeedback('user-1', { rating: 1, comment: 'a'.repeat(1000) })).status, 200);
});

test('feedback requires server time and rejects unexpected fields', async () => {
  assert.equal((await submitFeedback('user-1', { timestamp: '2026-01-01T00:00:00Z' })).status, 403);
  assert.equal((await submitFeedback('user-1', { extra: true })).status, 403);
});

test('feedback is private to its author and cannot be deleted', async () => {
  assert.equal((await submitFeedback('user-1')).status, 200);
  const url = `${documentsUrl}/user_feedback/user-1`;
  assert.equal((await fetch(url, { headers: headers('user-1') })).status, 200);
  assert.equal((await fetch(url, { headers: headers('user-2') })).status, 403);
  assert.equal((await fetch(url, { headers: headers(null) })).status, 403);
  assert.equal((await fetch(url, { method: 'DELETE', headers: headers('user-1') })).status, 403);
});
