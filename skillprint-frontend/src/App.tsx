import { Navigate, Route, Routes } from 'react-router-dom';
import ProfessorPage from './pages/ProfessorPage';
import StudentPage from './pages/StudentPage';
import CareerPage from './pages/CareerPage';
import ReportPage from './pages/ReportPage';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Navigate to="/professor" replace />} />
      <Route path="/professor" element={<ProfessorPage />} />
      <Route path="/student/:studentId" element={<StudentPage />} />
      <Route path="/career" element={<CareerPage />} />
      <Route path="/report/:studentId" element={<ReportPage />} />
    </Routes>
  );
}
