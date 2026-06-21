import { useMemo, useState } from 'react';
import { Alert, Snackbar } from '@mui/material';
import { ApiError, authApi, endpointTests } from './api';
import { useAuth } from './auth/useAuth';
import { AppShell } from './components/layout/AppShell';
import { AuthPanel } from './components/auth/AuthPanel';
import { ConceptsPanel } from './components/learning/ConceptsPanel';
import { TestingPanel } from './components/testing/TestingPanel';
import { TokenPanel } from './components/token/TokenPanel';
import type { AppTab, RegisterRequest, TestResult } from './types';

interface FeedbackState {
  tone: 'success' | 'error' | 'info';
  message: string;
}

async function runEndpointCheck(
  label: string,
  access: TestResult['access'],
  method: TestResult['method'],
  execute: () => Promise<unknown>,
): Promise<TestResult> {
  const timestamp = new Date().toLocaleTimeString();

  try {
    const data = await execute();
    return {
      endpoint: label,
      access,
      method,
      status: 200,
      data,
      error: null,
      timestamp,
    };
  } catch (error) {
    if (error instanceof ApiError) {
      return {
        endpoint: label,
        access,
        method,
        status: error.status,
        data: error.data,
        error: error.message,
        timestamp,
      };
    }

    return {
      endpoint: label,
      access,
      method,
      status: null,
      data: null,
      error: error instanceof Error ? error.message : 'Unknown request failure',
      timestamp,
    };
  }
}

export default function App() {
  const { auth, isAuthenticated, login, logout } = useAuth();
  const [activeTab, setActiveTab] = useState<AppTab>('overview');
  const [loginPending, setLoginPending] = useState(false);
  const [registerPending, setRegisterPending] = useState(false);
  const [results, setResults] = useState<TestResult[]>([]);
  const [testing, setTesting] = useState(false);
  const [feedback, setFeedback] = useState<FeedbackState | null>(null);

  const summary = useMemo(() => {
    const success = results.filter((result) => result.status !== null && result.status >= 200 && result.status < 300).length;
    const unauthorized = results.filter((result) => result.status === 401).length;
    const forbidden = results.filter((result) => result.status === 403).length;

    return {
      total: results.length,
      success,
      unauthorized,
      forbidden,
    };
  }, [results]);

  const handleLogin = async (credentials: { username: string; password: string }) => {
    setLoginPending(true);

    try {
      const response = await authApi.login(credentials);
      login(response);
      setActiveTab('testing');
      setFeedback({ tone: 'success', message: `Signed in as ${response.username}.` });
    } catch (error) {
      const message = error instanceof ApiError
        ? error.message
        : 'Login failed. Try admin/admin123 or user/user123.';
      setFeedback({ tone: 'error', message });
    } finally {
      setLoginPending(false);
    }
  };

  const handleRegister = async (payload: RegisterRequest) => {
    setRegisterPending(true);

    try {
      const response = await authApi.register(payload);
      setFeedback({ tone: 'success', message: response.message || 'Registration complete. You can sign in now.' });
      setActiveTab('auth');
    } catch (error) {
      const message = error instanceof ApiError ? error.message : 'Registration failed.';
      setFeedback({ tone: 'error', message });
    } finally {
      setRegisterPending(false);
    }
  };

  const handleLogout = () => {
    logout();
    setResults([]);
    setActiveTab('auth');
    setFeedback({ tone: 'info', message: 'Session cleared.' });
  };

  const handleRunTests = async () => {
    setTesting(true);
    const nextResults: TestResult[] = [];

    for (const endpoint of endpointTests) {
      nextResults.push(await runEndpointCheck(endpoint.label, endpoint.access, endpoint.method, endpoint.execute));
    }

    setResults(nextResults);
    setTesting(false);
  };

  return (
    <>
      <AppShell
        activeTab={activeTab}
        auth={auth}
        onLogout={handleLogout}
        onTabChange={setActiveTab}
      >
        {activeTab === 'overview' && <ConceptsPanel />}
        {activeTab === 'auth' && (
          <AuthPanel
            auth={auth}
            loginPending={loginPending}
            registerPending={registerPending}
            onLogin={handleLogin}
            onRegister={handleRegister}
          />
        )}
        {activeTab === 'testing' && (
          <TestingPanel
            auth={auth}
            isAuthenticated={isAuthenticated}
            results={results}
            summary={summary}
            testing={testing}
            onRunTests={handleRunTests}
          />
        )}
        {activeTab === 'token' && <TokenPanel auth={auth} />}
      </AppShell>
      <Snackbar
        autoHideDuration={4000}
        onClose={() => setFeedback(null)}
        open={Boolean(feedback)}
      >
        <Alert
          onClose={() => setFeedback(null)}
          severity={feedback?.tone ?? 'info'}
          variant="filled"
        >
          {feedback?.message}
        </Alert>
      </Snackbar>
    </>
  );
}
