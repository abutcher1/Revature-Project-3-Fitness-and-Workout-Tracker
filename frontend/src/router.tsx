import { createBrowserRouter } from 'react-router-dom'
import Layout from './components/Layout.tsx'
import HomePage from './pages/HomePage.tsx'
import ExerciseLogPage from './pages/ExerciseLogPage.tsx'
import NotFoundPage from './pages/NotFoundPage.tsx'

export const router = createBrowserRouter([
  {
    path: '/',
    element: <Layout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: 'exercises', element: <ExerciseLogPage /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
])
