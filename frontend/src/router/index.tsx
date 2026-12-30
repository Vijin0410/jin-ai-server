import { lazy, Suspense } from 'react';
import { PageLoading } from '@/shared/ui/PageLoading';
const HomePage = lazy(() => import('@/pages/HomePage').then((m) => ({ default: m.HomePage })));
const LoginPage = lazy(() => import('@/pages/LoginPage').then((m) => ({ default: m.LoginPage })));
const UserPage = lazy(() => import('@/pages/UserPage').then((m) => ({ default: m.UserPage })));
const RolePage = lazy(() => import('@/pages/RolePage').then((m) => ({ default: m.RolePage })));
const MenuPage = lazy(() => import('@/pages/MenuPage').then((m) => ({ default: m.MenuPage })));
const DeptPage = lazy(() => import('@/pages/DeptPage').then((m) => ({ default: m.DeptPage })));
const DictPage = lazy(() => import('@/pages/DictPage').then((m) => ({ default: m.DictPage })));
const TenantPage = lazy(() =>
  import('@/pages/TenantPage').then((m) => ({ default: m.TenantPage })),
);
const ClientPage = lazy(() => import('@/pages/ClientPage').then((m) => ({ default: m.ClientPage })));
import { ForbiddenPage } from '@/pages/ForbiddenPage';
import { NotFoundPage } from '@/pages/NotFoundPage';
import { RouteErrorPage } from '@/pages/RouteErrorPage';
import { createBrowserRouter } from 'react-router-dom';
import { MainLayout } from '@/app/layouts/MainLayout';
import { ProtectedRoute } from '@/router/ProtectedRoute';
import { PermissionRoute } from '@/router/PermissionRoute';
export const router = createBrowserRouter([
  {
    path: '/login',
    errorElement: <RouteErrorPage />,
    element: (
      <Suspense fallback={<PageLoading />}>
        <LoginPage />
      </Suspense>
    ),
  },
  {
    element: <ProtectedRoute />,
    errorElement: <RouteErrorPage />,
    children: [
      {
        element: (
          <Suspense fallback={<PageLoading />}>
            <MainLayout />
          </Suspense>
        ),
        children: [
          { path: '/', element: <HomePage /> },
          {
            path: '/system/users',
            element: (
              <PermissionRoute permission="system:user:list">
                <UserPage />
              </PermissionRoute>
            ),
          },
          {
            path: '/system/roles',
            element: (
              <PermissionRoute permission="system:role:list">
                <RolePage />
              </PermissionRoute>
            ),
          },
          {
            path: '/system/menus',
            element: (
              <PermissionRoute permission="system:menu:list">
                <MenuPage />
              </PermissionRoute>
            ),
          },
          {
            path: '/system/dept',
            element: (
              <PermissionRoute permission="system:dept:list">
                <DeptPage />
              </PermissionRoute>
            ),
          },
          {
            path: '/system/dict',
            element: (
              <PermissionRoute permission="system:dict:list">
                <DictPage />
              </PermissionRoute>
            ),
          },
          {
            path: '/system/clients',
            element: (
              <PermissionRoute permission="ai:client:list">
                <ClientPage />
              </PermissionRoute>
            ),
          },
          {
            path: '/system/tenants',
            element: (
              <PermissionRoute permission="system:tenant:list">
                <TenantPage />
              </PermissionRoute>
            ),
          },
          { path: '/forbidden', element: <ForbiddenPage /> },
        ],
      },
    ],
  },
  { path: '*', element: <NotFoundPage /> },
]);
