import { BrowserRouter, matchPath, Route, Routes, useLocation } from 'react-router-dom';
import { Sidebar } from './components/Sidebar';
import { ROUTES } from './constants/routes';
import { DashboardScreen } from './screens/DashboardScreen';
import { DialogScreen } from './screens/DialogScreen';
import { HistoryScreen } from './screens/HistoryScreen';
import { LearnScreen } from './screens/LearnScreen';
import { LessonScreen } from './screens/LessonScreen';
import { NotebookScreen } from './screens/NotebookScreen';
import { NotFoundScreen } from './screens/NotFoundScreen';
import { ReadingScreen } from './screens/ReadingScreen';
import { ReportScreen } from './screens/ReportScreen';
import { ReviewScreen } from './screens/ReviewScreen';
import { SessionScreen } from './screens/SessionScreen';
import { SetupScreen } from './screens/SetupScreen';

export default function App() {
  return (
    <BrowserRouter>
      <Shell />
    </BrowserRouter>
  );
}

/** Lessons run in focus mode: no sidebar. */
function Shell() {
  const focus = matchPath(ROUTES.LESSON, useLocation().pathname) !== null;
  return (
    <div className={focus ? 'app app--focus' : 'app'}>
      {!focus && <Sidebar />}
      <div className="app__main">
        <AppRoutes />
      </div>
    </div>
  );
}

function AppRoutes() {
  return (
    <Routes>
      <Route path={ROUTES.HOME} element={<DashboardScreen />} />
      <Route path={ROUTES.PRACTICE} element={<SetupScreen />} />
      <Route path={ROUTES.SESSION} element={<SessionScreen />} />
      <Route path={ROUTES.REPORT} element={<ReportScreen />} />
      <Route path={ROUTES.HISTORY} element={<HistoryScreen />} />
      <Route path={ROUTES.NOTEBOOK} element={<NotebookScreen />} />
      <Route path={ROUTES.REVIEW} element={<ReviewScreen />} />
      <Route path={ROUTES.READING} element={<ReadingScreen />} />
      <Route path={ROUTES.DIALOGS} element={<DialogScreen />} />
      <Route path={ROUTES.LEARN} element={<LearnScreen />} />
      <Route path={ROUTES.LESSON} element={<LessonScreen />} />
      <Route path="*" element={<NotFoundScreen />} />
    </Routes>
  );
}
