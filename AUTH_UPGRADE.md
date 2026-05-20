# Admin Auth Upgrade

## What changed

- Admin login now validates credentials from `sys_user`.
- Passwords remain hashed with `BCryptPasswordEncoder`.
- Login issues a short-lived access token and an HttpOnly refresh cookie.
- Refresh state is persisted in `sys_user_refresh_token`.
- Logout revokes the whole refresh-token family so the current access token becomes unusable on the next request.

## Database changes

- Full schema: [sql/schema.sql](/D:/study_blog/sql/schema.sql)
- Incremental table script: [sql/alter_auth_refresh_tokens.sql](/D:/study_blog/sql/alter_auth_refresh_tokens.sql)

The new table stores:

- `token_id`: refresh token identifier
- `family_id`: session family id used to invalidate a login session chain
- `token_hash`: SHA-256 hash of the opaque refresh token secret
- `expires_at`, `revoked_at`, `revoke_reason`, `replaced_by_token_id`

## Local bootstrap options

`sql/data.sql` still contains a sample admin row for local setup.

If you prefer bootstrapping an admin from configuration instead of sample data, set:

```powershell
$env:BOOTSTRAP_ADMIN_ENABLED="true"
$env:BOOTSTRAP_ADMIN_USERNAME="admin"
$env:BOOTSTRAP_ADMIN_PASSWORD="ChangeMe123!"
$env:BOOTSTRAP_ADMIN_NICKNAME="Administrator"
```

The app auto-creates that admin only when:

- bootstrap is enabled
- username/password are provided
- the username does not already exist

## Required auth env vars

```powershell
$env:DB_URL="jdbc:mysql://127.0.0.1:3306/study_blog?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-password"
$env:JWT_SECRET="replace-with-a-long-random-secret"
$env:JWT_ACCESS_EXPIRE_SECONDS="900"
$env:JWT_REFRESH_EXPIRE_SECONDS="604800"
```

Optional cookie settings:

```powershell
$env:JWT_REFRESH_COOKIE_NAME="study_blog_refresh_token"
$env:JWT_REFRESH_COOKIE_PATH="/api/admin/auth"
$env:JWT_REFRESH_COOKIE_SECURE="false"
$env:JWT_REFRESH_COOKIE_SAME_SITE="Lax"
```

## Auth data flow

1. Frontend posts username/password to `/api/admin/auth/login`.
2. Backend reads `sys_user`, verifies the BCrypt password hash, and creates a refresh-token record in `sys_user_refresh_token`.
3. Backend returns the access token in JSON and writes the refresh token into an HttpOnly cookie.
4. Frontend stores only the access token payload it needs for API calls and redirects into the admin dashboard.
5. When an admin API returns `401`, the frontend calls `/api/admin/auth/refresh` with the refresh cookie.
6. Backend rotates the refresh token, revokes the old one, writes a new cookie, and returns a fresh access token.
7. If a rotated refresh token is reused, the whole token family is revoked and the user must log in again.
8. Logout calls `/api/admin/auth/logout`, revokes the token family, clears the cookie, and removes frontend auth state.
