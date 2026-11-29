import { createBrowserRouter, Navigate, RouterProvider } from 'react-router-dom'
import AdminLayout from './layouts/AdminLayout'
import { Page } from './components/Page'
import Dashboard from './screens/Dashboard'
import Mothers from './screens/Mothers'
import Forms from './screens/Forms'
import Resources from './screens/Resources'
import Goals from './screens/Goals'

const router = createBrowserRouter([
  {
    path: '/',
    element: <AdminLayout />,
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },
      { path: 'dashboard', element: <Dashboard /> },
      { path: 'mothers', element: <Mothers /> },
      { path: 'forms', element: <Forms /> },
      { path: 'resources', element: <Resources /> },
      { path: 'goals', element: <Goals /> },
      {
        path: '*',
        element: (
          <Page title="Page not found">
            <p className="text-muted">Choose a page from the menu.</p>
          </Page>
        ),
      },
    ],
  },
])

export default function App() {
  return <RouterProvider router={router} />
}