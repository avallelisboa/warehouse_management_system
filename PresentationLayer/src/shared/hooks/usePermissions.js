import { useSelector } from 'react-redux'

export function usePermissions() {
  const user = useSelector((state) => state.auth.user)
  const companyId = useSelector((state) => state.selection.companyId)
  const admin = user?.systemRole === 'SYSTEM_ADMIN'
  const role = user?.memberships?.find((membership) => membership.active && membership.companyId === Number(companyId))?.role
  return {
    user, companyId, admin,
    canOperate: admin || ['OWNER', 'ADMIN', 'MEMBER'].includes(role),
    canManage: admin || ['OWNER', 'ADMIN'].includes(role),
  }
}
