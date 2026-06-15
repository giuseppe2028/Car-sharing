const rolePriority = ["CUSTOMER", "STAFF", "MANAGER", "FLEET_MANAGER"];

export const hasRole = (roles: string[]): string | null => {
    return rolePriority.find(role => roles.includes(role)) || null;
};
