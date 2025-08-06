// 导入组件
const Home = () => import('../views/Home.vue')
const Category = () => import('../views/Category.vue')
const SoundscapeDetail = () => import('../views/SoundscapeDetail.vue')
const Admin = () => import('../views/admin/Admin.vue')
const CategoryManagement = () => import('../views/admin/CategoryManagement.vue')
const SoundscapeManagement = () => import('../views/admin/SoundscapeManagement.vue')

// 路由配置
const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/category/:id',
    name: 'Category',
    component: Category
  },
  {
    path: '/soundscape/:id',
    name: 'SoundscapeDetail',
    component: SoundscapeDetail
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    children: [
      {
        path: 'category',
        name: 'CategoryManagement',
        component: CategoryManagement
      },
      {
        path: 'soundscape',
        name: 'SoundscapeManagement',
        component: SoundscapeManagement
      }
    ]
  }
]

// 导出路由配置
export default routes