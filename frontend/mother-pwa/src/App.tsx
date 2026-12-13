import { createBrowserRouter, RouterProvider } from 'react-router-dom'
import AppLayout from './layouts/AppLayout'
import { ActionLink, Page } from './components/Page'
import Home from './screens/Home'
import Forms from './screens/Forms'
import Resources from './screens/Resources'
import Goals from './screens/Goals'
import RequireRole from './components/RequireRole'
import FormDetails from './screens/FormDetails'

const router = createBrowserRouter([
  {
    path: '/',
    element: (
      <RequireRole role="Mother">
        <AppLayout />
      </RequireRole>
    ),
    children: [
      { index: true, element: <Home /> },
      { path: 'forms', element: <Forms /> },
      { path: 'forms/:assignmentId', element: <FormDetails /> },
      { path: 'resources', element: <Resources /> },
      { path: 'goals', element: <Goals /> },
      {
        path: '*',
        element: (
          <Page title="Page not found">
            <p>Choose a tab below or return home.</p>
            <ActionLink to="/">Go home</ActionLink>
          </Page>
        ),
      },
    ],
  },
])

export default function App() {
  return <RouterProvider router={router} />
}