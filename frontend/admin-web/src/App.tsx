import { createBrowserRouter, Navigate, RouterProvider } from 'react-router-dom'
import AdminLayout from './layouts/AdminLayout'
import { Page } from './components/Page'
import Dashboard from './screens/Dashboard'
import Mothers from './screens/Mothers'
import Forms from './screens/Forms'
import Resources from './screens/Resources'
import Goals from './screens/Goals'
import RequireRole from './components/RequireRole'
import FormBuilder from './screens/FormBuilder'
import AssignForm from './screens/AssignForm'

/**
 * To add a new page:
 *   1. Create the component in src/screens
 *   2. Add a route to `children` below
 *   3. Add a link in src/components/SideNav.tsx if it belongs in the menu
 */

const router = createBrowserRouter([
  {
    // Every page is a child of AdminLayout, which provides the side nav bar and stuff
    path: '/',
    // Only allow users with the "Admin" role to access the admin pages
    element: (
      <RequireRole role="Admin">
        <AdminLayout />
      </RequireRole>
    ),
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },

      // Main pages
      { path: 'dashboard', element: <Dashboard /> },
      { path: 'mothers', element: <Mothers /> },
      { path: 'forms', element: <Forms /> },
      { path: 'resources', element: <Resources /> },
      { path: 'goals', element: <Goals /> },
      { path: 'forms/:formId', element: <FormBuilder /> },
      { path: 'forms/:formId/assign', element: <AssignForm /> },

      // Any URL not matched above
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

// The app component renders the router, which renders the current page
export default function App() {
  return <RouterProvider router={router} />
}